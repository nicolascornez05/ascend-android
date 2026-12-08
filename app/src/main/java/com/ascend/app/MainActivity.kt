package com.ascend.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF05070C)
private val Panel = Color(0xFF111722)
private val Blue = Color(0xFF3987FF)
private val Muted = Color(0xFF929EAF)
private val White = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AscendApp() }
    }
}

@Composable
private fun AscendApp() {
    var selected by remember { mutableStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Blue,
            background = Night,
            surface = Panel,
            onBackground = White,
            onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0B1018), contentColor = White) {
                    val items = listOf(
                        Triple("Accueil", Icons.Filled.Home, 0),
                        Triple("Activités", Icons.Filled.FitnessCenter, 1),
                        Triple("Objectifs", Icons.Filled.Flag, 2),
                        Triple("Profil", Icons.Filled.Person, 3)
                    )
                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Blue,
                                selectedTextColor = Blue,
                                indicatorColor = Blue.copy(alpha = 0.14f),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> PlaceholderScreen("Activités", "Ton espace sport et mouvement.")
                2 -> PlaceholderScreen("Objectifs", "Transforme tes intentions en actions.")
                else -> PlaceholderScreen("Profil", "Ton parcours ASCEND commence ici.")
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Night),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ASCEND", color = Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Construis ta constance.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Chaque effort compte.", color = Muted, fontSize = 14.sp)
                }
                Box(Modifier.size(46.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Blue, modifier = Modifier.size(25.dp))
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("TON JOUR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.weight(1f))
                        Text("NIVEAU 1", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Prêt à progresser ?", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Commence par une petite action. La régularité fera la différence.", color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                    LinearProgressIndicator(
                        progress = { 0f },
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = Blue,
                        trackColor = Color(0xFF263244)
                    )
                    Text("0 XP aujourd'hui · Le départ se fait maintenant", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item {
            SectionTitle("Vue d'ensemble", "Aujourd'hui")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("0", "Habitudes", Icons.Filled.CheckCircle, Modifier.weight(1f))
                StatCard("0 min", "Activité", Icons.Filled.Timer, Modifier.weight(1f))
            }
        }
        item {
            SectionTitle("À faire aujourd'hui", "Ta journée")
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    EmptyLine(Icons.Filled.Flag, "Définis ton premier objectif")
                    HorizontalDivider(color = Color(0xFF263244))
                    EmptyLine(Icons.Filled.Repeat, "Ajoute une habitude")
                    HorizontalDivider(color = Color(0xFF263244))
                    EmptyLine(Icons.Filled.DirectionsRun, "Planifie une activité")
                }
            }
        }
        item {
            Text("La discipline se construit un jour à la fois.", color = Muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun StatCard(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = Blue)
            Text(value, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun EmptyLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Blue, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = White, fontSize = 14.sp)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Muted)
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Night).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(20.dp))
        Text("Disponible dans une prochaine étape de développement.", color = Blue, fontSize = 13.sp)
    }
}
