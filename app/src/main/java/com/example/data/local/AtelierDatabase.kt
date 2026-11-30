package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SiteConfigEntity::class,
        CategoryEntity::class,
        BrandEntity::class,
        ProductEntity::class,
        AdminAuthEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AtelierDatabase : RoomDatabase() {
    abstract fun atelierDao(): AtelierDao

    companion object {
        @Volatile
        private var INSTANCE: AtelierDatabase? = null

        fun getInstance(context: Context): AtelierDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AtelierDatabase::class.java,
                    "aura_atelier_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
