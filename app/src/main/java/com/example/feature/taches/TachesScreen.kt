package com.example.feature.taches

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.database.TacheEntity
import com.example.core.designsystem.components.AbButton
import com.example.core.designsystem.components.AbCard
import com.example.core.designsystem.components.AbTextField
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.AccentSand
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TachesScreen(
    language: String,
    taches: List<TacheEntity>,
    onCompleteTache: (tacheId: String) -> Unit,
    onCreateTache: (titre: String, desc: String, echeance: String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    var titreField by remember { mutableStateOf("") }
    var descField by remember { mutableStateOf("") }
    var dateField by remember { mutableStateOf("2026-05-28") }

    val activeTaches = taches.filter { it.statut == "a_faire" }
    val completedTaches = taches.filter { it.statut == "terminee" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Mes Tâches du Jour" else "Samay Liggéey Tey",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PrimaryGreen,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- ACTIVE CONTRACT WORK SECTION ---
            item {
                Text(
                    text = if (language == "fr") "À Faire" else "Yegëlal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (activeTaches.isEmpty()) {
                item {
                    Text(
                        text = if (language == "fr") "Aucune tâche aujourd'hui ! Bon repos." else "Amul liggéey tey ! Noppalil ku bakh.",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                items(activeTaches, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        language = language,
                        onCompleteClick = { onCompleteTache(task.id) }
                    )
                }
            }

            // --- COMPLETED TASKS SECTION ---
            item {
                Text(
                    text = if (language == "fr") "Terminées" else "Noppi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (completedTaches.isEmpty()) {
                item {
                    Text(
                        text = if (language == "fr") "Aucune tâche encore terminée." else "Yegu mbeur ?",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                items(completedTaches, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        language = language,
                        onCompleteClick = {}
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Modal dialog to create a task
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = if (language == "fr") "Ajouter un Travail" else "Randal Liggéey",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AbTextField(
                        value = titreField,
                        onValueChange = { titreField = it },
                        label = if (language == "fr") "Titre du travail" else "Titre liggéey bi"
                    )

                    AbTextField(
                        value = descField,
                        onValueChange = { descField = it },
                        label = if (language == "fr") "Description" else "Xelal"
                    )

                    AbTextField(
                        value = dateField,
                        onValueChange = { dateField = it },
                        label = if (language == "fr") "Date d'échéance (AAAA-MM-JJ)" else "Echeance bi (AAAA-MM-JJ)"
                    )
                }
            },
            confirmButton = {
                AbButton(
                    text = if (language == "fr") "Ajouter" else "Yokk",
                    onClick = {
                        if (titreField.isNotEmpty()) {
                            onCreateTache(titreField, descField, dateField)
                            showCreateDialog = false
                            titreField = ""
                            descField = ""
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
fun TaskCard(
    task: TacheEntity,
    language: String,
    onCompleteClick: () -> Unit
) {
    val isDone = task.statut == "terminee"

    AbCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCompleteClick,
                enabled = !isDone
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Complete Toggle",
                    tint = if (isDone) SuccessGreen else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.titre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isDone) Color.Gray else MaterialTheme.colorScheme.onSurface
                )
                
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${task.projetNom} • ${task.echeance}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    if (task.pendingSync) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Pending Sync Status",
                            tint = Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
