package com.mundymorning.touchquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mundymorning.touchquiz.ui.screens.ProjectsScreen
import com.mundymorning.touchquiz.ui.screens.ProjectDetailScreen
import com.mundymorning.touchquiz.ui.screens.FlashcardScreen
import com.mundymorning.touchquiz.ui.screens.QuizScreen
import com.mundymorning.touchquiz.ui.screens.SelectionScreen
import com.mundymorning.touchquiz.ui.screens.ImportScreen
import com.mundymorning.touchquiz.ui.theme.TouchQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TouchQuizTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QuizNav()
                }
            }
        }
    }
}

@Composable
fun QuizNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "projects") {
        composable("projects") { ProjectsScreen(nav) }
        composable("project/{projectId}") { back ->
            val id = back.arguments?.getString("projectId") ?: return@composable
            ProjectDetailScreen(nav, id)
        }
        composable("flashcards/{projectId}") { back ->
            val id = back.arguments?.getString("projectId") ?: return@composable
            FlashcardScreen(nav, id)
        }
        composable("quiz/{projectId}") { back ->
            val id = back.arguments?.getString("projectId") ?: return@composable
            QuizScreen(nav, id)
        }
        composable("select/{projectId}") { back ->
            val id = back.arguments?.getString("projectId") ?: return@composable
            SelectionScreen(nav, id)
        }
        composable("import/{projectId}") { back ->
            val id = back.arguments?.getString("projectId") ?: return@composable
            ImportScreen(nav, id)
        }
    }
}
