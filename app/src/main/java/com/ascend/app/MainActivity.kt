package com.ascend.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private val Night = Color(0xFF05070C)
private val Panel = Color(0xFF111722)
private val Blue = Color(0xFF3987FF)
private val Muted = Color(0xFF929EAF)
private val White = Color(0xFFF4F7FC)
private val Line = Color(0xFF263244)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AscendApp(LocalRepository(applicationContext)) }
    }
}

@Composable
private fun AscendApp(repo: LocalRepository) {
    var tab by remember { mutableIntStateOf(0) }
    val habits = remember { mutableStateListOf<Habit>().apply { addAll(repo.habits()) } }
    val tasks = remember { mutableStateListOf<TaskItem>().apply { addAll(repo.tasks()) } }
    val goals = remember { mutableStateListOf<Goal>().apply { addAll(repo.goals()) } }
    val sessions = remember { mutableStateListOf<SportSession>().apply { addAll(repo.sportSessions()) } }
    MaterialTheme(colorScheme = darkColorScheme(primary=Blue, background=Night, surface=Panel, onSurface=White)) {
        Scaffold(containerColor=Night, bottomBar={
            NavigationBar(containerColor=Color(0xFF0B1018)) {
                val tabs = listOf("Accueil" to Icons.Filled.Home, "Sport" to Icons.Filled.FitnessCenter, "Habitudes" to Icons.Filled.Repeat, "Tâches" to Icons.Filled.CheckCircle, "Objectifs" to Icons.Filled.Flag)
                tabs.forEachIndexed { i, item ->
                    NavigationBarItem(selected=tab==i, onClick={tab=i}, icon={Icon(item.second, item.first)}, label={Text(item.first,fontSize=10.sp)})
                }
            }
        }) { pad ->
            when(tab) {
                0 -> Home(Modifier.padding(pad), habits, tasks, goals, repo)
                1 -> SportPage(Modifier.padding(pad), sessions, repo)
                2 -> HabitsPage(Modifier.padding(pad), habits, repo)
                3 -> TasksPage(Modifier.padding(pad), tasks, repo)
                else -> GoalsPage(Modifier.padding(pad), goals, repo)
            }
        }
    }
}

@Composable
private fun Home(modifier: Modifier, habits: List<Habit>, tasks: List<TaskItem>, goals: List<Goal>, repo: LocalRepository) {
    val done = habits.count { it.completedOn == repo.today() }
    val pending = tasks.count { !it.done }
    LazyColumn(modifier.fillMaxSize().background(Night), contentPadding=PaddingValues(20.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item {
            Text("ASCEND",color=Blue,fontSize=13.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
            Text("Construis ta constance.",color=White,fontSize=25.sp,fontWeight=FontWeight.Bold)
            Text("Chaque effort compte.",color=Muted)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("TON JOUR",color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text("Avance à ton rythme.",color=White,fontSize=22.sp,fontWeight=FontWeight.Bold)
                    Text("Les petites actions répétées créent de grands changements.",color=Muted)
                    LinearProgressIndicator(progress={if(habits.isEmpty()) 0f else done.toFloat()/habits.size},modifier=Modifier.fillMaxWidth(),color=Blue,trackColor=Line)
                    Text("$done / " + habits.size + " habitudes validées aujourd'hui",color=Muted,fontSize=11.sp)
                }
            }
        }
        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Stat("$done/"+habits.size,"Habitudes",Modifier.weight(1f))
            Stat("$pending","Tâches restantes",Modifier.weight(1f))
        } }
        item { Text("Objectifs en cours",color=White,fontSize=18.sp,fontWeight=FontWeight.Bold) }
        if(goals.isEmpty()) item { Empty("Aucun objectif","Ajoute ton premier objectif dans l'onglet Objectifs.") }
        items(goals.take(3),key={it.id}) { g ->
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text(g.title,color=White,fontWeight=FontWeight.SemiBold)
                    LinearProgressIndicator(progress={(g.progress.toFloat()/g.target.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=Blue,trackColor=Line)
                    Text(g.progress.toString()+" / "+g.target,color=Muted,fontSize=11.sp)
                }
            }
        }
        item { Text("Tes données restent sur cet appareil.",color=Muted,fontSize=11.sp) }
    }
}

