package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.mundymorning.touchquiz.core.model.StudyProject
import com.mundymorning.touchquiz.core.model.newId
import androidx.compose.ui.platform.LocalContext

@Composable
fun ProjectsScreen(nav: NavController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val projects by repo.projects().collectAsStateWithLifecycle(initialValue = emptyList())
    val folders by repo.folders().collectAsStateWithLifecycle(initialValue = emptyList())

    val scope = rememberCoroutineScope()
    var showNew by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Touch Quiz") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNew = true }) { Text("+") }
        }
    ) { pad ->
        if (projects.isEmpty() && folders.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No projects yet. Tap + to create your first study project.")
            }
        } else {
            LazyColumn(Modifier.padding(pad)) {
                items(projects) { p ->
                    ListItem(
                        headlineContent = { Text(p.title) },
                        supportingContent = { Text("Tap to open") },
                        modifier = Modifier.clickable { nav.navigate("project/${p.id}") }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("New Project") },
            text = {
                OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title") })
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        scope.launch {
                            repo.saveProject(StudyProject(id = newId(), title = newTitle.trim()))
                        }
                    }
                    showNew = false
                    newTitle = ""
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Cancel") } }
        )
    }
}
