package com.gramawaste.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FeatureCard(
    val emoji: String,
    val title: String,
    val kannada: String,
    val subtitle: String,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenMap: () -> Unit,
    onReportBlackspot: () -> Unit,
    onWasteGuide: () -> Unit,
    onAdminMap: () -> Unit
) {
    val features = listOf(
        FeatureCard("🗺️", "Live Map", "ನೇರ ನಕ್ಷೆ", "Track tractor in real-time", Color(0xFF1565C0), onOpenMap),
        FeatureCard("📍", "Report Blackspot", "ಕಪ್ಪು ತಾಣ", "Report illegal dumping", Color(0xFFC62828), onReportBlackspot),
        FeatureCard("♻️", "Waste Guide", "ತ್ಯಾಜ್ಯ ಮಾರ್ಗದರ್ಶಿ", "Dry vs Wet waste", Color(0xFF2E7D32), onWasteGuide),
        FeatureCard("🏛️", "Admin View", "ಆಡಳಿತ ನಕ್ಷೆ", "Panchayat dashboard", Color(0xFF6A1B9A), onAdminMap),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Grama Waste Tracker", fontWeight = FontWeight.Bold)
                        Text("ಗ್ರಾಮ ತ್ಯಾಜ್ಯ ಟ್ರ್ಯಾಕರ್", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Status banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🚛", fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Kachara Gaadi is Active", fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                        Text("Currently collecting in Ward 3", fontSize = 13.sp, color = Color(0xFF558B2F))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("What do you need?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(features) { feature ->
                    FeatureCardItem(feature)
                }
            }
        }
    }
}

@Composable
fun FeatureCardItem(feature: FeatureCard) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { feature.onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = feature.color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(feature.emoji, fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(feature.title, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(feature.kannada, color = Color(0xCCFFFFFF), fontSize = 12.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(feature.subtitle, color = Color(0xAAFFFFFF), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}
