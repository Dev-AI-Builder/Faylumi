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
import androidx.compose.material.icons.rounded.Edit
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
    var editingFlashcard by remember { mutableStateOf<FlashcardEntity?>(null) }
    var editingQuiz by remember { mutableStateOf<QuizEntity?>(null) }
    var editingVocab by remember { mutableStateOf<VocabularyEntity?>(null) }
    var editingSession by remember { mutableStateOf<StudySessionEntity?>(null) }
    var studyIdx by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    val clearEditing = {
        editingFlashcard = null
        editingQuiz = null
        editingVocab = null
        editingSession = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_learn), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.learn_tab_flashcards)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.learn_tab_quizzes)) })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(stringResource(R.string.learn_tab_vocab)) })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text(stringResource(R.string.learn_tab_sessions)) })
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Spacer(modifier = Modifier.height(6.dp)) }
                when (tab) {
                    0 -> {
                        if (flashcards.isEmpty()) item {
                            FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.learn_empty_fc_title), stringResource(R.string.learn_empty_fc_body)) }
                        } else {
                            item {
                                val current = flashcards[studyIdx % flashcards.size]
                                FaylumiPageContainer {
                                    FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer, onClick = { showAnswer = !showAnswer }) {
                                        Text(stringResource(R.string.learn_study_mode, (studyIdx % flashcards.size) + 1, flashcards.size), style = MaterialTheme.typography.labelMedium)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(current.question, style = MaterialTheme.typography.titleLarge)
                                        if (showAnswer) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(stringResource(R.string.learn_answer_prefix, current.answer), style = MaterialTheme.typography.bodyLarge)
                                        } else {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(stringResource(R.string.learn_tap_reveal), style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { studyIdx = (studyIdx + 1) % flashcards.size; showAnswer = false }) { Text(stringResource(R.string.action_next)) }
                                            OutlinedButton(onClick = { studyIdx = flashcards.indices.random(); showAnswer = false }) { Text(stringResource(R.string.action_shuffle)) }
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
                                            IconButton(onClick = { clearEditing(); editingFlashcard = card; showAdd = true }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.learn_empty_quiz_title), stringResource(R.string.learn_empty_quiz_body)) }
                    } else items(quizzes, key = { it.id }) { q ->
                        val questions by repo.observeQuizQuestions(q.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        var taking by remember(q.id) { mutableStateOf(false) }
                        var qIdx by remember(q.id) { mutableIntStateOf(0) }
                        var score by remember(q.id) { mutableIntStateOf(0) }
                        var addPrompt by remember(q.id) { mutableStateOf("") }
                        var addTrueFalseCorrect by remember(q.id) { mutableStateOf(true) }
                        val trueLabel = stringResource(R.string.label_true)
                        val falseLabel = stringResource(R.string.label_false)
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(q.title, style = MaterialTheme.typography.titleMedium)
                                        val lastText = q.lastScore?.let { stringResource(R.string.learn_last_score, it, q.lastTotal ?: 0) } ?: ""
                                        Text(stringResource(R.string.learn_questions_count, questions.size) + lastText, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (questions.isNotEmpty() && !taking) {
                                        OutlinedButton(onClick = { taking = true; qIdx = 0; score = 0 }) { Text(stringResource(R.string.action_start)) }
                                    }
                                    IconButton(onClick = { clearEditing(); editingQuiz = q; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
                                            val displayOpt = when (opt) {
                                                "True" -> trueLabel
                                                "False" -> falseLabel
                                                else -> opt
                                            }
                                            Button(onClick = {
                                                val newScore = if (idx == cur.correctIndex) score + 1 else score
                                                if (qIdx + 1 >= questions.size) {
                                                    taking = false
                                                    scope.launch { repo.saveQuiz(q.copy(lastScore = newScore, lastTotal = questions.size)) }
                                                } else {
                                                    score = newScore
                                                    qIdx++
                                                }
                                            }) { Text(displayOpt) }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(value = addPrompt, onValueChange = { addPrompt = it }, label = { Text(stringResource(R.string.learn_add_tf_question)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { addTrueFalseCorrect = !addTrueFalseCorrect }) {
                                            Text(stringResource(R.string.learn_correct_answer, if (addTrueFalseCorrect) trueLabel else falseLabel))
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.learn_empty_vocab_title), stringResource(R.string.learn_empty_vocab_body)) }
                    } else items(vocab, key = { it.id }) { v ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(v.word, style = MaterialTheme.typography.titleMedium)
                                        Text(v.meaning, style = MaterialTheme.typography.bodyMedium)
                                        if (v.example.isNotBlank()) Text(stringResource(R.string.learn_example_prefix, v.example), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { clearEditing(); editingVocab = v; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteVocabulary(v.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    3 -> if (sessions.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.learn_empty_session_title), stringResource(R.string.learn_empty_session_body)) }
                    } else items(sessions, key = { it.id }) { s ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${s.subject} • ${stringResource(R.string.learn_duration_min, s.durationMinutes)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (s.notes.isNotBlank()) Text(s.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { clearEditing(); editingSession = s; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
            onClick = { clearEditing(); showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAdd) {
        val isEditing = (tab == 0 && editingFlashcard != null) ||
            (tab == 1 && editingQuiz != null) ||
            (tab == 2 && editingVocab != null) ||
            (tab == 3 && editingSession != null)
        val dialogKey = listOf(tab, editingFlashcard?.id, editingQuiz?.id, editingVocab?.id, editingSession?.id)

        var f1 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingFlashcard?.question ?: ""
                    1 -> editingQuiz?.title ?: ""
                    2 -> editingVocab?.word ?: ""
                    else -> editingSession?.title ?: ""
                }
            )
        }
        var f2 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingFlashcard?.answer ?: ""
                    2 -> editingVocab?.meaning ?: ""
                    3 -> editingSession?.subject ?: ""
                    else -> ""
                }
            )
        }
        var f3 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    2 -> editingVocab?.example ?: ""
                    3 -> editingSession?.durationMinutes?.toString() ?: "30"
                    else -> ""
                }
            )
        }
        var notes by remember(dialogKey) { mutableStateOf(editingSession?.notes ?: "") }

        val addTitleRes = listOf(R.string.learn_dlg_new_fc, R.string.learn_dlg_new_quiz, R.string.learn_dlg_new_vocab, R.string.learn_dlg_new_session)
        val editTitleRes = listOf(R.string.learn_dlg_edit_fc, R.string.learn_dlg_edit_quiz, R.string.learn_dlg_edit_vocab, R.string.learn_dlg_edit_session)
        val f1LabelRes = listOf(R.string.learn_question_req, R.string.learn_quiz_title_req, R.string.learn_word_req, R.string.label_title_required)
        val f2LabelRes = listOf(R.string.learn_answer_req, R.string.label_title_required, R.string.learn_meaning_req, R.string.learn_subject)

        AlertDialog(
            onDismissRequest = { showAdd = false; clearEditing() },
            title = { Text(stringResource((if (isEditing) editTitleRes else addTitleRes)[tab])) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text(stringResource(f1LabelRes[tab])) }, singleLine = true)
                    if (tab != 1) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(stringResource(f2LabelRes[tab])) })
                    }
                    if (tab == 2 || tab == 3) {
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(stringResource(if (tab == 2) R.string.learn_example_opt else R.string.learn_duration_hint)) }, singleLine = true)
                    }
                    if (tab == 3) {
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.label_notes)) })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (f1.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> if (f2.isNotBlank()) repo.saveFlashcard(
                                    editingFlashcard?.copy(question = f1.trim(), answer = f2.trim())
                                        ?: FlashcardEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), "General", "", now)
                                )
                                1 -> repo.saveQuiz(
                                    editingQuiz?.copy(title = f1.trim())
                                        ?: QuizEntity(UUID.randomUUID().toString(), f1.trim(), "General", null, null, now)
                                )
                                2 -> if (f2.isNotBlank()) repo.saveVocabulary(
                                    editingVocab?.copy(word = f1.trim(), meaning = f2.trim(), example = f3.trim())
                                        ?: VocabularyEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), f3.trim(), "General", now)
                                )
                                3 -> repo.saveStudySession(
                                    editingSession?.copy(title = f1.trim(), subject = f2.trim(), durationMinutes = f3.toIntOrNull()?.coerceAtLeast(1) ?: 30, notes = notes.trim())
                                        ?: StudySessionEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), now, f3.toIntOrNull()?.coerceAtLeast(1) ?: 30, notes.trim())
                                )
                            }
                        }
                        showAdd = false
                        clearEditing()
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false; clearEditing() }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
