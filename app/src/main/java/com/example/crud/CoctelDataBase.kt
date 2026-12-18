package com.example.crud

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database (entities = [Coctel::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun coctelDao(): CoctelDao

    companion object {
        private var db : AppDatabase ? =  null // esto guarda la db en una variable, ? null por si esta vacía

        fun getDatabase(context: Context): AppDatabase {
            if (db == null) {
                db = Room.databaseBuilder<AppDatabase>(
                    context.applicationContext,
                    "cocteles.db"
                ).setDriver(AndroidSQLiteDriver()).build()

            }
            return db!!
            }
        }
    }
