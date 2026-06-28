package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE rollNo = :rollNo LIMIT 1")
    suspend fun getStudentByRollNo(rollNo: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY id ASC")
    fun getAllCourses(): Flow<List<Course>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<Course>)

    @Delete
    suspend fun deleteCourse(course: Course)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE studentRollNo = :rollNo ORDER BY timestamp DESC")
    fun getPaymentsForStudent(rollNo: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<Payment>)
}

@Dao
interface GradeRecordDao {
    @Query("SELECT * FROM grade_records WHERE studentRollNo = :rollNo ORDER BY semester ASC, courseName ASC")
    fun getGradesForStudent(rollNo: String): Flow<List<GradeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeRecord(gradeRecord: GradeRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeRecords(gradeRecords: List<GradeRecord>)
}

@Dao
interface AttendanceRecordDao {
    @Query("SELECT * FROM attendance_records WHERE studentRollNo = :rollNo ORDER BY date DESC")
    fun getAttendanceForStudent(rollNo: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(attendanceRecord: AttendanceRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(attendanceRecords: List<AttendanceRecord>)
}
