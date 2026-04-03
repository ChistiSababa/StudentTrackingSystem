package com.example.studenttrackingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.studenttrackingsystem.ui.theme.StudentTrackingSystemTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dataStoreManager = DataStoreManager(this)

        setContent {
            StudentTrackingSystemTheme {
                val scope = rememberCoroutineScope()
                var students by remember { mutableStateOf(listOf<Student>()) }
                var newStudentName by remember { mutableStateOf("") }

                // Load students from DataStore
                LaunchedEffect(Unit) {
                    dataStoreManager.studentsFlow.collect {
                        students = it
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Student Tracker") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF1E88E5),
                                titleContentColor = Color.White
                            )

                        )
                    },
                    containerColor = Color(0xFFE3F2FD)
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    ) {

                        // Input row to add new student
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newStudentName,
                                onValueChange = { newStudentName = it },
                                label = { Text("Student Name") },
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    if (newStudentName.isNotBlank()) {
                                        val newStudent = Student(name = newStudentName, daysTaught = 0)
                                        students = students + newStudent
                                        scope.launch { dataStoreManager.saveStudents(students) }
                                        newStudentName = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(students) { student ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = student.name,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Days Taught: ${student.daysTaught}", fontSize = 16.sp)
                                        if (student.lastTaughtDates.isNotEmpty()) {
                                            Text(
                                                "Last Dates: ${student.lastTaughtDates.joinToString(", ")}",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                                                    val updatedStudent = student.copy(
                                                        daysTaught = student.daysTaught + 1,
                                                        lastTaughtDates = student.lastTaughtDates + today
                                                    )
                                                    students = students.map { if (it.name == student.name) updatedStudent else it }
                                                    scope.launch { dataStoreManager.saveStudents(students) }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                                            ) {
                                                Text("Mark Today", color = Color.White)
                                            }

                                            Button(
                                                onClick = {
                                                    val resetStudent = student.copy(daysTaught = 0, lastTaughtDates = emptyList())
                                                    students = students.map { if (it.name == student.name) resetStudent else it }
                                                    scope.launch { dataStoreManager.saveStudents(students) }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                                            ) {
                                                Text("Reset", color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
