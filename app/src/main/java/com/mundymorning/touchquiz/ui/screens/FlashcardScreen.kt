package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun FlashcardScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val study = questions.filter { it.included }
    val scope = rememberCoroutineScope()
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }

    if (study.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions selected for study.")
        }
        return
    }

    val q = study.getOrNull(index) ?: return

    Scaffold(topBar = { TopAppBar(title = { Text("Flashcards") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Card(Modifier.fillMaxWidth().height(240.dp).clickable { revealed = !revealed }) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (revealed) q.answerText.ifBlank { "(no answer)" } else q.questionText, style = MaterialTheme.typography.headlineSmall)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (revealed && q.explanation.isNotBlank()) {
                Text("Notes: ${q.explanation}", style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { index = (index - 1).coerceAtLeast(0); revealed = false }) { Text("Prev") }
                Button(onClick = { index = (index + 1).coerceAtMost(study.lastIndex); revealed = false }) { Text("Next") }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = {
                    scope.launch { repo.updateProgress(q.id, correct = false, reviewAgain = true) }
                }) { Text("Review again") }
                Button(onClick = {
                    scope.launch { repo.updateProgress(q.id, correct = true, gotIt = true) }
                }) { Text("Got it") }
            }
        }
    }
}
