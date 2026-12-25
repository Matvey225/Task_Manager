package com.example.taskmanager

import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.room.util.TableInfo
import androidx.room.util.copy
import com.example.taskmanager.ui.theme.TaskManagerTheme
import java.nio.file.WatchEvent
import kotlin.apply

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskManagerTheme {
                    TaskScreen(TaskViewModel())
                }
            }
        }
    }

class TaskViewModel: ViewModel(){
    val tasks = mutableStateListOf<Task>()
    var nextId = 1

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

    fun deleteTask(id: Int) {
        tasks.removeAll{ it.id == id }
    }
}


@Composable
fun TaskScreen(
    viewModel: TaskViewModel
) {
    var taskText by remember { mutableStateOf("") }


    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Список дел по дому",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = taskText,
            onValueChange = { taskText = it },
            placeholder = { Text("Что нужно сделать?") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            )

        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.addTask(taskText)
                taskText = ""
            },
            enabled = taskText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить задачу")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Список дел",
            style = MaterialTheme.typography.titleLarge)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            if (viewModel.tasks.isEmpty()){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Здест пока ничего нет",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Добавь первую задачу",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = viewModel.tasks,
                        key = { task -> task.id}
                    ) { task ->

                        TaskItem(
                            task = task,
                            onCheckedChange = { viewModel.toggleTask(task.id) },
                            onDelete = { viewModel.deleteTask(task.id)}
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: () -> Unit,
    onDelete: () -> Unit
){
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isDone,
            onCheckedChange = {
                onCheckedChange()
            }
        )

        Text(
            text = task.title,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),

            textDecoration = if (task.isDone) {
                TextDecoration.LineThrough
            } else { TextDecoration.None },
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = onDelete
        ) { Text("Удалить") }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskScreenView() {
    TaskScreen(TaskViewModel())
}
