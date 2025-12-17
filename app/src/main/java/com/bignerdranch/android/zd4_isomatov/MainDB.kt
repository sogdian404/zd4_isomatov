package com.bignerdranch.android.zd4_isomatov

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [Crime::class], version = 1, exportSchema = false)
abstract class MainDB : RoomDatabase() {
    abstract fun getDao() : CrimeDao
    companion object{
        fun getDb(context: Context): MainDB
        {
            return Room.databaseBuilder(
                context.applicationContext,
                MainDB::class.java,
                "crimes.db"
            ).build()
        }
    }
}