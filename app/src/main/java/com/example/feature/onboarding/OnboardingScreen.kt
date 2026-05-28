package com.example.feature.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.AccentSand

data class OnboardingStep(
    val emoji: String,
    val titleFr: String,
    val titleWo: String,
    val descFr: String,
    val descWo: String
)

val OnboardingSteps = listOf(
    OnboardingStep(
        emoji = "🌾",
        titleFr = "Gère ton exploitation rurale",
        titleWo = "Mbind sa tool ak sa parcelle",
        descFr = "Suis tes fermes, parcelles, projets agricoles, intrants et tâches quotidiennes en un clin d'œil.",
        descWo = "Ttopal sa tool, sa liggéey, sa parcelles ak say yëf ciy jéego yu siiw ci andd baay."
    ),
    OnboardingStep(
        emoji = "☀️",
        titleFr = "Suivi Météo & Alertes Prix",
        titleWo = "Khabar Météo ak Ndiegu marché",
        descFr = "Reçois en temps réel les prix du marché local et des conseils agricoles agroclimatiques ANACIM.",
        descWo = "Déggal ndiegu marché yi ak xibaaru météo bu woor bu ANACIM andil la say tool."
    ),
    OnboardingStep(
        emoji = "📷",
        titleFr = "Diagnostic par photo IA",
        titleWo = "Khool fébarou sa mbay ak photo",
        descFr = "Prends en photo tout symptôme suspect sur tes plantes pour obtenir instantanément un diagnostic biologique.",
        descWo = "Nataalal say mbay yu fébar ngir xam léegi lane la ak naka lañ koy saafara."
    )
)

@Composable
fun OnboardingScreen(
    onFinished: (selectedLang: String) -> Unit
) {
    var currentStepIdx by remember { mutableStateOf(0) }
    var selectedLang by remember { mutableStateOf("fr") } // fr or wo
    
    val currentStep = OnboardingSteps[currentStepIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --- Top Row: Language Picker ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageBadge(
                label = "FR",
                isSelected = selectedLang == "fr",
                onClick = { selectedLang = "fr" }
            )
            Spacer(modifier = Modifier.width(8.dp))
            LanguageBadge(
                label = "WO",
                isSelected = selectedLang == "wo",
                onClick = { selectedLang = "wo" }
            )
        }

        // --- Central Tutorial Card ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = currentStep.emoji,
                fontSize = 80.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            Text(
                text = if (selectedLang == "fr") currentStep.titleFr else currentStep.titleWo,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = if (selectedLang == "fr") currentStep.descFr else currentStep.descWo,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // --- Bottom Area: Indicators & Buttons ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Step indicator dots
            Row(
                modifier = Modifier.padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OnboardingSteps.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (idx == currentStepIdx) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == currentStepIdx) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStepIdx > 0) {
                    TextButton(
                        modifier = Modifier.heightIn(min = 48.dp),
                        onClick = { currentStepIdx-- }
                    ) {
                        Text(
                            text = if (selectedLang == "fr") "Retour" else "Dellu",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                AbButton(
                    text = if (currentStepIdx == OnboardingSteps.size - 1) {
                        if (selectedLang == "fr") "Commencer" else "Tambali"
                    } else {
                        if (selectedLang == "fr") "Suivant" else "Kananam"
                    },
                    onClick = {
                        if (currentStepIdx < OnboardingSteps.size - 1) {
                            currentStepIdx++
                        } else {
                            onFinished(selectedLang)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LanguageBadge(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) PrimaryGreen else AccentSand)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
