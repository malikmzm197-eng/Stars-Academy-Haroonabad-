package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CollegeRepository(private val database: AppDatabase) {
    val students: Flow<List<Student>> = database.studentDao().getAllStudents()
    val courses: Flow<List<Course>> = database.courseDao().getAllCourses()
    val allPayments: Flow<List<Payment>> = database.paymentDao().getAllPayments()

    fun getPaymentsForStudent(rollNo: String): Flow<List<Payment>> =
        database.paymentDao().getPaymentsForStudent(rollNo)

    fun getGradesForStudent(rollNo: String): Flow<List<GradeRecord>> =
        database.gradeRecordDao().getGradesForStudent(rollNo)

    fun getAttendanceForStudent(rollNo: String): Flow<List<AttendanceRecord>> =
        database.attendanceRecordDao().getAttendanceForStudent(rollNo)

    suspend fun insertStudent(student: Student) {
        database.studentDao().insertStudent(student)
    }

    suspend fun updateStudent(student: Student) {
        database.studentDao().updateStudent(student)
    }

    suspend fun deleteStudent(student: Student) {
        database.studentDao().deleteStudent(student)
    }

    suspend fun insertCourse(course: Course) {
        database.courseDao().insertCourse(course)
    }

    suspend fun deleteCourse(course: Course) {
        database.courseDao().deleteCourse(course)
    }

    suspend fun insertPayment(payment: Payment) {
        database.paymentDao().insertPayment(payment)
    }

    suspend fun insertGradeRecord(gradeRecord: GradeRecord) {
        database.gradeRecordDao().insertGradeRecord(gradeRecord)
    }

    suspend fun insertAttendanceRecord(attendanceRecord: AttendanceRecord) {
        database.attendanceRecordDao().insertAttendanceRecord(attendanceRecord)
    }

    suspend fun checkAndPrepopulate() {
        val existingStudents = database.studentDao().getAllStudents().first()
        if (existingStudents.isEmpty()) {
            val sampleStudents = listOf(
                Student(name = "Ali Hamza", rollNo = "SC-2024-001", department = "Computer Science", email = "ali.hamza@star.edu", phone = "0300-1234567", semester = 4, gpa = 3.82, attendance = 94.5),
                Student(name = "Ayesha Khan", rollNo = "SC-2024-002", department = "Software Engineering", email = "ayesha.k@star.edu", phone = "0312-7654321", semester = 4, gpa = 3.91, attendance = 96.2),
                Student(name = "Zainab Fatima", rollNo = "SC-2024-003", department = "Information Technology", email = "zainab.f@star.edu", phone = "0321-4567890", semester = 2, gpa = 3.45, attendance = 88.0),
                Student(name = "Muhammad Usman", rollNo = "SC-2024-004", department = "Business Administration", email = "usman.m@star.edu", phone = "0333-1112223", semester = 6, gpa = 3.20, attendance = 82.4),
                Student(name = "Sana Saeed", rollNo = "SC-2024-005", department = "Mathematics", email = "sana.s@star.edu", phone = "0345-9998887", semester = 2, gpa = 3.68, attendance = 91.0)
            )
            database.studentDao().insertStudents(sampleStudents)

            val sampleCourses = listOf(
                Course(title = "Object Oriented Programming", code = "CS-201", instructor = "Prof. Dr. Shahid", timing = "09:00 AM - 10:30 AM", room = "IT Lab 1", dayOfWeek = "Monday"),
                Course(title = "Database Systems", code = "CS-204", instructor = "Engr. Asif Mahmood", timing = "11:00 AM - 12:30 PM", room = "Room 103", dayOfWeek = "Monday"),
                Course(title = "Software Engineering", code = "SE-302", instructor = "Dr. Maryam Khan", timing = "09:00 AM - 10:30 AM", room = "Room 201", dayOfWeek = "Tuesday"),
                Course(title = "Data Structures & Algorithms", code = "CS-202", instructor = "Prof. Bilal", timing = "01:30 PM - 03:00 PM", room = "IT Lab 2", dayOfWeek = "Wednesday"),
                Course(title = "Computer Networks", code = "CS-301", instructor = "Engr. Noman Ali", timing = "11:00 AM - 12:30 PM", room = "Room 105", dayOfWeek = "Thursday"),
                Course(title = "Web Engineering", code = "IT-304", instructor = "Dr. Haroon", timing = "09:00 AM - 10:30 AM", room = "Room 101", dayOfWeek = "Friday")
            )
            database.courseDao().insertCourses(sampleCourses)

            // Ali Hamza records
            val aliGrades = listOf(
                GradeRecord(studentRollNo = "SC-2024-001", courseName = "Object Oriented Programming", grade = "A", marks = 88, maxMarks = 100, semester = 3),
                GradeRecord(studentRollNo = "SC-2024-001", courseName = "Data Structures", grade = "A-", marks = 82, maxMarks = 100, semester = 3),
                GradeRecord(studentRollNo = "SC-2024-001", courseName = "Digital Logic Design", grade = "B+", marks = 78, maxMarks = 100, semester = 3),
                GradeRecord(studentRollNo = "SC-2024-001", courseName = "Calculus & Analytical Geometry", grade = "A", marks = 91, maxMarks = 100, semester = 2)
            )
            database.gradeRecordDao().insertGradeRecords(aliGrades)

            val aliAttendance = listOf(
                AttendanceRecord(studentRollNo = "SC-2024-001", date = "2026-06-25", isPresent = true, courseName = "Object Oriented Programming"),
                AttendanceRecord(studentRollNo = "SC-2024-001", date = "2026-06-24", isPresent = true, courseName = "Database Systems"),
                AttendanceRecord(studentRollNo = "SC-2024-001", date = "2026-06-23", isPresent = false, courseName = "Object Oriented Programming"),
                AttendanceRecord(studentRollNo = "SC-2024-001", date = "2026-06-22", isPresent = true, courseName = "Software Engineering"),
                AttendanceRecord(studentRollNo = "SC-2024-001", date = "2026-06-21", isPresent = true, courseName = "Data Structures & Algorithms")
            )
            database.attendanceRecordDao().insertAttendanceRecords(aliAttendance)

            // Ayesha Khan records
            val ayeshaGrades = listOf(
                GradeRecord(studentRollNo = "SC-2024-002", courseName = "Object Oriented Programming", grade = "A", marks = 93, maxMarks = 100, semester = 3),
                GradeRecord(studentRollNo = "SC-2024-002", courseName = "Data Structures", grade = "A", marks = 95, maxMarks = 100, semester = 3),
                GradeRecord(studentRollNo = "SC-2024-002", courseName = "Discrete Structures", grade = "A-", marks = 84, maxMarks = 100, semester = 3)
            )
            database.gradeRecordDao().insertGradeRecords(ayeshaGrades)

            val ayeshaAttendance = listOf(
                AttendanceRecord(studentRollNo = "SC-2024-002", date = "2026-06-25", isPresent = true, courseName = "Object Oriented Programming"),
                AttendanceRecord(studentRollNo = "SC-2024-002", date = "2026-06-24", isPresent = true, courseName = "Data Structures"),
                AttendanceRecord(studentRollNo = "SC-2024-002", date = "2026-06-23", isPresent = true, courseName = "Discrete Structures")
            )
            database.attendanceRecordDao().insertAttendanceRecords(ayeshaAttendance)

            // Payments
            val samplePayments = listOf(
                Payment(studentRollNo = "SC-2024-001", amount = 45000.0, purpose = "Spring 2026 Tuition Fee", paymentMethod = "HBL Bank Transfer", status = "Paid", transactionId = "TXN-9821892812"),
                Payment(studentRollNo = "SC-2024-001", amount = 5000.0, purpose = "Lab Registration Fee", paymentMethod = "EasyPaisa", status = "Paid", transactionId = "TXN-4829104829"),
                Payment(studentRollNo = "SC-2024-001", amount = 15000.0, purpose = "Library Security Deposit", paymentMethod = "Card Payment", status = "Pending", transactionId = "PENDING-001"),

                Payment(studentRollNo = "SC-2024-002", amount = 45000.0, purpose = "Spring 2026 Tuition Fee", paymentMethod = "JazzCash", status = "Paid", transactionId = "TXN-8291840192"),
                Payment(studentRollNo = "SC-2024-002", amount = 15000.0, purpose = "Hostel Accommodation", paymentMethod = "Bank Deposit", status = "Pending", transactionId = "PENDING-002")
            )
            database.paymentDao().insertPayments(samplePayments)
        }
    }
}
