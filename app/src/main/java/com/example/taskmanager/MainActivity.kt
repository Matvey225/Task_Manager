package com.example.taskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.room.util.copy
import com.example.taskmanager.ui.theme.TaskManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskManagerTheme {
                }
            }
        }
    }

class TaskViewModel: ViewModel(){
    private val tasks = mutableStateListOf<Task>()
    private var nextId = 1

    fun addTask(title:String) {
        val cleanedTitle = title.trim()

        val task = Task(
            id = nextId++,
            title = cleanedTitle
        )
        tasks.add(task)
    }

    fun toggleTask(id: Int) {
        val index = tasks.indexOfFirst { it.id == id }

        if (index != -1) {
            val oldTask = tasks[index]
            tasks[index] = oldTask.copy(isDone = !oldTask.isDone)
        }
    }

    fun removeTask(id: Int) {
        tasks.removeAll{ it.id == id }
    }
}


//@Composable


//@Preview(showBackground = true)
//@Composable
