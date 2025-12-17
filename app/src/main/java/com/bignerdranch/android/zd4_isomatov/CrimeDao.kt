package com.bignerdranch.android.zd4_isomatov

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CrimeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertItem(item : Crime)
    @Query("DELETE FROM Crimes WHERE Solved = 1")
    fun deleteCompletedItems()
    @Query("SELECT EXISTS(SELECT 1 FROM Crimes WHERE Title = :sentname LIMIT 1)")
    fun itemExists(sentname : String): Boolean
    @Query("SELECT * FROM Crimes")
    fun getAllItems() : Flow<List<Crime>>
}