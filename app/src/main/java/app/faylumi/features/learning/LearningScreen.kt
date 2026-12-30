package app.faylumi.features.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.FlashcardEntity
import app.faylumi.data.database.entities.QuizEntity
import app.faylumi.data.database.entities.QuizQuestionEntity
import app.faylumi.data.database.entities.StudySessionEntity
import app.faylumi.data.database.entities.VocabularyEntity
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun LearningScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val flashcards by repo.observeFlashcards().collectAsStateWithLifecycle(initialValue = emptyList())
    val quizzes by repo.observeQuizzes().collectAsStateWithLifecycle(initialValue = emptyList())
    val vocab by repo.observeVocabulary().collectAsStateWithLifecycle(initialValue = emptyList())
    val sessions by repo.observeStudySessions().collectAsStateWithLifecycle(initialValue = emptyList())

    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var studyIdx by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_learn), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Flashcards") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Quizzes") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Vocabulary") })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Sessions") })
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Spacer(modifier = Modifier.height(6.dp)) }
                when (tab) {
                    0 -> {
                        if (flashcards.isEmpty()) item {
                            FaylumiPageContainer { FaylumiEmptyState("No flashcards yet", "Create question/answer cards to practice offline.") }
                        } else {
                            item {
                                val current = flashcards[studyIdx % flashcards.size]
                                FaylumiPageContainer {
                                    FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer, onClick = { showAnswer = !showAnswer }) {
                                        Text("Study mode (${(studyIdx % flashcards.size) + 1} / ${flashcards.size})", style = MaterialTheme.typography.labelMedium)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(current.question, style = MaterialTheme.typography.titleLarge)
                                        if (showAnswer) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Answer: ${current.answer}", style = MaterialTheme.typography.bodyLarge)
                                        } else {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Tap to reveal answer", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { studyIdx = (studyIdx + 1) % flashcards.size; showAnswer = false }) { Text("Next") }
                                            OutlinedButton(onClick = { studyIdx = flashcards.indices.random(); showAnswer = false }) { Text("Shuffle") }
                                        }
                                    }
                                }
                            }
                            items(flashcards, key = { it.id }) { card ->
                                FaylumiPageContainer {
                                    FaylumiCard {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(card.question, style = MaterialTheme.typography.titleMedium)
                                                Text(card.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            IconButton(onClick = { scope.launch { repo.deleteFlashcard(card.id) } }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> if (quizzes.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No quizzes yet", "Create quick self-quizzes for practice.") }
                    } else items(quizzes, key = { it.id }) { q ->
                        val questions by repo.observeQuizQuestions(q.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        var taking by remember(q.id) { mutableStateOf(false) }
                        var qIdx by remember(q.id) { mutableIntStateOf(0) }
                        var score by remember(q.id) { mutableIntStateOf(0) }
                        var addPrompt by remember(q.id) { mutableStateOf("") }
                        var addTrueFalseCorrect by remember(q.id) { mutableStateOf(true) }
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(q.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${questions.size} questions" + (q.lastScore?.let { " • Last: $it/${q.lastTotal}" } ?: ""), style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (questions.isNotEmpty() && !taking) {
                                        OutlinedButton(onClick = { taking = true; qIdx = 0; score = 0 }) { Text("Start") }
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteQuiz(q.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (taking && qIdx < questions.size) {
                                    val cur = questions[qIdx]
                                    val opts = cur.optionsCsv.split("|")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Q${qIdx + 1}: ${cur.prompt}", style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        opts.forEachIndexed { idx, opt ->
                                            Button(onClick = {
                                                val newScore = if (idx == cur.correctIndex) score + 1 else score
                                                if (qIdx + 1 >= questions.size) {
                                                    taking = false
                                                    scope.launch { repo.saveQuiz(q.copy(lastScore = newScore, lastTotal = questions.size)) }
                                                } else {
                                                    score = newScore
                                                    qIdx++
                                                }
                                            }) { Text(opt) }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(value = addPrompt, onValueChange = { addPrompt = it }, label = { Text("Add True/False question") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { addTrueFalseCorrect = !addTrueFalseCorrect }) {
                                            Text("Correct answer: ${if (addTrueFalseCorrect) "True" else "False"}")
                                        }
                                        OutlinedButton(onClick = {
                                            if (addPrompt.isNotBlank()) {
                                                scope.launch {
                                                    repo.saveQuizQuestion(
                                                        QuizQuestionEntity(UUID.randomUUID().toString(), q.id, addPrompt.trim(), "TRUE_FALSE", "True|False", if (addTrueFalseCorrect) 0 else 1)
                                                    )
                                                    addPrompt = ""
                                                }
                                            }
                                        }) { Text(stringResource(R.string.action_add)) }
                                    }
                                }
                            }
                        }
                    }
                    2 -> if (vocab.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No vocabulary words", "Build your personal bilingual or study glossary.") }
                    } else items(vocab, key = { it.id }) { v ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(v.word, style = MaterialTheme.typography.titleMedium)
                                        Text(v.meaning, style = MaterialTheme.typography.bodyMedium)
                                        if (v.example.isNotBlank()) Text("Example: ${v.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteVocabulary(v.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    3 -> if (sessions.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No study sessions", "Log study sessions and duration locally.") }
                    } else items(sessions, key = { it.id }) { s ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${s.subject} • ${s.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (s.notes.isNotBlank()) Text(s.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteStudySession(s.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAdd) {
        var f1 by remember { mutableStateOf("") }
        var f2 by remember { mutableStateOf("") }
        var f3 by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(listOf("New flashcard", "New quiz", "New vocabulary word", "Log study session")[tab]) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text(listOf("Question *", "Quiz title *", "Word *", "Title *")[tab]) }, singleLine = true)
                    if (tab != 1) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(listOf("Answer *", "", "Meaning *", "Subject")[tab]) })
                    }
                    if (tab == 2 || tab == 3) {
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(if (tab == 2) "Example (optional)" else "Duration minutes (30)") }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (f1.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> if (f2.isNotBlank()) repo.saveFlashcard(FlashcardEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), "General", "", now))
                                1 -> repo.saveQuiz(QuizEntity(UUID.randomUUID().toString(), f1.trim(), "General", null, null, now))
                                2 -> if (f2.isNotBlank()) repo.saveVocabulary(VocabularyEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), f3.trim(), "General", now))
                                3 -> repo.saveStudySession(StudySessionEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), now, f3.toIntOrNull()?.coerceAtLeast(1) ?: 30, ""))
                            }
                        }
                        showAdd = false
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
