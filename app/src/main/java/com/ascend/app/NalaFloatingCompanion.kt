package com.ascend.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun NalaFloatingCompanion(currentTab:Int,repo:LocalRepository,onOpenChat:()->Unit,onRewardChanged:()->Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    var celebration by remember { mutableStateOf(false) }
    var showReward by remember { mutableStateOf(false) }
    var rewardMessage by remember { mutableStateOf("") }
    val scale by animateFloatAsState(if(celebration) 1.24f else 1f, spring(dampingRatio=0.35f),label="nala_easter_scale")
    val rotation by animateFloatAsState(if(celebration) 360f else 0f, spring(dampingRatio=0.45f),label="nala_easter_rotation")
    val page = when(currentTab) {0->"Accueil";1->"Sport";2->"Habitudes";3->"Tâches";4->"Objectifs";5->"Routines";6->"Planning";7->"Profil";8->"Statistiques";9->"Défis";10->"Paramètres";11->"Guide";else->"Boutique"}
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
        else -> "Les pièces servent uniquement aux éléments cosmétiques."
    }
    LaunchedEffect(celebration) { if(celebration) { delay(950);celebration=false } }
    Box(Modifier.fillMaxSize().padding(end=14.dp,bottom=22.dp),contentAlignment=Alignment.BottomEnd) {
        Surface(
            modifier=Modifier.size(58.dp).scale(scale).clickable {
                val now=android.os.SystemClock.elapsedRealtime()
                taps=if(now-lastTap>1100L) 1 else taps+1
                lastTap=now
                if(taps>=3) {
                    taps=0
                    celebration=true
                    val awarded=repo.awardOnce("nala_tap_easter_egg:${repo.today()}",20,5)
                    rewardMessage=if(awarded) "Tu as trouvé mon petit secret ! +20 XP et +5 pièces." else "Bien joué, tu as retrouvé mon secret du jour. Reviens demain pour une nouvelle récompense."
                    if(awarded) onRewardChanged()
                    AscendAudio.reward(repo.appPreferences().soundEffects)
                    showReward=true
                }
            },
            color=Color(0xFF142947),shape=RoundedCornerShape(22.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF3569A8)),shadowElevation=8.dp
        ) { Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { NalaMascot(Modifier.size(48.dp),mood=if(celebration)2 else 1) } }
    }
    if(showReward) AlertDialog(
        onDismissRequest={showReward=false},containerColor=AscendTheme.surface,
        title={Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){NalaMascot(Modifier.size(58.dp),mood=2);Column{Text("Secret de Nala",color=Color.White,fontWeight=FontWeight.Bold);Text("Petite surprise",color=AscendTheme.accent,fontSize=10.sp)}}},
        text={Text(rewardMessage,color=AscendTheme.text,fontSize=13.sp)},
        confirmButton={TextButton(onClick={showReward=false;onOpenChat()}){Text("Parler avec Nala",color=AscendTheme.accent)}},
        dismissButton={TextButton(onClick={showReward=false}){Text("Fermer",color=AscendTheme.muted)}}
    )
}
