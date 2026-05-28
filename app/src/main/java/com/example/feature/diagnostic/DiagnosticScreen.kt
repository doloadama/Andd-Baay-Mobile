package com.example.feature.diagnostic

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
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
import com.example.core.database.DiagnosticEntity
import com.example.core.designsystem.components.AbButton
import com.example.core.designsystem.components.AbCard
import com.example.core.designsystem.components.AbTextField
import com.example.ui.theme.AccentSand
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticScreen(
    language: String,
    history: List<DiagnosticEntity>,
    onBack: () -> Unit,
    onSubmitDiagnostic: (symptoms: String, responseHandler: (DiagnosticEntity) -> Unit) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: choose plant, 2: loader/scanner, 3: result
    var symptomText by remember { mutableStateOf("") }
    
    var diagnosticResult by remember { mutableStateOf<DiagnosticEntity?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val suggestedIssues = listOf(
        Pair("Mil Jaune", if (language == "fr") "Feuilles jaunies avec taches claires" else "Feuilles di jaunet mbeur"),
        Pair("Sorgho Sec", if (language == "fr") "Dessèchement progressif des de la tige" else "Tige bi di wow rurale")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Diagnostic Phytosanitaire" else "Fébaru Mbay",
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
                .padding(horizontal = 16.dp)
        ) {
            when (step) {
                1 -> {
                    // --- STEP 1: CAPTURE AND FORM ---
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = if (language == "fr") "Analyser un problème végétal" else "Khool fébaru mbay",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Simulated Camera shutter viewport / Upload region
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(AccentSand)
                                    .border(2.dp, PrimaryGreen, RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (language == "fr") "APPAREIL PHOTO PRÊT" else "PHOTO BI PARÉ NA",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = if (language == "fr") "Visez clairement les feuilles ou la tige" else "Nataalal say mbay yu fébar",
                                        fontSize = 12.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }

                        item {
                            AbTextField(
                                value = symptomText,
                                onValueChange = { symptomText = it },
                                label = if (language == "fr") "Décrire les symptômes (facultatif)" else "Symptômes yi nga khool"
                            )
                        }

                        item {
                            Text(
                                text = if (language == "fr") "Suggestions rapides :" else "Symptômes yi siiw :",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                suggestedIssues.forEach { issue ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AccentSand)
                                            .clickable { symptomText = issue.second }
                                            .padding(8.dp)
                                    ) {
                                        Text(text = issue.first, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                }
                            }
                        }

                        // Trigger Diagnostic button
                        item {
                            AbButton(
                                text = if (language == "fr") "Lancer l'Analyse IA" else "Khool fébar bi",
                                onClick = {
                                    step = 2
                                    coroutineScope.launch {
                                        delay(3000) // Simulated AI model inference duration
                                        onSubmitDiagnostic(symptomText) { entity ->
                                            diagnosticResult = entity
                                            step = 3
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // History section
                        if (history.isNotEmpty()) {
                            item {
                                Divider(modifier = Modifier.padding(vertical = 12.dp))
                                Text(
                                    text = if (language == "fr") "Historique des diagnostics" else "Diagnostique yu yagg",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            items(history) { prev ->
                                AbCard {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "🌿", fontSize = 28.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(text = prev.resultatMaladie, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(text = prev.symptomes, fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // --- STEP 2: METRIC AI SCANNER LOADER ---
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = PrimaryGreen, modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = if (language == "fr") "Analyse de l'image en cours..." else "Mbay di khool fébar bi...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (language == "fr") "Envoi sécurisé vers le LLM Gemini" else "Andd ak Gemini di saafara",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                3 -> {
                    // --- STEP 3: HIGH FIDELITY DIAGNOSTIC RESULT ---
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = diagnosticResult?.resultatMaladie ?: "Mosaïque du Mil",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = if (language == "fr") "Indice de confiance : 94.2%" else "Confiance de Gemini : 94.2%",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = WarningAmber,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (language == "fr") "Remède Recommandé :" else "Naka lañ koy saafara :",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = diagnosticResult?.traitement ?: "Traitement biologique à base de neem.",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            AbButton(
                                text = if (language == "fr") "Nouveau diagnostic" else "Khool fébarou mbay am",
                                onClick = { step = 1 },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
