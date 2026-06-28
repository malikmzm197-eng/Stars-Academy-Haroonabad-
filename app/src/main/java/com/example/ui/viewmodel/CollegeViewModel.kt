package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.CollegeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CollegeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = CollegeRepository(database)

    val students: StateFlow<List<Student>> = repository.students.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val courses: StateFlow<List<Course>> = repository.courses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allPayments: StateFlow<List<Payment>> = repository.allPayments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedStudentRollNo = MutableStateFlow("SC-2024-001")
    val selectedStudentRollNo: StateFlow<String> = _selectedStudentRollNo.asStateFlow()

    val selectedStudent: StateFlow<Student?> = combine(_selectedStudentRollNo, students) { rollNo, list ->
        list.find { it.rollNo == rollNo }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _gradesRefresh = MutableStateFlow(0)
    val selectedStudentGrades: StateFlow<List<GradeRecord>> = combine(_selectedStudentRollNo, _gradesRefresh) { rollNo, _ ->
        rollNo
    }.flatMapLatest { rollNo ->
        repository.getGradesForStudent(rollNo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _attendanceRefresh = MutableStateFlow(0)
    val selectedStudentAttendance: StateFlow<List<AttendanceRecord>> = combine(_selectedStudentRollNo, _attendanceRefresh) { rollNo, _ ->
        rollNo
    }.flatMapLatest { rollNo ->
        repository.getAttendanceForStudent(rollNo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedStudentPayments: StateFlow<List<Payment>> = combine(_selectedStudentRollNo, allPayments) { rollNo, payments ->
        payments.filter { it.studentRollNo == rollNo }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    fun selectStudent(rollNo: String) {
        _selectedStudentRollNo.value = rollNo
    }

    fun addStudent(student: Student) {
        viewModelScope.launch {
            repository.insertStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun addCourse(course: Course) {
        viewModelScope.launch {
            repository.insertCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }

    fun makePayment(amount: Double, purpose: String, method: String, rollNo: String) {
        viewModelScope.launch {
            val txId = "TXN-" + System.currentTimeMillis().toString().takeLast(10)
            val payment = Payment(
                studentRollNo = rollNo,
                amount = amount,
                purpose = purpose,
                paymentMethod = method,
                status = "Paid",
                transactionId = txId
            )
            repository.insertPayment(payment)
        }
    }

    fun payPendingFee(payment: Payment) {
        viewModelScope.launch {
            val updated = payment.copy(
                status = "Paid", 
                transactionId = "TXN-" + System.currentTimeMillis().toString().takeLast(10), 
                timestamp = System.currentTimeMillis()
            )
            repository.insertPayment(updated)
        }
    }

    fun addGrade(rollNo: String, courseName: String, grade: String, marks: Int, maxMarks: Int, semester: Int) {
        viewModelScope.launch {
            val record = GradeRecord(
                studentRollNo = rollNo,
                courseName = courseName,
                grade = grade,
                marks = marks,
                maxMarks = maxMarks,
                semester = semester
            )
            repository.insertGradeRecord(record)
            _gradesRefresh.value = _gradesRefresh.value + 1
        }
    }

    fun addAttendance(rollNo: String, date: String, isPresent: Boolean, courseName: String) {
        viewModelScope.launch {
            val record = AttendanceRecord(
                studentRollNo = rollNo,
                date = date,
                isPresent = isPresent,
                courseName = courseName
            )
            repository.insertAttendanceRecord(record)
            _attendanceRefresh.value = _attendanceRefresh.value + 1
        }
    }
}
