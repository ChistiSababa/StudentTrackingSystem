package com.example.studenttrackingsystem

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

// Extension property to create DataStore
val Context.dataStore by preferencesDataStore(name = "students_prefs")

@Serializable
data class Student(
    val name: String,
    val daysTaught: Int,
    val lastTaughtDates: List<String> = emptyList()
)

class DataStoreManager(private val context: Context) {

    private val STUDENTS_KEY = stringPreferencesKey("students_list")

    // Save all students
    suspend fun saveStudents(students: List<Student>) {
        val jsonString = Json.encodeToString(students)
        context.dataStore.edit { prefs ->
            prefs[STUDENTS_KEY] = jsonString
        }
    }

    // Load students as Flow
    val studentsFlow: Flow<List<Student>> = context.dataStore.data
        .map { prefs ->
            prefs[STUDENTS_KEY]?.let { Json.decodeFromString<List<Student>>(it) } ?: emptyList()
        }
}
