package com.gramawaste.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramawaste.tracker.model.WasteCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WasteGuideScreen(onBack: () -> Unit) {

    val categories = listOf(
        WasteCategory(
            title = "Wet Waste",
            titleKannada = "ಒದ್ದೆ ತ್ಯಾಜ್ಯ",
            emoji = "🟢",
            color = 0xFF2E7D32,
            examples = listOf("Vegetable peels 🥕", "Fruit scraps 🍌", "Cooked food leftovers 🍛",
                "Tea/coffee grounds ☕", "Egg shells 🥚", "Flower waste 🌸", "Garden leaves 🍃")
        ),
        WasteCategory(
            title = "Dry Waste",
            titleKannada = "ಒಣ ತ್ಯಾಜ್ಯ",
            emoji = "🔵",
            color = 0xFF1565C0,
            examples = listOf("Paper & cardboard 📄", "Plastic bottles 🧴", "Glass bottles 🍶",
                "Metal tins 🥫", "Old clothes 👕", "Newspapers 📰", "Plastic bags 🛍️")
        ),
        WasteCategory(
            title = "Hazardous Waste",
            titleKannada = "ಅಪಾಯಕಾರಿ ತ್ಯಾಜ್ಯ",
            emoji = "🔴",
            color = 0xFFC62828,
            examples = listOf("Batteries 🔋", "Old medicines 💊", "Bulbs & tubelights 💡",
                "Paint cans 🎨", "Insecticide bottles 🧪", "Thermometers 🌡️")
        ),
        WasteCategory(
            title = "E-Waste",
            titleKannada = "ಇ-ತ್ಯಾಜ್ಯ",
            emoji = "🟡",
            color = 0xFFF9A825,
            examples = listOf("Old mobile phones 📱", "Chargers & cables 🔌", "Broken TVs 📺",
                "Old computers 💻", "Keyboards & mice 🖱️", "Earphones 🎧")
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Waste Guide")
                        Text("ತ್ಯಾಜ್ಯ ಮಾರ್ಗದರ್ಶಿ", fontSize = 12.sp, color = Color(0xFFB9F6CA))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("♻️", fontSize = 28.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Separate waste at source!", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Text("ಮೂಲದಲ್ಲಿ ತ್ಯಾಜ್ಯ ಬೇರ್ಪಡಿಸಿ!", fontSize = 13.sp, color = Color(0xFF558B2F))
                        }
                    }
                }
            }
            items(categories) { cat ->
                WasteCategoryCard(cat)
            }
        }
    }
}

@Composable
fun WasteCategoryCard(cat: WasteCategory) {
    val bgColor = Color(cat.color)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgColor)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cat.emoji, fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(cat.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(cat.titleKannada, color = Color(0xCCFFFFFF), fontSize = 14.sp)
                    }
                }
            }
            // Examples
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cat.examples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(bgColor, shape = RoundedCornerShape(50))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(example, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
