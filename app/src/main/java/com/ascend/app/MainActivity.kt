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
    MaterialTheme(colorScheme = darkColorScheme(primary=Blue, background=Night, surface=Panel, onSurface=White)) {
        Scaffold(containerColor=Night, bottomBar={
            NavigationBar(containerColor=Color(0xFF0B1018)) {
                val tabs = listOf("Accueil" to Icons.Filled.Home, "Habitudes" to Icons.Filled.Repeat, "Tâches" to Icons.Filled.CheckCircle, "Objectifs" to Icons.Filled.Flag)
                tabs.forEachIndexed { i, item ->
                    NavigationBarItem(selected=tab==i, onClick={tab=i}, icon={Icon(item.second, item.first)}, label={Text(item.first,fontSize=10.sp)})
                }
            }
        }) { pad ->
            when(tab) {
                0 -> Home(Modifier.padding(pad), habits, tasks, goals, repo)
                1 -> HabitsPage(Modifier.padding(pad), habits, repo)
                2 -> TasksPage(Modifier.padding(pad), tasks, repo)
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