@Composable
private fun HabitsPage(modifier: Modifier, list: MutableList<Habit>, repo: LocalRepository) {
    var add by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes habitudes","Répète les actions qui comptent.") { add=true }
        if(list.isEmpty()) Empty("Aucune habitude","Ajoute une habitude simple à répéter chaque jour.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(list.toList(),key={it.id}) { h ->
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(h.completedOn==repo.today(),{ checked ->
                            val i=list.indexOfFirst{it.id==h.id}; if(i>=0) list[i]=h.copy(completedOn=if(checked) repo.today() else "")
                            repo.saveHabits(list.toList())
                        })
                        Text(h.title,color=White,modifier=Modifier.weight(1f))
                        IconButton(onClick={list.removeAll{it.id==h.id};repo.saveHabits(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted) }
                    }
                }
            }
        }
    }
    if(add) AddDialog("Nouvelle habitude","Ex. Marcher 20 minutes",{add=false}) { list.add(Habit(repo.nextId(),it));repo.saveHabits(list.toList());add=false }
}

@Composable
private fun TasksPage(modifier: Modifier, list: MutableList<TaskItem>, repo: LocalRepository) {
    var add by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes tâches","Organise ce que tu dois accomplir.") { add=true }
        if(list.isEmpty()) Empty("Aucune tâche","Ajoute une tâche pour organiser ta journée.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(list.toList(),key={it.id}) { t ->
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(t.done,{ checked ->
                            val i=list.indexOfFirst{it.id==t.id}; if(i>=0) list[i]=t.copy(done=checked)
                            repo.saveTasks(list.toList())
                        })
                        Text(t.title,color=if(t.done) Muted else White,modifier=Modifier.weight(1f))
                        IconButton(onClick={list.removeAll{it.id==t.id};repo.saveTasks(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted) }
                    }
                }
            }
        }
    }
    if(add) AddDialog("Nouvelle tâche","Ex. Préparer mes affaires de sport",{add=false}) { list.add(TaskItem(repo.nextId(),it));repo.saveTasks(list.toList());add=false }
}

@Composable
private fun GoalsPage(modifier: Modifier, list: MutableList<Goal>, repo: LocalRepository) {
    var add by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes objectifs","Découpe tes ambitions en étapes.") { add=true }
        if(list.isEmpty()) Empty("Aucun objectif défini","Choisis un objectif concret et mesure tes progrès.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
            items(list.toList(),key={it.id}) { g ->
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text(g.title,color=White,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
                            IconButton(onClick={list.removeAll{it.id==g.id};repo.saveGoals(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted) }
                        }
                        LinearProgressIndicator(progress={(g.progress.toFloat()/g.target.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=Blue,trackColor=Line)
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text(g.progress.toString()+" / "+g.target+" étapes",color=Muted,fontSize=12.sp,modifier=Modifier.weight(1f))
                            TextButton(enabled=g.progress<g.target,onClick={
                                val i=list.indexOfFirst{it.id==g.id};if(i>=0)list[i]=g.copy(progress=g.progress+1)
                                repo.saveGoals(list.toList())
                            }) { Text("+1 étape",color=Blue) }
                        }
                        if(g.dueDate.isNotBlank()) Text("Échéance : "+g.dueDate,color=Muted,fontSize=11.sp)
                    }
                }
            }
        }
    }
    if(add) GoalDialog({add=false}) { title,target,due -> list.add(Goal(repo.nextId(),title,target,0,due));repo.saveGoals(list.toList());add=false }
}

