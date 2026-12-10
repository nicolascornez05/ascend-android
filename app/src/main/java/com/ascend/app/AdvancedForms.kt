package com.ascend.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FormPanel=Color(0xFF111722)
private val FormText=Color(0xFFF4F7FC)
private val FormMuted=Color(0xFF929EAF)
private val FormBlue=Color(0xFF3987FF)
private val FormLine=Color(0xFF263244)

@Composable
private fun formFieldColors()=OutlinedTextFieldDefaults.colors(
    focusedTextColor=FormText,unfocusedTextColor=FormText,focusedBorderColor=FormBlue,
    unfocusedBorderColor=FormLine,focusedLabelColor=FormBlue,unfocusedLabelColor=FormMuted,cursorColor=FormBlue
)

@Composable
private fun FormSelect(label:String, options:List<String>, selected:String, onSelected:(String)->Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Text(label,color=FormMuted,style=MaterialTheme.typography.labelSmall)
        Box {
            OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()) {
                Text(selected,color=FormText,modifier=Modifier.weight(1f))
                Text("⌄",color=FormBlue)
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                options.forEach { option -> DropdownMenuItem(text={Text(option)},onClick={onSelected(option);expanded=false}) }
            }
        }
    }
}

@Composable
fun HabitDetailsDialog(onDismiss:()->Unit,onSave:(String,String,String,String,Int,String,String,String,String)->Unit) {
    var title by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Santé") }; var frequency by remember { mutableStateOf("Quotidienne") }
    var target by remember { mutableStateOf("1") }; var unit by remember { mutableStateOf("fois") }
    var reminder by remember { mutableStateOf("") }; var difficulty by remember { mutableStateOf("Normale") }
    var notes by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,containerColor=FormPanel,title={Text("Créer une habitude détaillée",color=FormText)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(title,{title=it.take(60)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Nom de l'habitude *")},colors=formFieldColors())
            OutlinedTextField(description,{description=it.take(250)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description et résultat attendu")},colors=formFieldColors())
            FormSelect("Catégorie",listOf("Santé","Sport","Bien-être","Apprentissage","Organisation","Sommeil","Hydratation","Personnel"),category,{category=it})
            FormSelect("Fréquence",listOf("Quotidienne","Jours ouvrables","Hebdomadaire","Personnalisée"),frequency,{frequency=it})
            OutlinedTextField(target,{target=it.filter(Char::isDigit).take(3)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Objectif chiffré")},colors=formFieldColors())
            FormSelect("Unité",listOf("fois","minutes","heures","verres","pages","km","séances"),unit,{unit=it})
            OutlinedTextField(reminder,{reminder=it.take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Heure de rappel (HH:MM, facultatif)")},colors=formFieldColors())
            FormSelect("Difficulté",listOf("Facile","Normale","Exigeante"),difficulty,{difficulty=it})
            OutlinedTextField(notes,{notes=it.take(400)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Notes, déclencheur ou conseils")},colors=formFieldColors())
        }},
        confirmButton={TextButton(enabled=title.isNotBlank()&&(target.toIntOrNull()?:0)>0,onClick={onSave(title.trim(),description.trim(),category,frequency,(target.toIntOrNull()?:1).coerceIn(1,999),unit,reminder.trim(),difficulty,notes.trim())}){Text("Enregistrer",color=FormBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=FormMuted)}})
}

@Composable
fun TaskDetailsDialog(onDismiss:()->Unit,onSave:(String,String,String,String,String,String,Int,String)->Unit) {
    var title by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personnel") }; var priority by remember { mutableStateOf("Normale") }
    var date by remember { mutableStateOf("") }; var time by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("30") }; var notes by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,containerColor=FormPanel,title={Text("Créer une tâche détaillée",color=FormText)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(title,{title=it.take(70)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Titre de la tâche *")},colors=formFieldColors())
            OutlinedTextField(description,{description=it.take(300)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description et étapes à réaliser")},colors=formFieldColors())
            FormSelect("Catégorie",listOf("Personnel","Sport","Travail","Maison","Administratif","Santé","Projet","Autre"),category,{category=it})
            FormSelect("Priorité",listOf("Basse","Normale","Haute","Urgente"),priority,{priority=it})
            OutlinedTextField(date,{date=it.take(10)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Échéance (AAAA-MM-JJ, facultatif)")},colors=formFieldColors())
            OutlinedTextField(time,{time=it.take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Heure limite (HH:MM, facultatif)")},colors=formFieldColors())
            OutlinedTextField(minutes,{minutes=it.filter(Char::isDigit).take(4)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Durée estimée en minutes")},colors=formFieldColors())
            OutlinedTextField(notes,{notes=it.take(400)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Notes, matériel ou personne concernée")},colors=formFieldColors())
        }},
        confirmButton={TextButton(enabled=title.isNotBlank(),onClick={onSave(title.trim(),description.trim(),category,priority,date.trim(),time.trim(),(minutes.toIntOrNull()?:0).coerceIn(0,9999),notes.trim())}){Text("Enregistrer",color=FormBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=FormMuted)}})
}

@Composable
fun GoalDetailsDialog(onDismiss:()->Unit,onSave:(String,String,String,Int,String,String,String,String)->Unit) {
    var title by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personnel") }; var target by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf("étapes") }; var start by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var due by remember { mutableStateOf("") }; var motivation by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onDismiss,containerColor=FormPanel,title={Text("Définir un objectif complet",color=FormText)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(title,{title=it.take(70)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Objectif *")},colors=formFieldColors())
            OutlinedTextField(description,{description=it.take(300)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description et résultat concret")},colors=formFieldColors())
            FormSelect("Domaine",listOf("Santé","Sport","Forme","Organisation","Finances personnelles","Projet","Bien-être","Autre"),category,{category=it})
            OutlinedTextField(target,{target=it.filter(Char::isDigit).take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Valeur cible")},colors=formFieldColors())
            FormSelect("Unité de mesure",listOf("étapes","jours","séances","km","minutes","heures","€","kg","pages"),unit,{unit=it})
            OutlinedTextField(start,{start=it.take(10)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Date de début (AAAA-MM-JJ)")},colors=formFieldColors())
            OutlinedTextField(due,{due=it.take(10)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Date cible (AAAA-MM-JJ)")},colors=formFieldColors())
            OutlinedTextField(motivation,{motivation=it.take(250)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Pourquoi cet objectif est important ?")},colors=formFieldColors())
        }},
        confirmButton={TextButton(enabled=title.isNotBlank()&&(target.toIntOrNull()?:0)>0,onClick={onSave(title.trim(),description.trim(),category,(target.toIntOrNull()?:1).coerceIn(1,99999),unit,start.trim(),due.trim(),motivation.trim())}){Text("Créer",color=FormBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=FormMuted)}})
}

@Composable
fun RoutineDetailsDialog(onDismiss:()->Unit,onSave:(String,Int,String,String,String,Int)->Unit) {
    var title by remember { mutableStateOf("") }; var mask by remember { mutableIntStateOf(127) }
    var description by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Matin") }
    var time by remember { mutableStateOf("08:00") }; var duration by remember { mutableStateOf("15") }
    val days=listOf("Lun","Mar","Mer","Jeu","Ven","Sam","Dim")
    AlertDialog(onDismissRequest=onDismiss,containerColor=FormPanel,title={Text("Créer une routine détaillée",color=FormText)},
        text={Column(Modifier.heightIn(max=500.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it.take(60)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Nom de la routine *")},colors=formFieldColors())
            OutlinedTextField(description,{description=it.take(250)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description et étapes")},colors=formFieldColors())
            FormSelect("Moment / catégorie",listOf("Matin","Midi","Soir","Sport","Récupération","Travail","Personnel"),category,{category=it})
            OutlinedTextField(time,{time=it.take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Heure prévue (HH:MM)")},colors=formFieldColors())
            OutlinedTextField(duration,{duration=it.filter(Char::isDigit).take(3)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Durée prévue (minutes)")},colors=formFieldColors())
            Text("Jours de répétition",color=FormMuted)
            days.forEachIndexed { i,d -> Row { Checkbox(checked=(mask and (1 shl i))!=0,onCheckedChange={v->mask=if(v)mask or (1 shl i) else mask and (1 shl i).inv()});Text(d,color=FormText) } }
        }},
        confirmButton={TextButton(enabled=title.isNotBlank()&&mask!=0,onClick={onSave(title.trim(),mask,description.trim(),category,time.trim(),(duration.toIntOrNull()?:15).coerceIn(1,999))}){Text("Créer",color=FormBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=FormMuted)}})
}

@Composable
fun TaskEditorDialog(initial:TaskItem?=null,onDismiss:()->Unit,categories:List<String>,onSave:(String,String,String,String,String,String,Int,String,String,List<String>)->Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }; var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: categories.firstOrNull() ?: "Personnel") }; var priority by remember { mutableStateOf(initial?.priority ?: "Normale") }
    var date by remember { mutableStateOf(initial?.dueDate.orEmpty()) }; var time by remember { mutableStateOf(initial?.dueTime.orEmpty()) }
    var minutes by remember { mutableStateOf((initial?.estimatedMinutes ?: 30).toString()) }; var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var repeat by remember { mutableStateOf(initial?.repeatRule ?: "Aucune") }; var subtasks by remember { mutableStateOf(initial?.subtasks?.joinToString("\n").orEmpty()) }
    AlertDialog(onDismissRequest=onDismiss,containerColor=FormPanel,title={Text(if(initial==null)"Nouvelle tâche" else "Modifier la tâche",color=FormText)},
        text={Column(Modifier.heightIn(max=520.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it.take(70)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Titre *")},colors=formFieldColors())
            OutlinedTextField(description,{description=it.take(400)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Description")},colors=formFieldColors())
            FormSelect("Catégorie",categories.ifEmpty{listOf("Personnel")},category,{category=it})
            FormSelect("Priorité",listOf("Basse","Normale","Haute","Urgente"),priority,{priority=it})
            OutlinedTextField(date,{date=it.take(10)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Échéance AAAA-MM-JJ")},colors=formFieldColors())
            OutlinedTextField(time,{time=it.take(5)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Heure HH:MM")},colors=formFieldColors())
            OutlinedTextField(minutes,{minutes=it.filter(Char::isDigit).take(4)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Durée estimée en minutes")},colors=formFieldColors())
            FormSelect("Répétition",listOf("Aucune","Quotidienne","Chaque semaine","Chaque mois"),repeat,{repeat=it})
            OutlinedTextField(subtasks,{subtasks=it.take(1000)},modifier=Modifier.fillMaxWidth(),minLines=3,label={Text("Sous-tâches (une par ligne)")},colors=formFieldColors())
            OutlinedTextField(notes,{notes=it.take(500)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Notes")},colors=formFieldColors())
        }},
        confirmButton={TextButton(enabled=title.isNotBlank(),onClick={onSave(title.trim(),description.trim(),category,priority,date.trim(),time.trim(),(minutes.toIntOrNull()?:0).coerceIn(0,9999),notes.trim(),repeat,subtasks.lines().map{it.trim()}.filter{it.isNotBlank()}.take(20))}){Text("Enregistrer",color=FormBlue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=FormMuted)}})
}
