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

@Composable
fun SelectionScreen(nav: NavController, projectId: String) {
    val context = LocalContext.current
    val repo = (context.applicationContext as TouchQuizApp).repository
    val questions by repo.questions(projectId).collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Questions") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Done") } }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad)) {
            items(questions) { q ->
                ListItem(
                    headlineContent = { Text(q.questionText.take(80).ifBlank { "(empty)" }) },
                    supportingContent = { Text("Success: ${q.orderIndex}% • ${if (q.included) "Included" else "Excluded"}") }, // placeholder %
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
