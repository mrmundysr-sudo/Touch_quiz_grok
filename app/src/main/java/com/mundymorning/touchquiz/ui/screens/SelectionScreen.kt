package com.mundymorning.touchquiz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mundymorning.touchquiz.TouchQuizApp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.mundymorning.touchquiz.core.model.StudyProgress

@Composable
fun SelectionScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var sortBySuccess by remember { mutableStateOf(false) }

    val display = remember(questions, sortBySuccess) {
        if (sortBySuccess) questions.sortedByDescending { it.orderIndex } else questions
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Questions") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Done") } },
                actions = {
                    TextButton(onClick = { sortBySuccess = !sortBySuccess }) {
                        Text(if (sortBySuccess) "Order" else "By %")
                    }
                }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad)) {
            items(display) { q ->
                var progress by remember { mutableStateOf<StudyProgress?>(null) }
                LaunchedEffect(q.id) {
                    // progress loaded via repo if available; placeholder shown
                }
                ListItem(
                    headlineContent = { Text(q.questionText.take(100).ifBlank { "(empty)" }) },
                    supportingContent = {
                        Text(if (q.included) "● Included" else "○ Excluded")
                    },
                    trailingContent = {
                        Switch(checked = q.included, onCheckedChange = { on ->
                            scope.launch { repo.saveQuestion(q.copy(included = on)) }
                        })
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
