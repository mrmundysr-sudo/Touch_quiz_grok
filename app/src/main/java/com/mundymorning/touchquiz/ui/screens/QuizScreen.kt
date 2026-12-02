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
import com.mundymorning.touchquiz.core.model.QuizSettings
import com.mundymorning.touchquiz.core.model.TimerMode
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun QuizScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(QuizSettings()) }
    var started by remember { mutableStateOf(false) }
    var bank by remember { mutableStateOf(listOf<com.mundymorning.touchquiz.core.model.StudyQuestion>()) }
    var current by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var typed by remember { mutableStateOf("") }
    var missed by remember { mutableStateOf(listOf<Int>()) }

    if (!started) {
        Scaffold(topBar = { TopAppBar(title = { Text("Quiz Settings") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }) }) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
                Text("Quiz length")
                Slider(value = settings.length.toFloat(), onValueChange = { settings = settings.copy(length = it.toInt().coerceIn(1, 50)) }, valueRange = 1f..50f)
                Text("${settings.length} questions")
                Spacer(Modifier.height(8.dp))
                Row { Checkbox(settings.includeOpen, { settings = settings.copy(includeOpen = it) }); Text("Open-ended") }
                Row { Checkbox(settings.includeSingle, { settings = settings.copy(includeSingle = it) }); Text("Multiple choice") }
                Row { Checkbox(settings.includeMulti, { settings = settings.copy(includeMulti = it) }); Text("Multiple correct") }
                Row { Checkbox(settings.feedbackAfterEach, { settings = settings.copy(feedbackAfterEach = it) }); Text("Feedback after each") }
                Row { Checkbox(settings.shuffle, { settings = settings.copy(shuffle = it) }); Text("Shuffle") }
                Spacer(Modifier.height(8.dp))
                Text("Timer: ${settings.timerMode.name}")
                Row {
                    FilterChip(settings.timerMode == TimerMode.NONE, { settings = settings.copy(timerMode = TimerMode.NONE) }, { Text("None") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(settings.timerMode == TimerMode.TOTAL, { settings = settings.copy(timerMode = TimerMode.TOTAL) }, { Text("Total") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(settings.timerMode == TimerMode.PER_QUESTION, { settings = settings.copy(timerMode = TimerMode.PER_QUESTION) }, { Text("Per Q") })
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    val filtered = questions.filter { it.included }.filter {
                        when (it.type) {
                            QuestionType.OPEN -> settings.includeOpen
                            QuestionType.SINGLE_CHOICE -> settings.includeSingle
                            QuestionType.MULTI_CHOICE -> settings.includeMulti
                        }
                    }
                    bank = if (settings.shuffle) filtered.shuffled() else filtered
                    bank = bank.take(settings.length)
                    started = true
                }) { Text("Start Quiz") }
            }
        }
        return
    }

    if (finished) {
        Scaffold(topBar = { TopAppBar(title = { Text("Results") }) }) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Score: $score / ${bank.size}", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("Missed: ${missed.size}")
                Spacer(Modifier.height(16.dp))
                if (missed.isNotEmpty()) {
                    Button(onClick = {
                        bank = missed.map { bank[it] }
                        current = 0
                        score = 0
                        finished = false
                        missed = emptyList()
                    }) { Text("Retry missed") }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { nav.popBackStack() }) { Text("Done") }
            }
        }
        return
    }

    val q = bank.getOrNull(current) ?: run { finished = true; return }

    Scaffold(topBar = { TopAppBar(title = { Text("Quiz ${current + 1}/${bank.size}") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Exit") } }) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text(q.questionText, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            when (q.type) {
                QuestionType.OPEN -> {
                    OutlinedTextField(value = typed, onValueChange = { typed = it }, label = { Text("Your answer") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val ok = typed.trim().equals(q.answerText.trim(), ignoreCase = true)
                        if (ok) score++ else missed = missed + current
                        scope.launch { repo.updateProgress(q.id, ok) }
                        typed = ""
                        if (current == bank.lastIndex) finished = true else current++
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
                        if (ok) score++ else missed = missed + current
                        scope.launch { repo.updateProgress(q.id, ok) }
                        selected = emptySet()
                        if (current == bank.lastIndex) finished = true else current++
                    }) { Text("Submit") }
                }
            }
        }
    }
}
