package com.mundymorning.touchquiz.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import com.mundymorning.touchquiz.core.model.StudyProject
import com.mundymorning.touchquiz.core.model.newId
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun ProjectsScreen(nav: NavController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val projects by repo.projects().collectAsStateWithLifecycle(initialValue = emptyList())
    val folders by repo.folders().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var showNew by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var showNewFolder by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Touch Quiz") },
                actions = {
                    TextButton(onClick = { showNewFolder = true }) { Text("Folder") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNew = true }) { Text("+") }
        }
    ) { pad ->
        if (projects.isEmpty() && folders.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No projects yet")
                    Spacer(Modifier.height(8.dp))
                    Text("Tap + to create your first study project", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(Modifier.padding(pad)) {
                if (folders.isNotEmpty()) {
                    item { Text("Folders", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleSmall) }
                    items(folders) { f ->
                        ListItem(
                            headlineContent = { Text(f.name) },
                            supportingContent = { Text("Folder") }
                        )
                        HorizontalDivider()
                    }
                }
                item { Text("Projects", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleSmall) }
                items(projects) { p ->
                    ListItem(
                        headlineContent = { Text(p.title) },
                        supportingContent = { Text("Tap to open") },
                        modifier = Modifier.clickable { nav.navigate("project/${p.id}") },
                        trailingContent = {
                            TextButton(onClick = {
                                scope.launch {
                                    // Export uses current questions; for simplicity share a minimal payload
                                    val json = """{"title":"${p.title}","note":"Full questions export available inside project"}"""
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        putExtra(Intent.EXTRA_SUBJECT, p.title)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share project"))
                                }
                            }) { Text("Share") }
                        }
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
            text = { OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        scope.launch { repo.saveProject(StudyProject(id = newId(), title = newTitle.trim())) }
                    }
                    showNew = false
                    newTitle = ""
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Cancel") } }
        )
    }

    if (showNewFolder) {
        AlertDialog(
            onDismissRequest = { showNewFolder = false },
            title = { Text("New Folder") },
            text = { OutlinedTextField(value = folderName, onValueChange = { folderName = it }, label = { Text("Name") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (folderName.isNotBlank()) {
                        scope.launch { repo.saveFolder(com.mundymorning.touchquiz.core.model.StudyFolder(id = newId(), name = folderName.trim())) }
                    }
                    showNewFolder = false
                    folderName = ""
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewFolder = false }) { Text("Cancel") } }
        )
    }
}
