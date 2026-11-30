package com.example.abiyyu_3tia.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.abiyyu_3tia.data.dao.DrafDao
import com.example.abiyyu_3tia.data.entity.DrafEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS draf (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "mapel TEXT NOT NULL, " +
                "jenjang TEXT NOT NULL, " +
                "judul TEXT NOT NULL, " +
                "isi TEXT NOT NULL, " +
                "updatedAt INTEGER NOT NULL)"
        )
        db.execSQL("DROP TABLE IF EXISTS pertanyaan")
    }
}

@Database(
    entities = [DrafEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun drafDao(): DrafDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
