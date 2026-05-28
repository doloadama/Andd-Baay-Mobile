package com.example.feature.fermes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.core.network.FermeResponse
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.AccentSand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FermesScreen(
    language: String,
    role: String,
    fermes: List<FermeResponse>,
    onCreateFerme: (nom: String, region: String, surface: Double) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var nomField by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("Kaolack") }
    var surfaceField by remember { mutableStateOf("") }

    val regions = listOf("Kaolack", "Thiès", "Dakar", "Saint-Louis", "Diourbel", "Fatick", "Ziguinchor")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Mes Exploitations" else "Samay Tool",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            // Only owners and cooperative managers can create new farms
            val allowsCreate = role.lowercase() == "owner" || role.lowercase() == "manager"
            if (allowsCreate) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Farm")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (fermes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (language == "fr") "Aucune ferme trouvée. Appuyez sur + pour en ajouter une!" else "Amoul tool yeñ. Peze + ngir yokk sa tool!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(fermes) { ferme ->
                        AbCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🏡", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = ferme.nom,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = ferme.region,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                                    color = AccentSand
                                ) {
                                    Text(
                                        text = "${ferme.superficie_totale} ha",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.Black
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            // Farm Statistics Row (Projects, Members)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ItemStatBadge(label = if (language == "fr") "Projets" else "Mbay", value = ferme.projets_count.toString())
                                ItemStatBadge(label = if (language == "fr") "Membres" else "Mbind", value = ferme.membres_count.toString())
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal popup to create a farm
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = if (language == "fr") "Ajouter une Ferme" else "Yokk Sa Tool",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AbTextField(
                        value = nomField,
                        onValueChange = { nomField = it },
                        label = if (language == "fr") "Nom de la Ferme" else "Turou Tool bi"
                    )

                    AbTextField(
                        value = surfaceField,
                        onValueChange = { surfaceField = it },
                        label = if (language == "fr") "Superficie Totale (en Ha)" else "Superficie bi (Ha)",
                        addonUnit = "ha"
                    )

                    // Region Dropdown representation using standard Chips
                    Text(
                        text = if (language == "fr") "Sélectionner la Région :" else "Tan Sa Région :",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        regions.take(3).forEach { reg ->
                            val isSel = selectedRegion == reg
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) PrimaryGreen else AccentSand)
                                    .clickable { selectedRegion = reg }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = reg,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                AbButton(
                    text = if (language == "fr") "Créer" else "Tambali",
                    onClick = {
                        val surfVal = surfaceField.toDoubleOrNull() ?: 1.0
                        if (nomField.isNotEmpty()) {
                            onCreateFerme(nomField, selectedRegion, surfVal)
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
fun ItemStatBadge(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label: ", fontSize = 13.sp, color = Color.Gray)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
    }
}
