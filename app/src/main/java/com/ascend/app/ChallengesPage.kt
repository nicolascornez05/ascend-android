package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChallengesPage(modifier: Modifier, list: MutableList<Challenge>, repo: LocalRepository, onReward: (String,Int,Int)->Unit) {
    var showAdd by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("7") }
    LazyColumn(modifier.fillMaxSize().background(AscendTheme.background),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Text("OBJECTIFS À COURT TERME",color=AscendTheme.accent,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
            Text("Défis",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
            Text("Transforme tes objectifs en étapes mesurables. Les récompenses sont attribuées une seule fois.",color=AscendTheme.muted,fontSize=12.sp)
            Button(onClick={showAdd=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=AscendTheme.accent)) {
                Icon(Icons.Filled.Add,null); Spacer(Modifier.width(6.dp)); Text("Créer un défi")
            }
        }
        if(list.isEmpty()) item {
            Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.EmojiEvents,null,tint=AscendTheme.accent,modifier=Modifier.size(32.dp))
                    Text("Aucun défi pour le moment",color=Color.White,fontWeight=FontWeight.SemiBold)
                    Text("Crée un défi personnel de quelques jours ou étapes.",color=AscendTheme.muted,fontSize=11.sp)
                }
            }
        }
        items(list.toList(),key={it.id}) { c ->
            val done=c.progress>=c.target
            Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.title,color=Color.White,fontWeight=FontWeight.SemiBold)
                            Text(if(done) "Défi terminé" else "${c.progress} / ${c.target} étapes",color=AscendTheme.muted,fontSize=11.sp)
                        }
                        IconButton(onClick={list.removeAll{it.id==c.id};repo.saveChallenges(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=AscendTheme.muted) }
                    }
                    LinearProgressIndicator(progress={(c.progress.toFloat()/c.target).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=AscendTheme.accent,trackColor=Color(0xFF263244))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Récompense : ${c.rewardXp} XP · ${c.rewardCoins} pièces",color=AscendTheme.muted,fontSize=10.sp,modifier=Modifier.weight(1f))
                        OutlinedButton(enabled=!done,onClick={
                            val next=c.copy(progress=(c.progress+1).coerceAtMost(c.target))
                            val i=list.indexOfFirst{it.id==c.id}; if(i>=0) list[i]=next
                            repo.saveChallenges(list.toList())
                            if(next.progress>=next.target) onReward("challenge:${c.id}",c.rewardXp,c.rewardCoins)
                        }) { Text(if(done) "Terminé" else "Avancer") }
                    }
                }
            }
        }
    }
    if(showAdd) AlertDialog(
        onDismissRequest={showAdd=false},containerColor=AscendTheme.surface,
        title={Text("Nouveau défi",color=Color.White)},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it.take(50)},label={Text("Nom du défi")},singleLine=true)
            OutlinedTextField(target,{target=it.filter(Char::isDigit).take(3)},label={Text("Nombre d'étapes")},singleLine=true)
        }},
        confirmButton={TextButton(enabled=title.isNotBlank()&&(target.toIntOrNull()?:0)>0,onClick={
            list.add(Challenge(repo.nextId(),title.trim(),(target.toIntOrNull()?:1).coerceIn(1,365)))
            repo.saveChallenges(list.toList());title="";target="7";showAdd=false
        }){Text("Créer")}},
        dismissButton={TextButton(onClick={showAdd=false}){Text("Annuler")}}
    )
}