@Composable
private fun Header(title:String,subtitle:String,onAdd:()->Unit) {
    Row(Modifier.fillMaxWidth().padding(top=28.dp,bottom=20.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title,color=White,fontSize=25.sp,fontWeight=FontWeight.Bold);Text(subtitle,color=Muted,fontSize=12.sp) }
        FilledTonalIconButton(onClick=onAdd) { Icon(Icons.Filled.Add,"Ajouter",tint=Blue) }
    }
}
@Composable
private fun Empty(title:String,message:String) {
    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.AutoAwesome,null,tint=Blue);Text(title,color=White,fontWeight=FontWeight.SemiBold);Text(message,color=Muted,fontSize=13.sp)
        }
    }
}
@Composable
private fun Stat(value:String,label:String,modifier:Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(value,color=White,fontSize=22.sp,fontWeight=FontWeight.Bold);Text(label,color=Muted,fontSize=11.sp) }
    }
}
@Composable
private fun AddDialog(title:String,hint:String,onDismiss:()->Unit,onSave:(String)->Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,containerColor=Panel,title={Text(title,color=White)},
        text={OutlinedTextField(value,{value=it},singleLine=true,placeholder={Text(hint,color=Muted)},colors=fieldColors())},
        confirmButton={TextButton(enabled=value.isNotBlank(),onClick={onSave(value.trim())}){Text("Ajouter",color=Blue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=Muted)}})
}
@Composable
private fun GoalDialog(onDismiss:()->Unit,onSave:(String,Int,String)->Unit) {
    var title by remember { mutableStateOf("") }; var target by remember { mutableStateOf("10") }; var due by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,containerColor=Panel,title={Text("Nouvel objectif",color=White)},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it},singleLine=true,label={Text("Objectif")},colors=fieldColors())
            OutlinedTextField(target,{target=it.filter(Char::isDigit).take(4)},singleLine=true,label={Text("Nombre d'étapes")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),colors=fieldColors())
            OutlinedTextField(due,{due=it},singleLine=true,label={Text("Échéance (facultatif)")},colors=fieldColors())
        }},
        confirmButton={TextButton(enabled=title.isNotBlank(),onClick={onSave(title.trim(),(target.toIntOrNull()?:1).coerceAtLeast(1),due.trim())}){Text("Créer",color=Blue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=Muted)}})
}
@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(focusedTextColor=White,unfocusedTextColor=White,focusedBorderColor=Blue,unfocusedBorderColor=Line,focusedLabelColor=Blue,unfocusedLabelColor=Muted,cursorColor=Blue)


private data class ActivityPreset(val name: String, val met: Double)

