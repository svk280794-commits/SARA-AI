package com.example.sara

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var speechCallback: ((String) -> Unit)? = null

    private val requestAudio = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListeningInternal()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        }
        setContent {
            SaraScreen(
                onSpeak = { speak(it) },
                onListen = { callback ->
                    speechCallback = callback
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED) {
                        startListeningInternal()
                    } else requestAudio.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("mr", "IN")
        }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sara_reply")
    }

    private fun startListeningInternal() {
        val recognizer = speechRecognizer ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "mr-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "SARA ला सांगा…")
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                if (text.isNotBlank()) speechCallback?.invoke(text)
            }
            override fun onError(error: Int) { speechCallback?.invoke("") }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun SaraScreen(
    onSpeak: (String) -> Unit,
    onListen: ((String) -> Unit) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf("SARA" to "हाय! मी SARA. आज मी तुझी कशी मदत करू? ❤️"))
    }
    var pendingTask by remember { mutableStateOf<String?>(null) }

    fun respond(userText: String) {
        if (userText.isBlank()) return
        messages = messages + ("तू" to userText)
        val answer = when {
            userText.contains("नमस्कार") || userText.contains("हाय") ->
                "हाय! 😊 सांग, आज काय करूया?"
            userText.contains("वेळ") || userText.contains("तारीख") ->
                "मी सध्या फोनवरील वेळ/तारीख थेट वाचण्याची सुविधा जोडत आहे."
            userText.contains("reminder") || userText.contains("आठवण") ->
                "नक्की. Reminder तयार करण्याआधी तारीख आणि वेळ विचारून तुझी परवानगी घेईन."
            else ->
                "मी तुझं म्हणणं ऐकलं. सध्या माझा हा Starter Mode आहे. Online AI आणि फोनवरील अधिक कामांसाठी पुढील आवृत्तीत सुरक्षित integrations जोडू."
        }
        messages = messages + ("SARA" to answer)
        onSpeak(answer)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFB6A0FF),
        background = Color(0xFF090B18),
        surface = Color(0xFF171A2B)
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF17133A), Color(0xFF080A16))))
                .padding(18.dp)
        ) {
            Text("SARA", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("YOUR PERSONAL AI COMPANION", color = Color(0xFFB8B1D9), fontSize = 10.sp)
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(190.dp)
                    .background(
                        Brush.radialGradient(listOf(Color(0xFF6952C9), Color(0xFF20234D), Color.Transparent)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(126.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFFBBA8FF), Color(0xFF5546B8))), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("S", color = Color.White, fontSize = 66.sp, fontWeight = FontWeight.Light)
                }
            }
            Text("Online + Offline Starter", color = Color(0xFFB8B1D9), fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { item ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xCC171A2B), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(item.first, color = Color(0xFFBBA8FF), fontWeight = FontWeight.Bold)
                        Text(item.second, color = Color.White)
                    }
                }
            }
            pendingTask?.let {
                Text("परवानगी आवश्यक: $it", color = Color(0xFFFFD98A))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { pendingTask = null }) { Text("परवानगी द्या") }
                    OutlinedButton(onClick = { pendingTask = null }) { Text("नकार द्या") }
                }
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("SARA ला मेसेज कर…") },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { val text = input; input = ""; respond(text) }
                ) { Text("Send") }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onListen { spoken ->
                            if (spoken.isNotBlank()) respond(spoken)
                        }
                    }
                ) { Text("🎙 बोल") }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "टीप: हा सुरुवातीचा demo आहे. पूर्ण AI, खरे offline language model, app-control आणि reminders अजून जोडलेले नाहीत.",
                color = Color(0xFFAAA6C2), fontSize = 10.sp
            )
        }
    }
}
