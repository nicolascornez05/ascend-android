
package com.ascend.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NalaFloatingCompanion(currentTab:Int,onOpenChat:()->Unit) {
    var showHelp by remember(currentTab) { mutableStateOf(false) }
    val page = when(currentTab) {
        0 -> "Accueil";1 -> "Sport";2 -> "Habitudes";3 -> "Tâches";4 -> "Objectifs";5 -> "Routines";6 -> "Planning";7 -> "Profil";8 -> "Statistiques";9 -> "Défis";10 -> "Paramètres";11 -> "Guide";13 -> "Administration";else -> "Boutique"
    }
    val tip = when(currentTab) {
        0 -> "Chaque petite action construit ta progression."
        1 -> "La régularité compte plus que la performance parfaite."
        2 -> "Une habitude simple répétée devient une force."
        3 -> "Commence par la tâche la plus importante."
        4 -> "Découpe ton objectif en petites étapes atteignables."
        5 -> "Une routine réaliste vaut mieux qu'un programme impossible."
        6 -> "Prévois du temps pour agir, mais aussi pour souffler."
        7 -> "Ton profil raconte le chemin que tu construis."
        8 -> "Observe tes tendances, pas seulement une journée isolée."
        9 -> "Un défi doit te faire avancer, pas te mettre sous pression."
        10 -> "Ajuste ASCEND pour qu'il corresponde à ton quotidien."
        11 -> "Tu peux revenir au guide dès que tu en as besoin."
        13 -> "Garde une sauvegarde avant toute opération importante."
        else -> "Les pièces servent uniquement aux éléments cosmétiques."
    }
    Box(Modifier.fillMaxSize().padding(end=14.dp,bottom=18.dp),contentAlignment=Alignment.BottomEnd) {
        Surface(
            modifier=Modifier.clickable { showHelp=true },
            color=Color(0xFF142947),
            shape=RoundedCornerShape(22.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF3569A8)),
            shadowElevation=8.dp
        ) {
            Row(Modifier.padding(start=5.dp,end=13.dp,top=5.dp,bottom=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                NalaMascot(Modifier.size(42.dp),mood=1)
                Column(verticalArrangement=Arrangement.spacedBy(1.dp)) {
                    Text("Nala",color=Color.White,fontWeight=FontWeight.Bold,fontSize=11.sp)
                    Text("Un petit conseil ?",color=Color(0xFFB8CBE3),fontSize=9.sp)
                }
            }
        }
    }
    if(showHelp) AlertDialog(
        onDismissRequest={showHelp=false},
        containerColor=Color(0xFF101A29),
        title={Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) { NalaMascot(Modifier.size(54.dp),mood=1); Column { Text("Nala",color=Color.White,fontWeight=FontWeight.Bold);Text("À propos de $page",color=Color(0xFFFFA1C8),fontSize=10.sp) } }},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(tip,color=Color(0xFFE1EAF7),fontSize=13.sp)
            Text("Tu peux ouvrir ma page pour découvrir mes questions et mes réponses prédéfinies.",color=Color(0xFF9AA9BD),fontSize=11.sp)
        }},
        confirmButton={TextButton(onClick={showHelp=false;onOpenChat()}) { Text("Parler avec Nala",color=Color(0xFF80B2FF)) }},
        dismissButton={TextButton(onClick={showHelp=false}) { Text("Fermer",color=Color(0xFF9AA9BD)) }}
    )
}
