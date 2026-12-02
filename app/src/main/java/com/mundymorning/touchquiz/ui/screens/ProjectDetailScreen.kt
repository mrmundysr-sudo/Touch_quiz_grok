package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.mundymorning.touchquiz.TouchQuizApp
import com.mundymorning.touchquiz.core.model.StudyQuestion
import com.mundymorning.touchquiz.core.model.newId
import com.mundymorning.touchquiz.core.model.QuestionType
import com.mundymorning.touchquiz.core.model.StudyProject

@Composable
fun ProjectDetailScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    var qText by remember { mutableStateOf("") }
    var aText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Bank") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Text("+ Q") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { nav.navigate("flashcards/$projectId") }) { Text("Flashcards") }
                Button(onClick = { nav.navigate("quiz/$projectId") }) { Text("Quiz Me") }
            }
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                OutlinedButton(onClick = { nav.navigate("select/$projectId") }) { Text("Select") }
                OutlinedButton(onClick = { nav.navigate("import/$projectId") }) { Text("Import") }
            }
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                OutlinedButton(onClick = {
                    scope.launch {
                        val copy = com.mundymorning.touchquiz.core.model.StudyProject(
                            title = "Copy of project",
                            folderId = null
                        )
                        repo.saveProject(copy)
                        questions.forEach { q ->
                            repo.saveQuestion(q.copy(id = com.mundymorning.touchquiz.core.model.newId(), projectId = copy.id))
                        }
                    }
                }) { Text("Duplicate") }
            }
            if (questions.isEmpty()) {
                Text("No questions yet. Import or create manually.", Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(questions) { q ->
                        ListItem(
                            headlineContent = { Text(q.questionText.ifBlank { "(empty)" }) },
                            supportingContent = { Text(q.type.name + if (q.included) " • included" else " • excluded") }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Question") },
            text = {
                Column {
                    OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = aText, onValueChange = { aText = it }, label = { Text("Answer") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (qText.isNotBlank()) {
                        scope.launch {
                            repo.saveQuestion(StudyQuestion(
                                projectId = projectId,
                                questionText = qText.trim(),
                                answerText = aText.trim(),
                                type = QuestionType.OPEN,
                                orderIndex = questions.size
                            ))
                        }
                    }
                    showAdd = false
                    qText = ""
                    aText = ""
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
