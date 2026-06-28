package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.Student
import com.example.ui.viewmodel.CollegeViewModel

@Composable
fun DirectoryScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val students by viewModel.students.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val departments = listOf("All", "Computer Science", "Software Engineering", "Information Technology", "Business Administration", "Mathematics")
    var selectedDept by remember { mutableStateOf("All") }

    var showAddDialog by remember { mutableStateOf(false) }

    val filteredStudents = students.filter { student ->
        val matchesSearch = student.name.lowercase().contains(searchQuery.lowercase()) ||
                student.rollNo.lowercase().contains(searchQuery.lowercase()) ||
                student.department.lowercase().contains(searchQuery.lowercase())

        val matchesDept = selectedDept == "All" || student.department.lowercase() == selectedDept.lowercase()

        matchesSearch && matchesDept
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Heading
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = "Directory",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Student Profile Directory",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Comprehensive register of Haroonabad Campus student body",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                placeholder = { Text("Search by name, roll no, department...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("directory_search_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary
                )
            )

            // Horizontal Scrollable Department Filters
            ScrollableTabRow(
                selectedTabIndex = departments.indexOf(selectedDept),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.secondary,
                edgePadding = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("directory_dept_row")
            ) {
                departments.forEach { dept ->
                    Tab(
                        selected = selectedDept == dept,
                        onClick = { selectedDept = dept },
                        text = {
                            Text(
                                text = dept,
                                fontWeight = if (selectedDept == dept) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PersonOff,
                            contentDescription = "No students",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Student Profiles Found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Try refining your search terms or adding a new record.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("directory_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredStudents, key = { it.rollNo }) { student ->
                        StudentDirectoryCard(
                            student = student,
                            onClick = {
                                viewModel.selectStudent(student.rollNo)
                            },
                            onDelete = { viewModel.deleteStudent(student) }
                        )
                    }
                }
            }
        }

        // Add student float action button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_student_fab")
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = "Add Student")
        }

        // Add Student Dialog
        if (showAddDialog) {
            var name by remember { mutableStateOf("") }
            var rollNo by remember { mutableStateOf("") }
            var department by remember { mutableStateOf("Computer Science") }
            var email by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var semester by remember { mutableStateOf("1") }
            var gpa by remember { mutableStateOf("3.5") }
            var attendance by remember { mutableStateOf("90") }

            var hasError by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = {
                    Text(
                        "Add Student Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Student Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("input_student_name"),
                            singleLine = true
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rollNo,
                                onValueChange = { rollNo = it },
                                label = { Text("Roll Number") },
                                placeholder = { Text("SC-2024-025") },
                                modifier = Modifier.weight(1f).testTag("input_student_rollno"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = semester,
                                onValueChange = { semester = it },
                                label = { Text("Semester") },
                                modifier = Modifier.weight(0.8f).testTag("input_student_semester"),
                                singleLine = true
                            )
                        }

                        // Simple Department picker text helper
                        Text(
                            text = "Department: $department",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val listDepts = listOf("Computer Science", "Software Eng", "Information Tech")
                            listDepts.forEach { item ->
                                val actualName = if (item == "Software Eng") "Software Engineering" else if (item == "Information Tech") "Information Technology" else "Computer Science"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (department == actualName) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { department = actualName }
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (department == actualName) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("student@star.edu") },
                            modifier = Modifier.fillMaxWidth().testTag("input_student_email"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            placeholder = { Text("0300-1234567") },
                            modifier = Modifier.fillMaxWidth().testTag("input_student_phone"),
                            singleLine = true
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = gpa,
                                onValueChange = { gpa = it },
                                label = { Text("Starting GPA") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = attendance,
                                onValueChange = { attendance = it },
                                label = { Text("Attendance %") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        if (hasError) {
                            Text(
                                "Please fill in Name and unique Roll Number.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isBlank() || rollNo.isBlank()) {
                                hasError = true
                            } else {
                                val newStudent = Student(
                                    name = name,
                                    rollNo = rollNo,
                                    department = department,
                                    email = email.ifBlank { "$rollNo@star.edu" },
                                    phone = phone.ifBlank { "0300-0000000" },
                                    semester = semester.toIntOrNull() ?: 1,
                                    gpa = gpa.toDoubleOrNull() ?: 3.5,
                                    attendance = attendance.toDoubleOrNull() ?: 90.0
                                )
                                viewModel.addStudent(newStudent)
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("confirm_add_student_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Save Student")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun StudentDirectoryCard(
    student: Student,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("student_card_${student.rollNo}")
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle initials avatar
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = student.name.take(1),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Roll No: ${student.rollNo}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${student.department} • Semester ${student.semester}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Email: ${student.email}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Small Switch action indicator
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_student_${student.rollNo}")
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete Profile",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
