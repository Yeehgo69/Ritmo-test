package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        JournalEntry::class,
        CustomTag::class,
        VaultMedia::class,
        AchievementRecord::class,
        MissionRecord::class,
        UserProfile::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RitmoDatabase : RoomDatabase() {
    abstract fun dao(): RitmoDao

    companion object {
        @Volatile
        private var INSTANCE: RitmoDatabase? = null

        val defaultTags = listOf(
            CustomTag(category = "CONTENT", label = "Video"),
            CustomTag(category = "CONTENT", label = "Audio"),
            CustomTag(category = "CONTENT", label = "Relato"),
            CustomTag(category = "CONTENT", label = "Fotos"),
            CustomTag(category = "CONTENT", label = "Imaginación"),
            CustomTag(category = "CONTENT", label = "Otro"),
            CustomTag(category = "LOCATION", label = "Cama"),
            CustomTag(category = "LOCATION", label = "Ducha"),
            CustomTag(category = "LOCATION", label = "Baño"),
            CustomTag(category = "LOCATION", label = "Sofá"),
            CustomTag(category = "LOCATION", label = "Otro")
        )

        val defaultMoods = listOf(
            "Relajado", "Estrés", "Energía", "Aburrimiento", "Insomnio", "Ansiedad", "Inspirado", "Cansado"
        )

        fun getInstance(context: Context): RitmoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RitmoDatabase::class.java,
                    "ritmo_private.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = database.dao()
                                dao.upsertProfile(UserProfile())
                                dao.insertTags(defaultTags)
                            }
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
