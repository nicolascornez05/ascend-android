package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    var description by remember { mutableStateOf("") };var category by remember { mutableStateOf("Personnel") };var duration by remember { mutableStateOf("7") };var unit by remember { mutableStateOf("étapes") };var xp by remember { mutableStateOf("50") };var coins by remember { mutableStateOf("10") }
    LazyColumn(modifier.fillMaxSize().background(Color(0xFF05070C)),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Text("OBJECTIFS À COURT TERME",color=Color(0xFF3987FF),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
            Text("Défis",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
            Text("Transforme tes objectifs en étapes mesurables. Les récompenses sont attribuées une seule fois.",color=Color(0xFF929EAF),fontSize=12.sp)
            Button(onClick={showAdd=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF3987FF))) {
                Icon(Icons.Filled.Add,null); Spacer(Modifier.width(6.dp)); Text("Créer un défi")
            }
        }
        if(list.isEmpty()) item {
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111722)),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.EmojiEvents,null,tint=Color(0xFF3987FF),modifier=Modifier.size(32.dp))
                    Text("Aucun défi pour le moment",color=Color.White,fontWeight=FontWeight.SemiBold)
                    Text("Crée un défi personnel de quelques jours ou étapes.",color=Color(0xFF929EAF),fontSize=11.sp)
                }
            }
        }
        items(list.toList(),key={it.id}) { c ->
            val done=c.progress>=c.target
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111722)),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.title,color=Color.White,fontWeight=FontWeight.SemiBold)
                            Text(if(done) "Défi terminé" else "${c.progress} / ${c.target} ${c.unit}",color=Color(0xFF929EAF),fontSize=11.sp)
                            Text("${c.category} · ${c.durationDays} jours",color=Color(0xFF3987FF),fontSize=10.sp)
                            if(c.description.isNotBlank()) Text(c.description,color=Color(0xFF929EAF),fontSize=11.sp)
                        }
                        IconButton(onClick={list.removeAll{it.id==c.id};repo.saveChallenges(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Color(0xFF929EAF)) }
                    }
                    LinearProgressIndicator(progress={(c.progress.toFloat()/c.target).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=Color(0xFF3987FF),trackColor=Color(0xFF263244))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Récompense : ${c.rewardXp} XP · ${c.rewardCoins} pièces",color=Color(0xFF929EAF),fontSize=10.sp,modifier=Modifier.weight(1f))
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
    if(showAdd) AlertDialog(onDismissRequest={showAdd=false},containerColor=Color(0xFF111722),title={Text("Créer un défi détaillé",color=Color.White)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it.take(60)},label={Text("Nom du défi *")},singleLine=true)
            OutlinedTextField(description,{description=it.take(300)},label={Text("Description et règles")},minLines=2)
            Text("Domaine",color=Color(0xFF929EAF),fontSize=11.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { listOf("Personnel","Sport","Santé","Organisation","Bien-être").forEach { v -> FilterChip(selected=category==v,onClick={category=v},label={Text(v,fontSize=9.sp)}) } }
            OutlinedTextField(target,{target=it.filter(Char::isDigit).take(4)},label={Text("Objectif chiffré")},singleLine=true)
            OutlinedTextField(unit,{unit=it.take(20)},label={Text("Unité : jours, séances, km…")},singleLine=true)
            OutlinedTextField(duration,{duration=it.filter(Char::isDigit).take(3)},label={Text("Durée du défi (jours)")},singleLine=true)
            OutlinedTextField(xp,{xp=it.filter(Char::isDigit).take(4)},label={Text("Récompense XP")},singleLine=true)
            OutlinedTextField(coins,{coins=it.filter(Char::isDigit).take(4)},label={Text("Récompense pièces")},singleLine=true)
        }},
        confirmButton={TextButton(enabled=title.isNotBlank()&&(target.toIntOrNull()?:0)>0&&(duration.toIntOrNull()?:0)>0,onClick={list.add(Challenge(repo.nextId(),title.trim(),(target.toIntOrNull()?:1).coerceIn(1,9999),0,(xp.toIntOrNull()?:50).coerceIn(0,9999),(coins.toIntOrNull()?:10).coerceIn(0,9999),description.trim(),category,(duration.toIntOrNull()?:7).coerceIn(1,365),unit.ifBlank{"étapes"}));repo.saveChallenges(list.toList());title="";description="";target="7";duration="7";showAdd=false}){Text("Créer")}},
        dismissButton={TextButton(onClick={showAdd=false}){Text("Annuler")}})
}
