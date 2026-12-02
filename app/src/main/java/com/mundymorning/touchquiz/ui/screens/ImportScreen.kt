package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.mundymorning.touchquiz.core.model.StudyQuestion
import com.mundymorning.touchquiz.core.model.QuestionType
import com.mundymorning.touchquiz.core.model.newId

@Composable
fun ImportScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val scope = rememberCoroutineScope()
    var pasted by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var locked by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Workup") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Cancel") } },
                actions = {
                    TextButton(onClick = { locked = !locked }) { Text(if (locked) "Unlock" else "Lock pairs") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text("Paste printed material. Numbered questions and answers are paired. Swipe-style selection and category colors (Question / Answer / Choice / Explanation) follow the Touch Recipe pattern.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = pasted,
                onValueChange = { pasted = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                label = { Text("Source text") }
            )
            Spacer(Modifier.height(8.dp))
            Row {
                Text("Categories: ", style = MaterialTheme.typography.labelMedium)
                Text("Question", color = androidx.compose.ui.graphics.Color(0xFF1565C0))
                Text(" · ")
                Text("Answer", color = androidx.compose.ui.graphics.Color(0xFF2E7D32))
                Text(" · ")
                Text("Choice", color = androidx.compose.ui.graphics.Color(0xFFE64A19))
                Text(" · ")
                Text("Notes", color = androidx.compose.ui.graphics.Color(0xFF6A1B9A))
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val lines = pasted.lines().map { it.trim() }.filter { it.isNotEmpty() }
                var count = 0
                scope.launch {
                    var i = 0
                    while (i < lines.size) {
                        val qLine = lines.getOrNull(i) ?: break
                        val aLine = lines.getOrNull(i + 1) ?: ""
                        repo.saveQuestion(StudyQuestion(
                            id = newId(),
                            projectId = projectId,
                            questionText = qLine,
                            answerText = aLine,
                            type = QuestionType.OPEN,
                            orderIndex = count
                        ))
                        count++
                        i += 2
                    }
                    status = "Accepted $count questions into the study bank. Source text is not kept."
                }
            }) { Text("Accept into project") }
            if (status.isNotEmpty()) Text(status, Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            Text("Photo, PDF, and webpage sources use the same workup. Handwriting is entered manually. Imported files are discarded after acceptance; your originals stay outside the app.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
