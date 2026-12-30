package app.faylumi.features.voice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

@Composable
fun VoiceScreen(container: AppContainer, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    val speechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { code ->
            ttsReady = code == TextToSpeech.SUCCESS
            if (ttsReady) instance?.language = Locale.getDefault()
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        status = context.getString(if (granted) R.string.voice_mic_granted else R.string.voice_mic_denied)
    }

    val sttLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val first = matches?.firstOrNull()
        if (!first.isNullOrBlank()) {
            text = if (text.isBlank()) first else "$text $first"
            status = context.getString(R.string.voice_captured)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.module_voice), onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(stringResource(R.string.voice_disclaimer), style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.voice_tts_ready, stringResource(if (ttsReady) R.string.voice_yes else R.string.voice_tts_unavail)),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            stringResource(R.string.voice_stt_status, stringResource(if (speechAvailable) R.string.voice_stt_avail else R.string.voice_stt_unavail)),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(stringResource(R.string.voice_input_label)) },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )

                    status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!ttsReady || text.isBlank()) {
                                    status = context.getString(R.string.voice_tts_prompt)
                                } else {
                                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "faylumi_tts")
                                    status = context.getString(R.string.voice_reading)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            androidx.compose.material3.Icon(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_speaker),
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(stringResource(R.string.voice_read_aloud))
                        }
                        OutlinedButton(
                            onClick = {
                                if (!speechAvailable) {
                                    status = context.getString(R.string.voice_stt_missing)
                                } else if (!hasMicPermission) {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                                    }
                                    runCatching { sttLauncher.launch(intent) }
                                        .onFailure { status = context.getString(R.string.voice_stt_error) }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            androidx.compose.material3.Icon(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_mic),
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(stringResource(R.string.voice_dictate))
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                val now = System.currentTimeMillis()
                                scope.launch {
                                    container.repository.saveNote(
                                        NoteEntity(UUID.randomUUID().toString(), text.take(40).trim(), text.trim(), "NOTE", null, null, "voice", false, false, now, now)
                                    )
                                    status = context.getString(R.string.voice_saved_library)
                                    text = ""
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.voice_save_note)) }
                }
            }
        }
    }
}
