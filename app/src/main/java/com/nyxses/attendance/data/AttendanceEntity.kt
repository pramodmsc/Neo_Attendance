package com.nyxses.attendance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,        // formatted date (e.g., "2025-09-29")
    val imagePath: String    // where image is stored
)
