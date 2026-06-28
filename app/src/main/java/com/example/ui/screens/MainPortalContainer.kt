package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.database.Student
import com.example.ui.viewmodel.CollegeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPortalContainer(
    viewModel: CollegeViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(0) } // 0: Home, 1: Schedule, 2: Fees, 3: Portal
    var activeSubScreen by remember { mutableStateOf<String?>(null) } // "map", "directory"

    val students by viewModel.students.collectAsStateWithLifecycle()
    val activeStudent by viewModel.selectedStudent.collectAsStateWithLifecycle()

    var showStudentSwitcher by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "STAR COLLEGE & ACADEMY",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Haroonabad Campus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeSubScreen != null) {
                                activeSubScreen = null
                            } else {
                                showStudentSwitcher = true
                            }
                        },
                        modifier = Modifier.testTag("nav_icon_button")
                    ) {
                        if (activeSubScreen != null) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                        } else {
                            Icon(Icons.Default.School, contentDescription = "Portal", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                actions = {
                    activeStudent?.let { student ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showStudentSwitcher = true }
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = student.name.take(1),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = student.name.split(" ").firstOrNull() ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch Student", size = 18.dp)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            if (activeSubScreen == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(if (currentTab == 0) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        modifier = Modifier.testTag("nav_tab_home")
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(if (currentTab == 1) Icons.Filled.DateRange else Icons.Outlined.DateRange, contentDescription = "Schedule") },
                        label = { Text("Schedule") },
                        modifier = Modifier.testTag("nav_tab_schedule")
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = { Icon(if (currentTab == 2) Icons.Filled.Payment else Icons.Outlined.Payment, contentDescription = "Fees") },
                        label = { Text("Fees") },
                        modifier = Modifier.testTag("nav_tab_fees")
                    )
                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { currentTab = 3 },
                        icon = { Icon(if (currentTab == 3) Icons.Filled.AssignmentTurnedIn else Icons.Outlined.AssignmentTurnedIn, contentDescription = "Portal") },
                        label = { Text("Portal") },
                        modifier = Modifier.testTag("nav_tab_portal")
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeSubScreen == "map") {
                MapScreen(
                    onBack = { activeSubScreen = null }
                )
            } else if (activeSubScreen == "directory") {
                DirectoryScreen(
                    viewModel = viewModel,
                    onBack = { activeSubScreen = null }
                )
            } else {
                when (currentTab) {
                    0 -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToMap = { activeSubScreen = "map" },
                        onNavigateToDirectory = { activeSubScreen = "directory" },
                        onNavigateToSchedule = { currentTab = 1 },
                        onNavigateToFees = { currentTab = 2 },
                        onNavigateToPortal = { currentTab = 3 }
                    )
                    1 -> ScheduleScreen(viewModel = viewModel)
                    2 -> FeeScreen(viewModel = viewModel)
                    3 -> RecordsScreen(viewModel = viewModel)
                }
            }

            // Student switcher dialog
            if (showStudentSwitcher) {
                AlertDialog(
                    onDismissRequest = { showStudentSwitcher = false },
                    title = {
                        Text(
                            "Select Student Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    text = {
                        Column {
                            Text(
                                "Switch accounts to view different grades, fee logs, attendance and directory listings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)
                            ) {
                                items(students) { student ->
                                    val isSelected = activeStudent?.rollNo == student.rollNo
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.selectStudent(student.rollNo)
                                                showStudentSwitcher = false
                                            }
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                else Color.Transparent
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = student.name.take(1),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${student.rollNo} • ${student.department}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Active",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showStudentSwitcher = false }) {
                            Text("Close")
                        }
                    }
                )
            }
        }
    }
}

// Extension to help avoid icons-extended issues or custom size handling
@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String, size: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size)
    )
}
