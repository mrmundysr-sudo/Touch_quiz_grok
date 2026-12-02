package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import androidx.compose.ui.platform.LocalContext
import com.mundymorning.touchquiz.core.model.QuestionType

@Composable
fun QuizScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val bank = questions.filter { it.included }.shuffled().take(10) // simple first-pass length

    var current by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<Int>()) }

    if (bank.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No questions available.") }
        return
    }

    if (finished) {
        Scaffold(topBar = { TopAppBar(title = { Text("Results") }) }) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Score: $score / ${bank.size}", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { nav.popBackStack() }) { Text("Done") }
            }
        }
        return
    }

    val q = bank[current]

    Scaffold(topBar = { TopAppBar(title = { Text("Quiz ${current + 1}/${bank.size}") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Exit") } }) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text(q.questionText, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            when (q.type) {
                QuestionType.OPEN -> {
                    var typed by remember { mutableStateOf("") }
                    OutlinedTextField(value = typed, onValueChange = { typed = it }, label = { Text("Your answer") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val ok = typed.trim().equals(q.answerText.trim(), ignoreCase = true)
                        if (ok) score++
                        if (current == bank.lastIndex) finished = true else current++
                        typed = ""
                    }) { Text("Check") }
                }
                else -> {
                    q.choices.forEachIndexed { i, choice ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = i in selected, onCheckedChange = { on ->
                                selected = if (on) selected + i else selected - i
                            })
                            Text(choice)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val correct = q.correctIndices.toSet()
                        val ok = selected == correct
                        if (ok) score++
                        selected = emptySet()
                        if (current == bank.lastIndex) finished = true else current++
                    }) { Text("Submit") }
                }
            }
        }
    }
}
