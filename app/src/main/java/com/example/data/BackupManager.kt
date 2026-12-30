package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupManager {
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val ITERATIONS = 10000

    fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("ritmo_pin_salt_$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }

    private fun encrypt(plainBytes: ByteArray, password: String): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { random.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { random.nextBytes(it) }
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val cipherBytes = cipher.doFinal(plainBytes)
        return ByteArrayOutputStream().apply {
            write("RTM1".toByteArray(Charsets.US_ASCII))
            write(salt)
            write(iv)
            write(cipherBytes)
        }.toByteArray()
    }

    private fun decrypt(data: ByteArray, password: String): ByteArray {
        if (data.size < 4 + SALT_LEN + IV_LEN + 16) error("Archivo inválido o dañado")
        val header = String(data.copyOfRange(0, 4), Charsets.US_ASCII)
        if (header != "RTM1") error("Formato de copia no reconocido")
        val salt = data.copyOfRange(4, 4 + SALT_LEN)
        val iv = data.copyOfRange(4 + SALT_LEN, 4 + SALT_LEN + IV_LEN)
        val cipherBytes = data.copyOfRange(4 + SALT_LEN + IV_LEN, data.size)
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return cipher.doFinal(cipherBytes)
    }

    fun vaultDir(context: Context): File {
        val dir = File(context.filesDir, "vault")
        if (!dir.exists()) {
            dir.mkdirs()
            File(dir, ".nomedia").createNewFile()
        }
        return dir
    }

    fun copyUriToVault(context: Context, uri: Uri): String {
        val dir = vaultDir(context)
        val fileName = "ev_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
        val dest = File(dir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        } ?: error("No se pudo leer la imagen seleccionada")
        return dest.absolutePath
    }

    suspend fun exportEncryptedBackup(
        context: Context,
        dao: RitmoDao,
        targetUri: Uri,
        password: String,
        includePhotos: Boolean
    ) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val entriesArr = JSONArray()
        dao.getAllEntriesSync().forEach { e ->
            entriesArr.put(JSONObject().apply {
                put("id", e.id)
                put("timestampMillis", e.timestampMillis)
                put("dateIso", e.dateIso)
                put("isRestDay", e.isRestDay)
                put("durationSeconds", e.durationSeconds)
                put("pleasureRating", e.pleasureRating)
                put("contentType", e.contentType)
                put("location", e.location)
                put("moodBefore", e.moodBefore)
                put("moodAfter", e.moodAfter)
                put("tagsCsv", e.tagsCsv)
                put("notes", e.notes)
                put("photoFile", e.photoPath?.let { File(it).name } ?: JSONObject.NULL)
                put("xpEarned", e.xpEarned)
            })
        }
        root.put("entries", entriesArr)

        val tagsArr = JSONArray()
        dao.getTagsSync().forEach { t ->
            tagsArr.put(JSONObject().apply {
                put("category", t.category)
                put("label", t.label)
            })
        }
        root.put("tags", tagsArr)

        val achArr = JSONArray()
        dao.getAchievementsSync().forEach { a ->
            achArr.put(JSONObject().apply {
                put("id", a.id)
                put("unlockedAtMillis", a.unlockedAtMillis)
            })
        }
        root.put("achievements", achArr)

        val vaultArr = JSONArray()
        val vaultItems = dao.getVaultMediaSync()
        vaultItems.forEach { v ->
            vaultArr.put(JSONObject().apply {
                put("entryId", v.entryId ?: JSONObject.NULL)
                put("fileName", File(v.filePath).name)
                put("note", v.note)
                put("createdAtMillis", v.createdAtMillis)
                put("dateIso", v.dateIso)
            })
        }
        root.put("vault", vaultArr)

        val profile = dao.getProfileSync() ?: UserProfile()
        root.put("profile", JSONObject().apply {
            put("totalXp", profile.totalXp)
            put("weatherCoins", profile.weatherCoins)
            put("currentStreak", profile.currentStreak)
            put("longestStreak", profile.longestStreak)
            put("streakFreezes", profile.streakFreezes)
            put("themeId", profile.themeId)
            put("unlockedThemesCsv", profile.unlockedThemesCsv)
            put("townEnergy", profile.townEnergy)
            put("townLevel", profile.townLevel)
            put("orbsCollected", profile.orbsCollected)
            put("cloudsPopped", profile.cloudsPopped)
            put("cityName", profile.cityName)
            put("latitude", profile.latitude)
            put("longitude", profile.longitude)
            put("timerUsedCount", profile.timerUsedCount)
        })

        val zipStreamOut = ByteArrayOutputStream()
        ZipOutputStream(zipStreamOut).use { zos ->
            zos.putNextEntry(ZipEntry("data.json"))
            zos.write(root.toString().toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            if (includePhotos) {
                vaultItems.forEach { v ->
                    val f = File(v.filePath)
                    if (f.exists()) {
                        zos.putNextEntry(ZipEntry("vault/${f.name}"))
                        FileInputStream(f).use { it.copyTo(zos) }
                        zos.closeEntry()
                    }
                }
            }
        }

        val encrypted = encrypt(zipStreamOut.toByteArray(), password)
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            out.write(encrypted)
        } ?: error("No se pudo escribir el archivo de copia")
    }

    suspend fun importEncryptedBackup(
        context: Context,
        dao: RitmoDao,
        sourceUri: Uri,
        password: String
    ): Int {
        val raw = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
            ?: error("No se pudo leer el archivo")
        val zipBytes = try {
            decrypt(raw, password)
        } catch (_: Exception) {
            error("Contraseña incorrecta o archivo corrupto")
        }

        var jsonText: String? = null
        val vDir = vaultDir(context)
        ZipInputStream(zipBytes.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == "data.json") {
                    jsonText = zis.readBytes().toString(Charsets.UTF_8)
                } else if (entry.name.startsWith("vault/") && !entry.name.contains("..")) {
                    val fileName = File(entry.name).name
                    val dest = File(vDir, fileName)
                    FileOutputStream(dest).use { out -> zis.copyTo(out) }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val root = JSONObject(jsonText ?: error("La copia no contiene datos"))
        dao.clearEntries()
        dao.clearTags()
        dao.clearAchievements()
        dao.clearVaultMedia()

        val entriesArr = root.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until entriesArr.length()) {
            val o = entriesArr.getJSONObject(i)
            val pf = if (o.isNull("photoFile")) null else File(vDir, o.getString("photoFile")).absolutePath
            dao.insertEntry(
                JournalEntry(
                    timestampMillis = o.getLong("timestampMillis"),
                    dateIso = o.getString("dateIso"),
                    isRestDay = o.optBoolean("isRestDay", false),
                    durationSeconds = o.optInt("durationSeconds", 0),
                    pleasureRating = o.optInt("pleasureRating", 0),
                    contentType = o.optString("contentType", ""),
                    location = o.optString("location", ""),
                    moodBefore = o.optString("moodBefore", ""),
                    moodAfter = o.optString("moodAfter", ""),
                    tagsCsv = o.optString("tagsCsv", ""),
                    notes = o.optString("notes", ""),
                    photoPath = pf,
                    xpEarned = o.optInt("xpEarned", 0)
                )
            )
        }

        val tagsArr = root.optJSONArray("tags") ?: JSONArray()
        for (i in 0 until tagsArr.length()) {
            val o = tagsArr.getJSONObject(i)
            dao.insertTag(CustomTag(category = o.getString("category"), label = o.getString("label")))
        }

        val achArr = root.optJSONArray("achievements") ?: JSONArray()
        for (i in 0 until achArr.length()) {
            val o = achArr.getJSONObject(i)
            dao.insertAchievement(AchievementRecord(o.getString("id"), o.optLong("unlockedAtMillis", System.currentTimeMillis())))
        }

        val vaultArr = root.optJSONArray("vault") ?: JSONArray()
        for (i in 0 until vaultArr.length()) {
            val o = vaultArr.getJSONObject(i)
            val file = File(vDir, o.getString("fileName"))
            if (file.exists()) {
                dao.insertVaultMedia(
                    VaultMedia(
                        entryId = if (o.isNull("entryId")) null else o.getLong("entryId"),
                        filePath = file.absolutePath,
                        note = o.optString("note", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                        dateIso = o.optString("dateIso", DateUtils.todayIso())
                    )
                )
            }
        }

        val p = root.optJSONObject("profile")
        val existing = dao.getProfileSync() ?: UserProfile()
        if (p != null) {
            dao.upsertProfile(
                existing.copy(
                    totalXp = p.optInt("totalXp", existing.totalXp),
                    weatherCoins = p.optInt("weatherCoins", existing.weatherCoins),
                    currentStreak = p.optInt("currentStreak", existing.currentStreak),
                    longestStreak = p.optInt("longestStreak", existing.longestStreak),
                    streakFreezes = p.optInt("streakFreezes", existing.streakFreezes),
                    themeId = p.optString("themeId", existing.themeId),
                    unlockedThemesCsv = p.optString("unlockedThemesCsv", existing.unlockedThemesCsv),
                    townEnergy = p.optInt("townEnergy", existing.townEnergy),
                    townLevel = p.optInt("townLevel", existing.townLevel),
                    orbsCollected = p.optInt("orbsCollected", existing.orbsCollected),
                    cloudsPopped = p.optInt("cloudsPopped", existing.cloudsPopped),
                    cityName = p.optString("cityName", existing.cityName),
                    latitude = p.optDouble("latitude", existing.latitude),
                    longitude = p.optDouble("longitude", existing.longitude),
                    timerUsedCount = p.optInt("timerUsedCount", existing.timerUsedCount)
                )
            )
        }
        return entriesArr.length()
    }

    suspend fun exportCsv(context: Context, dao: RitmoDao, targetUri: Uri): Int {
        val entries = dao.getAllEntriesSync().sortedBy { it.timestampMillis }
        val sb = StringBuilder()
        sb.appendLine("Fecha,Hora,Tipo,DuracionSegundos,Placer,Contenido,Lugar,AnimoAntes,AnimoDespues,Etiquetas,Notas")
        fun esc(s: String): String = "\"${s.replace("\"", "\"\"").replace("\n", " ")}\""
        entries.forEach { e ->
            sb.appendLine(
                listOf(
                    e.dateIso,
                    DateUtils.formatTime(e.timestampMillis),
                    if (e.isRestDay) "Dia0" else "Sesion",
                    e.durationSeconds.toString(),
                    e.pleasureRating.toString(),
                    esc(e.contentType),
                    esc(e.location),
                    esc(e.moodBefore),
                    esc(e.moodAfter),
                    esc(e.tagsCsv),
                    esc(e.notes)
                ).joinToString(",")
            )
        }
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            out.write(sb.toString().toByteArray(Charsets.UTF_8))
        } ?: error("No se pudo exportar CSV")
        return entries.size
    }
}
