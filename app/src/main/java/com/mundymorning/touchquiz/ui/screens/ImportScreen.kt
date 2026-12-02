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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Cancel") } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text("Paste text (questions and answers). Numbered pairs will be suggested.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = pasted,
                onValueChange = { pasted = it },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                label = { Text("Pasted material") }
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                // Simple parse: split on blank lines or numbers
                val lines = pasted.lines().map { it.trim() }.filter { it.isNotEmpty() }
                var count = 0
                scope.launch {
                    var i = 0
                    while (i < lines.size) {
                        val q = lines.getOrNull(i) ?: break
                        val a = lines.getOrNull(i + 1) ?: ""
                        repo.saveQuestion(StudyQuestion(
                            projectId = projectId,
                            questionText = q,
                            answerText = a,
                            type = QuestionType.OPEN,
                            orderIndex = count
                        ))
                        count++
                        i += 2
                    }
                    status = "Added $count questions. Review in study bank."
                }
            }) { Text("Accept into project") }
            if (status.isNotEmpty()) Text(status, Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            Text("Photo / PDF / web import and full box/swipe workup (Question / Answer / Choice / Explanation colors, lock pairings) will reuse Touch Recipe patterns in the next refinement. Handwriting is not OCR'd.")
        }
    }
}