@Composable
private fun SportPage(modifier: Modifier, sessions: MutableList<SportSession>, repo: LocalRepository) {
    val presets = listOf(
        ActivityPreset("Marche", 3.5), ActivityPreset("Course à pied", 8.0),
        ActivityPreset("Vélo", 6.8), ActivityPreset("Musculation", 5.0),
        ActivityPreset("Cardio / fitness", 6.0), ActivityPreset("Natation", 6.0),
        ActivityPreset("Randonnée", 6.0), ActivityPreset("Étirements", 2.5),
        ActivityPreset("Sport à la maison", 4.5)
    )
    var selected by remember { mutableStateOf(presets.first()) }
    var menu by remember { mutableStateOf(false) }
    var weightText by remember { mutableStateOf("70") }
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running) { delay(1000); elapsed += 1 }
    }
    val weight = weightText.toDoubleOrNull()?.coerceIn(25.0, 250.0) ?: 70.0
    val estimatedCalories = (selected.met * 3.5 * weight / 200.0 * (elapsed / 60.0)).toInt()
    val totalMinutes = sessions.sumOf { it.durationSeconds } / 60
    val totalCalories = sessions.sumOf { it.calories }

    LazyColumn(modifier.fillMaxSize().background(Night), contentPadding=PaddingValues(20.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item {
            Text("ESPACE SPORT", color=Blue, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
            Text("Bouge à ton rythme.", color=White, fontSize=25.sp, fontWeight=FontWeight.Bold)
            Text("Enregistre tes séances et observe ta progression.", color=Muted, fontSize=13.sp)
        }
        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Stat(totalMinutes.toString()+" min","Temps total",Modifier.weight(1f))
            Stat(totalCalories.toString(),"kcal estimées",Modifier.weight(1f))
        } }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("SÉANCE EN COURS", color=Blue, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
                    Box {
                        OutlinedButton(onClick={menu=true}, modifier=Modifier.fillMaxWidth()) {
                            Text(selected.name,color=White); Spacer(Modifier.weight(1f)); Icon(Icons.Filled.ArrowDropDown,null,tint=Blue)
                        }
                        DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
                            presets.forEach { p -> DropdownMenuItem(text={Text(p.name)},onClick={selected=p;menu=false}) }
                        }
                    }
                    OutlinedTextField(
                        value=weightText,onValueChange={weightText=it.filter{ch->ch.isDigit()||ch=='.'}.take(5)},
                        modifier=Modifier.fillMaxWidth(),singleLine=true,
                        label={Text("Poids utilisé pour l'estimation (kg)")},
                        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),colors=fieldColors()
                    )
                    Text(formatDuration(elapsed),color=White,fontSize=42.sp,fontWeight=FontWeight.Bold)
                    Text("Environ $estimatedCalories kcal",color=Muted,fontSize=13.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        Button(onClick={running=!running},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=Blue)) {
                            Icon(if(running) Icons.Filled.Pause else Icons.Filled.PlayArrow,null); Spacer(Modifier.width(6.dp))
                            Text(if(running) "Pause" else if(elapsed>0) "Reprendre" else "Démarrer")
                        }
                        OutlinedButton(onClick={running=false;elapsed=0},enabled=elapsed>0||running) { Icon(Icons.Filled.Refresh,"Réinitialiser") }
                    }
                    Button(onClick={
                        running=false
                        if(elapsed>0) {
                            sessions.add(0,SportSession(repo.nextId(),selected.name,elapsed,estimatedCalories,repo.today()))
                            repo.saveSportSessions(sessions.toList())
                        }
                        elapsed=0
                    },modifier=Modifier.fillMaxWidth(),enabled=elapsed>0,colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1D314E),contentColor=White)) {
                        Icon(Icons.Filled.Check,null); Spacer(Modifier.width(6.dp)); Text("Terminer et enregistrer")
                    }
                    Text("Calories indicatives calculées selon l'activité, la durée et le poids saisi.",color=Muted,fontSize=10.sp)
                }
            }
        }
        item { Text("Historique des séances",color=White,fontSize=18.sp,fontWeight=FontWeight.Bold) }
        if(sessions.isEmpty()) item { Empty("Aucune séance enregistrée","Démarre le chronomètre puis termine ta première séance.") }
        items(sessions.toList(),key={it.id}) { s ->
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Filled.FitnessCenter,null,tint=Blue,modifier=Modifier.size(24.dp)); Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text(s.activity,color=White,fontWeight=FontWeight.SemiBold)
                        Text(s.date+" · "+formatDuration(s.durationSeconds),color=Muted,fontSize=11.sp)
                        Text("~"+s.calories+" kcal",color=Blue,fontSize=11.sp)
                    }
                    IconButton(onClick={sessions.removeAll{it.id==s.id};repo.saveSportSessions(sessions.toList())}) {
                        Icon(Icons.Filled.DeleteOutline,"Supprimer la séance",tint=Muted)
                    }
                }
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val hours=seconds/3600
    val minutes=(seconds%3600)/60
    val secs=seconds%60
    return if(hours>0) String.format(Locale.getDefault(),"%02d:%02d:%02d",hours,minutes,secs)
    else String.format(Locale.getDefault(),"%02d:%02d",minutes,secs)
}
