package com.example.feature.projets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.components.AbButton
import com.example.core.designsystem.components.AbCard
import com.example.core.designsystem.components.AbTextField
import com.example.core.network.ProjetResponse
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.AccentSand
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjetsScreen(
    language: String,
    projets: List<ProjetResponse>,
    onCreateProjet: (nom: String, culture: String, surface: Double, dateSemis: String) -> Unit,
    onUpdateVegetatif: (projectId: String, stars: Int) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("all") } // all, en_cours, completed

    var nomField by remember { mutableStateOf("") }
    var cultureField by remember { mutableStateOf("Mil") }
    var surfaceField by remember { mutableStateOf("") }
    var dateField by remember { mutableStateOf("2026-05-01") }

    val crops = listOf("Mil", "Sorgho", "Maïs", "Arachide", "Niébé")

    val filteredProjets = projets.filter {
        selectedFilter == "all" || (selectedFilter == "en_cours" && it.statut == "en_cours") || (selectedFilter == "cloture" && it.statut == "cloture")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Projets Agricoles" else "Parcelles & Mbay",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PrimaryGreen,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Project")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // --- TOP FILTER TABS ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterTabButton(
                    label = if (language == "fr") "Tous" else "Yep",
                    isSelected = selectedFilter == "all",
                    onClick = { selectedFilter = "all" }
                )
                FilterTabButton(
                    label = if (language == "fr") "En cours" else "Liggéey",
                    isSelected = selectedFilter == "en_cours",
                    onClick = { selectedFilter = "en_cours" }
                )
                FilterTabButton(
                    label = if (language == "fr") "Clôturés" else "Noppi",
                    isSelected = selectedFilter == "cloture",
                    onClick = { selectedFilter = "cloture" }
                )
            }

            // --- PROJECTS LIST ---
            if (filteredProjets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (language == "fr") "Aucun projet agricole en cours" else "Amoul liggeye mbay légui",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(filteredProjets) { projet ->
                        AbCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val cropEmoji = when (projet.culture.lowercase()) {
                                        "mil" -> "🌾"
                                        "sorgho" -> "🌱"
                                        "maïs" -> "🌽"
                                        "arachide" -> "🥔"
                                        else -> "🌿"
                                    }
                                    
                                    Text(text = cropEmoji, fontSize = 36.sp)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = projet.nom,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "${projet.culture} • ${projet.superficie} ha",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Badge(
                                    containerColor = if (projet.statut == "en_cours") PrimaryGreen.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                                    contentColor = if (projet.statut == "en_cours") PrimaryGreen else Color.DarkGray
                                ) {
                                    Text(
                                        text = if (projet.statut == "en_cours") (if (language == "fr") "Actif" else "Liggéey") else (if (language == "fr") "Fermé" else "Noppi"),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Simulated vegetation health (état végétatif)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (language == "fr") "Santé Végétatrice (Santé mbay) :" else "Kool fébaru Sa mbay :",
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        for (i in 1..5) {
                                            Icon(
                                                imageVector = if (i <= projet.etat_vegetatif) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = null,
                                                tint = WarningAmber,
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clickable { onUpdateVegetatif(projet.id, i) }
                                            )
                                        }
                                    }
                                }
                                
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = if (language == "fr") "Semé le" else "Mbay bi", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = projet.date_semis, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Progress bar
                            val progress = 0.65f // Simulated crop growth progress
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .height(8.dp),
                                color = PrimaryGreen,
                                trackColor = AccentSand
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to add a project
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = if (language == "fr") "Démarrer un Projet" else "Yokk sa Liggeey mbay",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AbTextField(
                        value = nomField,
                        onValueChange = { nomField = it },
                        label = if (language == "fr") "Nom du projet" else "Turou liggéey bi"
                    )

                    AbTextField(
                        value = surfaceField,
                        onValueChange = { surfaceField = it },
                        label = if (language == "fr") "Superficie de la parcelle (en Ha)" else "Superficie bi (Ha)",
                        addonUnit = "ha"
                    )

                    AbTextField(
                        value = dateField,
                        onValueChange = { dateField = it },
                        label = if (language == "fr") "Date du semis (AAAA-MM-JJ)" else "Besub mbay bi (AAAA-MM-JJ)"
                    )

                    Text(text = if (language == "fr") "Culture :" else "Mbay bi :", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        crops.take(3).forEach { c ->
                            val isS = cultureField == c
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isS) PrimaryGreen else AccentSand)
                                    .clickable { cultureField = c }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = c,
                                    fontSize = 12.sp,
                                    color = if (isS) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                AbButton(
                    text = if (language == "fr") "Lancer" else "Tambali",
                    onClick = {
                        val surf = surfaceField.toDoubleOrNull() ?: 1.0
                        if (nomField.isNotEmpty()) {
                            onCreateProjet(nomField, cultureField, surf, dateField)
                            showCreateDialog = false
                            nomField = ""
                            surfaceField = ""
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(text = if (language == "fr") "Annuler" else "Bayyi")
                }
            }
        )
    }
}

@Composable
fun FilterTabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) PrimaryGreen else AccentSand)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}
