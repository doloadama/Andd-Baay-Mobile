package com.example.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.components.AbButton
import com.example.core.designsystem.components.AbCard
import com.example.core.designsystem.components.AbStatChip
import com.example.core.network.ArticleResponse
import com.example.core.network.DashboardResponse
import com.example.core.network.FermeResponse
import com.example.core.network.MarketAlertResponse
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    username: String,
    role: String,
    language: String,
    activeFermeNom: String?,
    dashboardInfo: DashboardResponse?,
    fermes: List<FermeResponse>,
    alertes: List<MarketAlertResponse>,
    news: List<ArticleResponse>,
    onSelectFerme: (FermeResponse) -> Unit,
    onNavigateToSection: (String) -> Unit,
    onQuickAction: (String) -> Unit,
    onRefresh: () -> Unit
) {
    var showFermeSheet by remember { mutableStateOf(false) }

    val isBaaySimple = role.lowercase() == "ouvrier" || role.lowercase() == "laborer"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (language == "fr") "Bonjour, $username" else "Asalaa maalekum, $username",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "28 mai 2026",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Active Farm selection indicator badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(PrimaryGreen.copy(alpha = 0.1f))
                                .clickable { showFermeSheet = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = activeFermeNom ?: (if (language == "fr") "Maison" else "Keur"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // --- BAAY SIMPLE WORKER VIEW (Exclusive minimalist cards + Audio Micro) ---
            if (isBaaySimple) {
                item {
                    Text(
                        text = if (language == "fr") "Mode Baay Simple (Ouvrier)" else "Tan Baay Simple (Baay-kat)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarningAmber,
                        modifier = Modifier
                            .background(WarningAmber.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }

                // GIGANTIC AUDIO MIC
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQuickAction("vocal") },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Microphone voice assistant",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (language == "fr") "MICRO VOCAL WOLOF" else "MICRO VOCAL WOLOF",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == "fr") "Appuie long pour parler avec Baay" else "Wakh ak Papa (Wolof / Français)",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Simple Tasks card
                item {
                    AbCard(
                        modifier = Modifier.clickable { onNavigateToSection("taches") },
                        elevation = 2.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (language == "fr") "Tâches Assignées" else "Liggéey yi lay xar",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = if (language == "fr") "${dashboardInfo?.taches_du_jour_count ?: 3} tâches à faire aujourd'hui" else "${dashboardInfo?.taches_du_jour_count ?: 3} liggéey tey",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                item {
                    // Diagnostic button
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQuickAction("diagnostic") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "📷", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (language == "fr") "Diagnostic Plante" else "Khool fébaru mbay",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (language == "fr") "Prends une photo pour analyser" else "Nataalal sa mbay",
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            } else {
                
                // --- FULL BENTO DASHBOARD (For Owner/Manager/Technician) ---

                // WEATHER AGRO BANNER
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (language == "fr") "Conseil Agroclimat ANACIM" else "Xelal d'ANACIM",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = PrimaryGreenDark
                                    )
                                    Text(
                                        text = "${dashboardInfo?.meteo_temperature ?: 34.5}°C • ${dashboardInfo?.meteo_description ?: "Ensoleillé"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(text = "☀️", fontSize = 36.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = dashboardInfo?.meteo_conseil ?: "Attention forte chaleur, hydratez les pépinières.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // PRICE CRITICAL ALERTS STREAM
                if (alertes.isNotEmpty()) {
                    item {
                        Column {
                            Text(
                                text = if (language == "fr") "Bandeau d'Alerte Marchés" else "Xibaar Ndiegu Marché",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CriticalRed.copy(alpha = 0.08f))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    alertes.forEach { alerte ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "🚨", modifier = Modifier.padding(end = 8.dp))
                                            Text(
                                                text = alerte.message,
                                                fontSize = 13.sp,
                                                color = CriticalRed,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
 
                               // BENTO SQUARES ROW (Weather & Tasks counter)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Task Summary box (Bento Grey Lavender themed)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clickable { onNavigateToSection("taches") },
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TaskAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = (dashboardInfo?.taches_du_jour_count ?: 3).toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                    Text(
                                        text = if (language == "fr") "Tâches Aujourd'hui" else "Liggéey tey",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
 
                        // Yield estimation total (Bento Soft Pink themed)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .clickable { onNavigateToSection("previsions") },
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "${dashboardInfo?.rendement_estime_total_kg ?: 4250} kg",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiary
                                    )
                                    Text(
                                        text = if (language == "fr") "Prévisions Rendement" else "Rendement mbay",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                // QUICK ACTIONS (Diagnostics & Vocals)
                item {
                    Text(
                        text = if (language == "fr") "Services Rapides" else "Ligéey yu yaw",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onQuickAction("diagnostic") },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "📷", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (language == "fr") "Diagnostic Photo" else "Nataal Mbay",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onQuickAction("vocal") },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "🎤", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (language == "fr") "Assistant Wolof" else "Wakh ak baay",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // RECENT AGRICULTURAL NEWS
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == "fr") "Actualités & Conseils" else "Xibaar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == "fr") "Voir tout" else "Khool yep",
                            color = PrimaryGreen,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable { onNavigateToSection("actualites") }
                        )
                    }
                }

                items(news.take(3)) { article ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQuickAction("news_url||${article.url}") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AccentSand),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (article.source == "ANACIM") "🌧️" else "📰",
                                    fontSize = 28.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = article.source,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen,
                                        modifier = Modifier
                                            .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = article.date, fontSize = 11.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = article.titre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            
            // Layout padding
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    // --- Bottom Sheet: Select Active Farm ---
    if (showFermeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFermeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = if (language == "fr") "Sélectionner la ferme active :" else "Tanal sa tool :",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (fermes.isEmpty()) {
                    Text(text = "Aucune ferme disponible", modifier = Modifier.padding(bottom = 16.dp))
                } else {
                    fermes.forEach { ferme ->
                        val isSelected = activeFermeNom == ferme.nom
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) PrimaryGreen.copy(alpha = 0.1f) else Color.Transparent)
                                .clickable {
                                    onSelectFerme(ferme)
                                    showFermeSheet = false
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🏡", fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = ferme.nom,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(text = ferme.region, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
