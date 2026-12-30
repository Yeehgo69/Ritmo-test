package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DateUtils
import com.example.data.VaultMedia
import com.example.ui.RitmoUiState
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultSettingsScreen(
    state: RitmoUiState,
    onAddVaultPhoto: (Uri, String) -> Unit,
    onDeleteVaultMedia: (VaultMedia) -> Unit,
    onAddTag: (String, String) -> Unit,
    onDeleteTag: (Long) -> Unit,
    onUpdateNotifications: (enabled: Boolean, mode: String, hour: Int, minute: Int) -> Unit,
    onTestNotification: () -> Unit,
    onSetPin: (String?) -> Unit,
    onSetHideInRecents: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onExportBackup: (Uri, String, Boolean) -> Unit,
    onImportBackup: (Uri, String) -> Unit,
    onExportCsv: (Uri) -> Unit
) {
    val context = LocalContext.current
    var revealedIds by remember { mutableStateOf(setOf<Long>()) }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var newTagLabel by remember { mutableStateOf("") }
    var newTagCategory by remember { mutableStateOf("CONTENT") }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    var pendingExportUri by remember { mutableStateOf<Uri?>(null) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var backupPassword by remember { mutableStateOf("") }
    var includePhotosInBackup by remember { mutableStateOf(true) }

    var previewPhoto by remember { mutableStateOf<VaultMedia?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateNotifications(true, state.profile.notificationMode, state.profile.reminderHour, state.profile.reminderMinute)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAddVaultPhoto(uri, "")
    }

    val createBackupDoc = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            backupPassword = ""
            pendingExportUri = uri
        }
    }

    val openBackupDoc = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            backupPassword = ""
            pendingImportUri = uri
        }
    }

    val createCsvDoc = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) onExportCsv(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Bóveda y Ajustes", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Privacidad, fotos con blur, notificaciones y copias cifradas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // PRIVATE PHOTO VAULT
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Bóveda privada", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.vaultMedia.size} foto(s) · invisible para tu galería",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = CircleShape,
                            modifier = Modifier.testTag("vault_add_photo_btn")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Añadir")
                        }
                    }

                    if (state.vaultMedia.isEmpty()) {
                        Text(
                            "Las fotos de prueba que subas se guardan con desenfoque por defecto dentro de la app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val rows = state.vaultMedia.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { media ->
                                        val isRevealed = media.id in revealedIds
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    if (isRevealed) previewPhoto = media
                                                    else revealedIds = revealedIds + media.id
                                                }
                                        ) {
                                            AsyncImage(
                                                model = File(media.filePath),
                                                contentDescription = stringResource(R.string.cd_vault_photo),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .then(if (!isRevealed) Modifier.blur(20.dp) else Modifier)
                                            )
                                            if (!isRevealed) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.25f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.VisibilityOff, null, tint = MaterialTheme.colorScheme.onPrimary)
                                                }
                                            }
                                        }
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // DUOLINGO-STYLE NOTIFICATIONS
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notificaciones estilo Duolingo", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Con botones rápidos para Día 0 y posponer 2h",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.profile.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        return@Switch
                                    }
                                }
                                onUpdateNotifications(enable, state.profile.notificationMode, state.profile.reminderHour, state.profile.reminderMinute)
                            },
                            modifier = Modifier.testTag("notifications_switch")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.profile.notificationMode == "DISCREET",
                            onClick = {
                                onUpdateNotifications(state.profile.notificationsEnabled, "DISCREET", state.profile.reminderHour, state.profile.reminderMinute)
                            },
                            label = { Text("Modo discreto") }
                        )
                        FilterChip(
                            selected = state.profile.notificationMode == "HUMOR",
                            onClick = {
                                onUpdateNotifications(state.profile.notificationsEnabled, "HUMOR", state.profile.reminderHour, state.profile.reminderMinute)
                            },
                            label = { Text("Modo humor") }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Hora:", style = MaterialTheme.typography.labelLarge)
                        listOf(9, 14, 20, 21, 22).forEach { hr ->
                            FilterChip(
                                selected = state.profile.reminderHour == hr,
                                onClick = {
                                    onUpdateNotifications(state.profile.notificationsEnabled, state.profile.notificationMode, hr, 0)
                                },
                                label = { Text("${hr}h") }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onTestNotification()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("test_notification_btn")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Probar notificación ahora")
                    }
                }
            }
        }

        // ENCRYPTED BACKUP & CSV EXPORT
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Copias de seguridad cifradas", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.profile.lastBackupAtMillis > 0L)
                            "Último backup: ${DateUtils.formatReadableDate(DateUtils.formatIso(state.profile.lastBackupAtMillis))}"
                        else "Aún no has creado tu primera copia cifrada (.ritmo)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { createBackupDoc.launch("ritmo_backup_${DateUtils.todayIso()}.ritmo") },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().testTag("export_backup_btn")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Exportar copia cifrada (AES-256)")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { openBackupDoc.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f).testTag("import_backup_btn")
                        ) {
                            Icon(Icons.Rounded.CloudDownload, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restaurar")
                        }
                        OutlinedButton(
                            onClick = { createCsvDoc.launch("ritmo_datos_${DateUtils.todayIso()}.csv") },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f).testTag("export_csv_btn")
                        ) {
                            Icon(Icons.Rounded.TableChart, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV")
                        }
                    }
                }
            }
        }

        // SECURITY & PIN LOCK
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Seguridad y discreción", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ocultar en apps recientes", style = MaterialTheme.typography.bodyMedium)
                            Text("Bloquea capturas y vista previa", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.profile.hideInRecents,
                            onCheckedChange = onSetHideInRecents
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = { pinInput = ""; showPinDialog = true },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f).testTag("pin_config_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.profile.pinHash == null) "Activar PIN" else "Cambiar PIN")
                        }
                        if (state.profile.pinHash != null) {
                            OutlinedButton(
                                onClick = onLockNow,
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Text("Bloquear")
                            }
                        }
                    }
                }
            }
        }

        // CUSTOM TAGS MANAGER
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Etiquetas personalizadas", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { newTagLabel = ""; showAddTagDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Añadir etiqueta")
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.tags.forEach { tag ->
                            InputChip(
                                selected = false,
                                onClick = { onDeleteTag(tag.id) },
                                label = { Text("${tag.label}") },
                                trailingIcon = { Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }
                    Text(
                        "Toca una etiqueta para quitarla. Crea contenido, lugares o etiquetas extra.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Add tag dialog
    if (showAddTagDialog) {
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            title = { Text("Nueva etiqueta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CONTENT" to "Contenido", "LOCATION" to "Lugar", "TAG" to "Extra").forEach { (k, l) ->
                            FilterChip(selected = newTagCategory == k, onClick = { newTagCategory = k }, label = { Text(l) })
                        }
                    }
                    OutlinedTextField(
                        value = newTagLabel,
                        onValueChange = { newTagLabel = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddTag(newTagCategory, newTagLabel)
                    showAddTagDialog = false
                }) { Text("Añadir") }
            },
            dismissButton = { TextButton(onClick = { showAddTagDialog = false }) { Text("Cancelar") } }
        )
    }

    // PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Configurar PIN (4 dígitos)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                        label = { Text("Nuevo PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.profile.pinHash != null) {
                        TextButton(onClick = {
                            onSetPin(null)
                            showPinDialog = false
                        }) { Text("Desactivar bloqueo PIN", color = MaterialTheme.colorScheme.error) }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = pinInput.length == 4,
                    onClick = {
                        onSetPin(pinInput)
                        showPinDialog = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancelar") } }
        )
    }

    // Export Encrypted Backup Password Dialog
    pendingExportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingExportUri = null },
            title = { Text("Protege tu copia cifrada") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Esta contraseña cifra tus registros con AES-256. Guárdala bien; sin ella no podrás restaurar el archivo.")
                    OutlinedTextField(
                        value = backupPassword,
                        onValueChange = { backupPassword = it },
                        label = { Text("Contraseña (mín. 4 caracteres)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includePhotosInBackup, onCheckedChange = { includePhotosInBackup = it })
                        Text("Incluir fotos privadas de la bóveda", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = backupPassword.length >= 4,
                    onClick = {
                        onExportBackup(uri, backupPassword, includePhotosInBackup)
                        pendingExportUri = null
                    }
                ) { Text("Exportar") }
            },
            dismissButton = { TextButton(onClick = { pendingExportUri = null }) { Text("Cancelar") } }
        )
    }

    // Import Encrypted Backup Password Dialog
    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Restaurar copia cifrada") },
            text = {
                OutlinedTextField(
                    value = backupPassword,
                    onValueChange = { backupPassword = it },
                    label = { Text("Contraseña de la copia") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = backupPassword.length >= 4,
                    onClick = {
                        onImportBackup(uri, backupPassword)
                        pendingImportUri = null
                    }
                ) { Text("Restaurar") }
            },
            dismissButton = { TextButton(onClick = { pendingImportUri = null }) { Text("Cancelar") } }
        )
    }

    // Full preview photo dialog
    previewPhoto?.let { media ->
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            title = { Text(DateUtils.formatReadableDate(media.dateIso)) },
            text = {
                AsyncImage(
                    model = File(media.filePath),
                    contentDescription = stringResource(R.string.cd_vault_photo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(18.dp))
                )
            },
            confirmButton = {
                TextButton(onClick = { previewPhoto = null }) { Text("Cerrar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeleteVaultMedia(media)
                    previewPhoto = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            }
        )
    }
}
