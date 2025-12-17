package com.bignerdranch.android.zd4_isomatov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "Crimes")
data class Crime(
    @PrimaryKey(autoGenerate = true)
      var id: Int? = null,
    @ColumnInfo(name = "Title")
      var title: String,
    @ColumnInfo(name = "Suspect")
      var suspect: String,
    @ColumnInfo(name = "Date")
      val date: String  = Calendar.getInstance().time.toString(),
    @ColumnInfo(name = "Solved")
      var solved: Boolean
)