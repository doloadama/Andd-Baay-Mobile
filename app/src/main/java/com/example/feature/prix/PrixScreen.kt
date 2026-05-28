package com.example.feature.prix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.components.AbCard
import com.example.core.designsystem.components.AbStatChip
import com.example.core.designsystem.components.Trend
import com.example.core.network.MarketPriceResponse
import com.example.ui.theme.AccentSand
import com.example.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrixScreen(
    language: String,
    prices: List<MarketPriceResponse>,
    onBack: () -> Unit
) {
    var selectedRegion by remember { mutableStateOf("all") }
    var selectedCrop by remember { mutableStateOf("all") }

    val crops = listOf("all", "Mil", "Sorgho", "Maïs")
    val regions = listOf("all", "Kaolack", "Dakar", "Thiès")

    val filteredPrices = prices.filter {
        (selectedRegion == "all" || it.region.lowercase() == selectedRegion.lowercase()) &&
        (selectedCrop == "all" || it.produit.lowercase() == selectedCrop.lowercase())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == "fr") "Prix du Marché" else "Djeegu Marche",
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
            // --- CROP SELECTOR BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                crops.forEach { crop ->
                    val isSel = selectedCrop == crop
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) PrimaryGreen else AccentSand)
                            .clickable { selectedCrop = crop }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (crop == "all") (if (language == "fr") "Tous" else "Yep") else crop,
                            fontSize = 11.sp,
                            color = if (isSel) Color.White else Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- REGION SELECTOR BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter Region",
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                regions.forEach { reg ->
                    val isSel = selectedRegion == reg
                    Text(
                        text = if (reg == "all") (if (language == "fr") "Toutes régions" else "Yep région") else reg,
                        fontSize = 12.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSel) PrimaryGreen else Color.Gray,
                        modifier = Modifier
                            .clickable { selectedRegion = reg }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // --- PRICES LIST ROWS ---
            if (filteredPrices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (language == "fr") "Aucun relevé disponible" else "Amul ndiegu mbay fi",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text(
                            text = if (language == "fr") "Indice Moyen National" else "Indice Mbeur",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Bento Aggregate Indices Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AbStatChip(
                                value = "305 FCFA",
                                label = "Mil Kaolack",
                                trend = Trend.Up,
                                modifier = Modifier.weight(1f)
                            )
                            AbStatChip(
                                value = "350 FCFA",
                                label = "Maïs Thiès",
                                trend = Trend.Up,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                        Text(
                            text = if (language == "fr") "Détails par Marchés" else "Marché yi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(filteredPrices) { p ->
                        AbCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = p.produit, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "${p.region} • ${p.marche}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${p.prix_moyen} FCFA/kg",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = if (p.variation_pct >= 0) "+${p.variation_pct}%" else "${p.variation_pct}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (p.variation_pct >= 0) PrimaryGreen else Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
