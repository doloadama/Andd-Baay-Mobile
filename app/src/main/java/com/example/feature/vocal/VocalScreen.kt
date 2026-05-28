package com.example.feature.vocal

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.components.AbButton
import com.example.core.network.VoiceAssistantResponse
import com.example.ui.theme.AccentSand
import com.example.ui.theme.PrimaryGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocalScreen(
    language: String,
    onBack: () -> Unit,
    onSubmitVocal: (audioQueryHandler: (VoiceAssistantResponse) -> Unit) -> Unit
) {
    var isRecording by remember { mutableStateOf(false) }
    var isThinking by remember { mutableStateOf(false) }
    var responseData by remember { mutableStateOf<VoiceAssistantResponse?>(null) }
    
    val coroutineScope = rememberCoroutineScope()

    // Breathing pulse animations for mic
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Assistant Vocal Wolof" else "Wakh ak Papa (Vocal)",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            
            if (!isThinking && responseData == null) {
                // --- INITIAL STATE ---
                Text(
                    text = if (language == "fr") "Pose ta question en Wolof ou Français !" else "Laajyal sa laaj ci Wolof walla Français !",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Large Mic button
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clickable {
                            if (isRecording) {
                                isRecording = false
                                isThinking = true
                                coroutineScope.launch {
                                    delay(2500) // Simulated backend processing Whisper + LLaMa + TTS
                                    onSubmitVocal { res ->
                                        responseData = res
                                        isThinking = false
                                    }
                                }
                            } else {
                                isRecording = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(pulseScale)
                            .clip(CircleShape)
                            .background(if (isRecording) Color.Red.copy(alpha = 0.15f) else PrimaryGreen.copy(alpha = 0.15f))
                    )
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) Color.Red else PrimaryGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Mic Trigger",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = if (isRecording) {
                        if (language == "fr") "J'écoute... Ré-appuyez pour terminer" else "Ma ngi lay déglu... Re-peze ngir paré"
                    } else {
                        if (language == "fr") "Cliquez pour démarrer l'enregistrement" else "Peze ngir firi sa baat"
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (isRecording) Color.Red else Color.Gray,
                    textAlign = TextAlign.Center
                )
            } else if (isThinking) {
                // --- SCALING THINKING STATE ---
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = PrimaryGreen, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (language == "fr") "Traduction & Synthèse en cours..." else "Mbay di khool baat yi...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (responseData != null) {
                // --- HIGH QUALITY TRANSCRIPTION RESPONSE STATE ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Voice Question Query card
                    Text(
                        text = if (language == "fr") "Votre question :" else "Sa laaj bi :",
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = AccentSand,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "🗣️ " + responseData!!.transcription_wo,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "🇫🇷 Traduction : " + responseData!!.traduction_fr,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Voice Answer Response card
                    Text(
                        text = if (language == "fr") "Réponse de Baay Assistant :" else "Tontu bu Papa :",
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = PrimaryGreen.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGreen)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "🇸🇳 " + responseData!!.reponse_wo,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryGreen,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "🇫🇷 " + responseData!!.reponse_fr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AbButton(
                        text = if (language == "fr") "Poser une autre question" else "Laajyal sa laajat",
                        onClick = {
                            responseData = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
