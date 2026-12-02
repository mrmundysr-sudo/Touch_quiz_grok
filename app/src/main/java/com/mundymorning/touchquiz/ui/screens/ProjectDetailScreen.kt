package com.mundymorning.touchquiz.ui.screens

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
import androidx.compose.ui.platform.LocalContext

@Composable
fun ProjectDetailScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Bank") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { nav.navigate("flashcards/$projectId") }) { Text("Flashcards") }
                Button(onClick = { nav.navigate("quiz/$projectId") }) { Text("Quiz Me") }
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
}
