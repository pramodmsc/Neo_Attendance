package com.nyxses.attendance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val rollNumber: String,
    val email: String,
    val imagePath: String,
    val registrationDate: Long
)
