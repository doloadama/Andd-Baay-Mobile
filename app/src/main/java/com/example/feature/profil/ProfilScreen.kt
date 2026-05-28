package com.example.feature.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.core.designsystem.components.ButtonVariant
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.AccentSand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    username: String,
    role: String,
    language: String,
    onLanguageChange: (String) -> Unit,
    onClearCache: () -> Unit,
    onSyncNow: () -> Unit,
    onLogout: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Mon Compte & Profil" else "Bopp ak Comp",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar profile bubble
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🧑‍🌾", fontSize = 48.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = username, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                text = "Rôle: " + when (role.lowercase()) {
                    "owner" -> if (language == "fr") "Propriétaire d'Exploitation" else "Borom Tool"
                    "manager" -> if (language == "fr") "Manager de Coopérative" else "Kalkalatour Coop"
                    "technicien" -> if (language == "fr") "Technicien Agronome" else "Xarala Mbay"
                    else -> if (language == "fr") "Ouvrier Saisonnier / Paysan" else "Baay-kat"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // PREFERENCES AND TOGGLES
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = PrimaryGreen)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = if (language == "fr") "Sélecteur de Langue" else "Lakkoû weñ", fontWeight = FontWeight.SemiBold)
                }

                Row {
                    LanguageToggleChip(label = "Français", isSelected = language == "fr") {
                        onLanguageChange("fr")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LanguageToggleChip(label = "Wolof", isSelected = language == "wo") {
                        onLanguageChange("wo")
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // CLEAR DATABASE LOCAL CACHE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClearCache() }
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, tint = CriticalRed)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = if (language == "fr") "Vider le cache de la base" else "Sottel database bi", fontWeight = FontWeight.SemiBold)
                }
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
            }

            // FORCE WORKMANAGER RESYNCHRONIZE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSyncNow() }
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Sync, contentDescription = null, tint = PrimaryGreen)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = if (language == "fr") "Synchroniser maintenant" else "Sync léegi léegi", fontWeight = FontWeight.SemiBold)
                }
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Log Out Button
            AbButton(
                text = if (language == "fr") "Se Déconnecter" else "Baye liggéey (Dëno)",
                onClick = onLogout,
                variant = ButtonVariant.Danger,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LanguageToggleChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) PrimaryGreen else AccentSand)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
    }
}
