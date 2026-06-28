package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNo: String,
    val department: String,
    val email: String,
    val phone: String,
    val semester: Int,
    val gpa: Double,
    val attendance: Double,
    val avatarRes: Int = 0 // Storing local drawable res id for profile avatar placeholders
)

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val code: String,
    val instructor: String,
    val timing: String,
    val room: String,
    val dayOfWeek: String
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentRollNo: String,
    val amount: Double,
    val purpose: String,
    val timestamp: Long = System.currentTimeMillis(),
    val paymentMethod: String,
    val status: String, // "Paid", "Pending"
    val transactionId: String
)

@Entity(tableName = "grade_records")
data class GradeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentRollNo: String,
    val courseName: String,
    val grade: String,
    val marks: Int,
    val maxMarks: Int,
    val semester: Int
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentRollNo: String,
    val date: String, // "YYYY-MM-DD"
    val isPresent: Boolean,
    val courseName: String
)
