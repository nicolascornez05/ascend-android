package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private val PlannerNight = Color(0xFF05070C)
private val PlannerPanel = Color(0xFF111722)
private val PlannerBlue = Color(0xFF3987FF)
private val PlannerMuted = Color(0xFF929EAF)
private val PlannerWhite = Color(0xFFF4F7FC)
private val PlannerLine = Color(0xFF263244)

@Composable
fun PlannerPage(modifier: Modifier, entries: MutableList<PlannerEntry>, repo: LocalRepository) {
    var weekOffset by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAdd by remember { mutableStateOf(false) }
    val startOfWeek = LocalDate.now().plusWeeks(weekOffset.toLong()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val endOfWeek = startOfWeek.plusDays(6)
    val days = (0..6).map { startOfWeek.plusDays(it.toLong()) }
    val selectedEntries = entries.filter { it.date == selectedDate.toString() }.sortedBy { it.time }
    val weekEntries = entries.count { entry ->
        runCatching { LocalDate.parse(entry.date) }.getOrNull()?.let { d -> !d.isBefore(startOfWeek) && !d.isAfter(endOfWeek) } == true
    }
    val dayFormat = DateTimeFormatter.ofPattern("dd/MM")
    val titleFormat = DateTimeFormatter.ofPattern("d MMMM yyyy")
    LazyColumn(
        modifier.fillMaxSize().background(PlannerNight),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ORGANISATION PERSONNELLE",color=PlannerBlue,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text("Mon planning",color=PlannerWhite,fontSize=27.sp,fontWeight=FontWeight.Bold)
            Text("Prépare ta semaine et garde tes rendez-vous au même endroit.",color=PlannerMuted,fontSize=12.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=PlannerPanel),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("SEMAINE",color=PlannerMuted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
                            Text("${startOfWeek.format(dayFormat)} – ${endOfWeek.format(dayFormat)}",color=PlannerWhite,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        }
                        IconButton(onClick={
                            weekOffset--
                            selectedDate=LocalDate.now().plusWeeks(weekOffset.toLong()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                        }) { Icon(Icons.Filled.ChevronLeft,"Semaine précédente",tint=PlannerMuted) }
                        IconButton(onClick={weekOffset=0;selectedDate=LocalDate.now()}) {
                            Icon(Icons.Filled.Today,"Cette semaine",tint=PlannerBlue)
                        }
                        IconButton(onClick={
                            weekOffset++
                            selectedDate=LocalDate.now().plusWeeks(weekOffset.toLong()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                        }) { Icon(Icons.Filled.ChevronRight,"Semaine suivante",tint=PlannerMuted) }
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        days.forEach { day ->
                            val active = day == selectedDate
                            val dayName = day.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT,java.util.Locale.FRENCH).replaceFirstChar { it.uppercase() }
                            val count = entries.count { it.date == day.toString() }
                            Surface(
                                onClick={selectedDate=day},
                                modifier=Modifier.weight(1f),
                                color=if(active) Color(0xFF17345A) else Color(0xFF0A101A),
                                shape=RoundedCornerShape(12.dp),
                                border=if(active) androidx.compose.foundation.BorderStroke(1.dp,PlannerBlue) else null
                            ) {
                                Column(Modifier.padding(vertical=9.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                    Text(dayName,color=if(active) PlannerBlue else PlannerMuted,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                    Text(day.dayOfMonth.toString(),color=PlannerWhite,fontSize=15.sp,fontWeight=FontWeight.Bold)
                                    Box(Modifier.size(5.dp).background(if(count>0) PlannerBlue else Color.Transparent,RoundedCornerShape(50)))
                                }
                            }
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("$weekEntries événement(s) cette semaine",color=PlannerMuted,fontSize=11.sp,modifier=Modifier.weight(1f))
                        TextButton(onClick={selectedDate=LocalDate.now();weekOffset=0}) { Text("Aujourd'hui",color=PlannerBlue) }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(selectedDate.format(titleFormat).replaceFirstChar { it.uppercase() },color=PlannerWhite,fontSize=19.sp,fontWeight=FontWeight.Bold)
                    Text("${selectedEntries.size} événement(s) prévu(s)",color=PlannerMuted,fontSize=11.sp)
                }
                Button(onClick={showAdd=true},colors=ButtonDefaults.buttonColors(containerColor=PlannerBlue),contentPadding=PaddingValues(horizontal=14.dp,vertical=10.dp)) {
                    Icon(Icons.Filled.Add,null);Spacer(Modifier.width(5.dp));Text("Ajouter")
                }
            }
        }
        if(selectedEntries.isEmpty()) {
            item {
                Card(colors=CardDefaults.cardColors(containerColor=PlannerPanel),shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Filled.EventNote,null,tint=PlannerBlue,modifier=Modifier.size(28.dp))
                        Text("Journée libre",color=PlannerWhite,fontWeight=FontWeight.SemiBold)
                        Text("Ajoute un rendez-vous, une activité ou un rappel personnel.",color=PlannerMuted,fontSize=11.sp)
                    }
                }
            }
        } else {
            items(selectedEntries,key={it.id}) { entry ->
                Card(colors=CardDefaults.cardColors(containerColor=PlannerPanel),shape=RoundedCornerShape(17.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(entry.time,color=PlannerBlue,fontSize=15.sp,fontWeight=FontWeight.Bold)
                            Box(Modifier.width(2.dp).height(30.dp).background(PlannerLine))
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text(entry.title,color=PlannerWhite,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                            Text("${entry.category} · ${entry.durationMinutes} min · Priorité ${entry.priority}",color=PlannerBlue,fontSize=10.sp)
                            if(entry.description.isNotBlank()) Text(entry.description,color=PlannerMuted,fontSize=11.sp)
                            if(entry.location.isNotBlank()) Text("Lieu : ${entry.location}",color=PlannerMuted,fontSize=10.sp)
                            if(entry.notes.isNotBlank()) Text(entry.notes,color=PlannerMuted,fontSize=11.sp)
                        }
                        IconButton(onClick={entries.removeAll { it.id==entry.id };repo.savePlannerEntries(entries.toList())}) {
                            Icon(Icons.Filled.DeleteOutline,"Supprimer l'événement",tint=PlannerMuted)
                        }
                    }
                }
            }
        }
        item { Text("Tes événements sont enregistrés uniquement sur cet appareil.",color=PlannerMuted,fontSize=10.sp) }
    }
    if(showAdd) PlannerEntryDialog(selectedDate,{showAdd=false}) { title,date,time,notes,category,description,location,duration,priority ->
        entries.add(PlannerEntry(repo.nextId(),title,date,time,notes,category,description,location,duration,priority))
        repo.savePlannerEntries(entries.toList())
        selectedDate=LocalDate.parse(date)
        showAdd=false
    }
}

@Composable
private fun PlannerEntryDialog(date:LocalDate,onDismiss:()->Unit,onSave:(String,String,String,String,String,String,String,Int,String)->Unit) {
    var title by remember { mutableStateOf("") };var dateText by remember(date) { mutableStateOf(date.toString()) };var timeText by remember { mutableStateOf("09:00") };var notes by remember { mutableStateOf("") };var category by remember { mutableStateOf("Personnel") };var description by remember { mutableStateOf("") };var location by remember { mutableStateOf("") };var duration by remember { mutableStateOf("30") };var priority by remember { mutableStateOf("Normale") }
    val valid=title.isNotBlank() && runCatching { LocalDate.parse(dateText);LocalTime.parse(timeText) }.isSuccess && (duration.toIntOrNull()?:0)>0
    AlertDialog(onDismissRequest=onDismiss,containerColor=PlannerPanel,title={Text("Nouvel événement détaillé",color=PlannerWhite,fontWeight=FontWeight.Bold)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(title,{title=it.take(60)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Titre *")},colors=plannerFieldColors())
            OutlinedTextField(description,{description=it.take(250)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description et objectif")},colors=plannerFieldColors())
            OutlinedTextField(dateText,{dateText=it.take(10)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Date (AAAA-MM-JJ)")},colors=plannerFieldColors())
            OutlinedTextField(timeText,{timeText=it.take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Heure (HH:MM)")},colors=plannerFieldColors())
            OutlinedTextField(location,{location=it.take(100)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Lieu ou adresse")},colors=plannerFieldColors())
            OutlinedTextField(duration,{duration=it.filter(Char::isDigit).take(4)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Durée (minutes)")},colors=plannerFieldColors())
            Text("Catégorie",color=PlannerMuted,fontSize=11.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) { listOf("Personnel","Sport","Travail","Santé","Rendez-vous","Famille").forEach { v -> FilterChip(selected=category==v,onClick={category=v},label={Text(v,fontSize=9.sp)}) } }
            Text("Priorité",color=PlannerMuted,fontSize=11.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) { listOf("Basse","Normale","Haute").forEach { v -> FilterChip(selected=priority==v,onClick={priority=v},label={Text(v,fontSize=10.sp)}) } }
            OutlinedTextField(notes,{notes=it.take(400)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Notes et préparation")},colors=plannerFieldColors())
        }},
        confirmButton={TextButton(enabled=valid,onClick={onSave(title.trim(),dateText,timeText,notes.trim(),category,description.trim(),location.trim(),(duration.toIntOrNull()?:30).coerceIn(1,9999),priority)}){Text("Enregistrer",color=PlannerBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=PlannerMuted)}}
    )
}

@Composable
private fun plannerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor=PlannerWhite,unfocusedTextColor=PlannerWhite,focusedBorderColor=PlannerBlue,
    unfocusedBorderColor=PlannerLine,focusedLabelColor=PlannerBlue,unfocusedLabelColor=PlannerMuted,cursorColor=PlannerBlue
)
