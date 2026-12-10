package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun themeSwatch(name:String)=when(name){"Minuit"->Color(0xFF8B9CFF);"Clair"->Color(0xFF315FCB);"Océan"->Color(0xFF35C4D5);"Forêt"->Color(0xFF55C995);"Violet"->Color(0xFFB18AFF);else->Color(0xFF3987FF)}
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPage(modifier: Modifier, repo: LocalRepository, onAccentChanged:(Color)->Unit, onWidgetsChanged:(Set<String>)->Unit) {
    var theme by remember { mutableStateOf(repo.themeName()) }
    var widgets by remember { mutableStateOf(repo.homeWidgets()) }
    var nala by remember { mutableStateOf(repo.nalaPreferences()) }
    var appPrefs by remember { mutableStateOf(repo.appPreferences()) }
    var backup by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var themeMenu by remember { mutableStateOf(false) }
    var confirmFactoryReset by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val themes=listOf("AMOLED bleu","Minuit","Clair","Océan","Forêt","Violet")
    Column(modifier.fillMaxSize().background(AscendTheme.background).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("PERSONNALISATION",color=AscendTheme.accent,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
        Text("Paramètres",color=AscendTheme.text,fontSize=27.sp,fontWeight=FontWeight.Bold)
        Text("Apparence, tableau de bord et sauvegarde locale.",color=AscendTheme.muted,fontSize=12.sp)
        Spacer(Modifier.height(14.dp))
        Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row { Icon(Icons.Filled.Palette,null,tint=AscendTheme.accent); Spacer(Modifier.width(8.dp)); Text("Thème et couleur",color=Color.White,fontWeight=FontWeight.Bold) }
                Box {
                    OutlinedButton(onClick={themeMenu=true},modifier=Modifier.fillMaxWidth()) {
                        Box(Modifier.size(18.dp).background(themeSwatch(theme),RoundedCornerShape(50)))
                        Spacer(Modifier.width(10.dp))
                        Text("Thème : $theme",modifier=Modifier.weight(1f))
                        Icon(Icons.Filled.ExpandMore,null)
                    }
                    DropdownMenu(expanded=themeMenu,onDismissRequest={themeMenu=false}) {
                        themes.forEach { name ->
                            DropdownMenuItem(
                                text={Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                    Box(Modifier.size(18.dp).background(themeSwatch(name),RoundedCornerShape(50)))
                                    Text(name)
                                }},
                                trailingIcon={if(theme==name) Icon(Icons.Filled.Check,null,tint=AscendTheme.accent)},
                                onClick={theme=name;repo.saveThemeName(name);AscendTheme.apply(name);onAccentChanged(AscendTheme.accent);themeMenu=false}
                            )
                        }
                    }
                }
                Text("Chaque thème transforme le fond, les cartes, les surfaces, les textes et les bordures de toute l'application.",color=Color(0xFF929EAF),fontSize=10.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("NALA  /  PERSONNALITÉ",color=AscendTheme.accent,fontWeight=FontWeight.Bold,fontSize=12.sp,letterSpacing=1.sp)
                Text("Configure son comportement, son apparence et sa mémoire. Tous les réglages restent sur cet appareil.",color=AscendTheme.muted,fontSize=11.sp)
                Text("Style du personnage : 3D stylisé · Animal anthropomorphe",color=AscendTheme.accent,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                Text("La tenue et les accessoires se personnalisent dans la Boutique.",color=AscendTheme.muted,fontSize=10.sp)
                Text("Mode de Nala",color=AscendTheme.text,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
                Text("Choisis comment Nala t'accompagne dans la discussion.",color=AscendTheme.muted,fontSize=10.sp)
                FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp),verticalArrangement=Arrangement.spacedBy(7.dp),maxItemsInEachRow=2) {
                    listOf("Guidé","Libre").forEach { mode -> FilterChip(selected=nala.conversationMode==mode,onClick={nala=nala.copy(conversationMode=mode);repo.saveNalaPreferences(nala)},label={Text(if(mode=="Guidé")"Guidé · suggestions" else "Libre · discussion",fontSize=11.sp)}) }
                }
                Text(if(nala.conversationMode=="Guidé")"Nala propose des parcours, questions et actions structurées." else "Nala privilégie la conversation ouverte et les réponses adaptées au sujet.",color=AscendTheme.muted,fontSize=10.sp)
                Text("Personnalité",color=AscendTheme.text,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
                FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp),maxItemsInEachRow=2) { listOf("Compagne bienveillante","Dynamique","Sérieuse","Complice").forEach { v -> FilterChip(selected=nala.personality==v,onClick={nala=nala.copy(personality=v);repo.saveNalaPreferences(nala)},label={Text(v,fontSize=10.sp,maxLines=1)}) } }
                Text("Ton des réponses",color=AscendTheme.text,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
                FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp),maxItemsInEachRow=2) { listOf("Naturel et chaleureux","Motivant","Formel","Humour").forEach { v -> FilterChip(selected=nala.tone==v,onClick={nala=nala.copy(tone=v);repo.saveNalaPreferences(nala)},label={Text(v,fontSize=10.sp,maxLines=1)}) } }
                OutlinedTextField(nala.greeting,{nala=nala.copy(greeting=it.take(240));repo.saveNalaPreferences(nala)},modifier=Modifier.fillMaxWidth(),label={Text("Message d'accueil")},minLines=2,maxLines=3)
                Text("Vitesse d'écriture : ${nala.responseSpeed}",color=AscendTheme.text,fontSize=12.sp)
                Slider(value=nala.responseSpeed.toFloat(),onValueChange={nala=nala.copy(responseSpeed=it.toInt());repo.saveNalaPreferences(nala)},valueRange=1f..80f)
                OutlinedTextField(nala.customFallback,{nala=nala.copy(customFallback=it.take(300));repo.saveNalaPreferences(nala)},modifier=Modifier.fillMaxWidth(),label={Text("Réponse si elle ne comprend pas")},minLines=2,maxLines=3)
                @Composable fun NalaSwitch(label:String,value:Boolean,change:(Boolean)->Unit) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        Text(label,color=AscendTheme.text,fontSize=12.sp,modifier=Modifier.weight(1f)); Switch(checked=value,onCheckedChange=change)
                    }
                }
                NalaSwitch("Animation du personnage",nala.animateCharacter){nala=nala.copy(animateCharacter=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Indicateur d'écriture",nala.showTyping){nala=nala.copy(showTyping=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Petites discussions",nala.smallTalk){nala=nala.copy(smallTalk=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Actions dans ASCEND",nala.allowActions){nala=nala.copy(allowActions=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Contexte de progression",nala.useProgressContext){nala=nala.copy(useProgressContext=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Conseils quotidiens",nala.dailySuggestions){nala=nala.copy(dailySuggestions=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Réponses courtes",nala.compactReplies){nala=nala.copy(compactReplies=it);repo.saveNalaPreferences(nala)}
                NalaSwitch("Mémoire évolutive locale",nala.memoryEnabled){nala=nala.copy(memoryEnabled=it);repo.saveNalaPreferences(nala)}
                Text("Nala mémorise uniquement les informations que tu lui demandes explicitement de retenir. Tout reste sur cet appareil.",color=AscendTheme.muted,fontSize=10.sp)
                Text("Souvenirs enregistrés : ${repo.nalaMemories().size}/40",color=AscendTheme.accent,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                OutlinedButton(onClick={repo.clearNalaMemories()},modifier=Modifier.fillMaxWidth(),enabled=repo.nalaMemories().isNotEmpty()){Text("Effacer la mémoire de Nala")}
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("APPLICATION  /  CONFORT",color=AscendTheme.accent,fontWeight=FontWeight.Bold,fontSize=12.sp,letterSpacing=1.sp)
                @Composable fun AppSwitch(label:String,value:Boolean,change:(Boolean)->Unit) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        Text(label,color=AscendTheme.text,fontSize=12.sp,modifier=Modifier.weight(1f)); Switch(checked=value,onCheckedChange=change)
                    }
                }
                AppSwitch("Nala flottante sur les pages",appPrefs.floatingNalaEnabled){appPrefs=appPrefs.copy(floatingNalaEnabled=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Animations de l'application",appPrefs.animationsEnabled){appPrefs=appPrefs.copy(animationsEnabled=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Cartes compactes",appPrefs.compactCards){appPrefs=appPrefs.copy(compactCards=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Retour haptique",appPrefs.hapticFeedback){appPrefs=appPrefs.copy(hapticFeedback=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Conseils de progression",appPrefs.progressHints){appPrefs=appPrefs.copy(progressHints=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Effets sonores de navigation",appPrefs.soundEffects){appPrefs=appPrefs.copy(soundEffects=it);repo.saveAppPreferences(appPrefs)}
                AppSwitch("Son discret pendant l’écriture de Nala",appPrefs.typingSounds){appPrefs=appPrefs.copy(typingSounds=it);repo.saveAppPreferences(appPrefs)}
                Text("Signature sonore : hybride moderne · intensité équilibrée · sans musique",color=AscendTheme.muted,fontSize=10.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={AscendAudio.navigation(true)},modifier=Modifier.weight(1f)){Text("Tester navigation",fontSize=10.sp)}
                    OutlinedButton(onClick={AscendAudio.typing(true)},modifier=Modifier.weight(1f)){Text("Tester frappe",fontSize=10.sp)}
                }
            }
        }

        var categories by remember { mutableStateOf(repo.categories()) }
        var newCategory by remember { mutableStateOf(false) }
        var categoryName by remember { mutableStateOf("") }
        var categoryColor by remember { mutableStateOf("#3987FF") }
        Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) { Text("CATÉGORIES PERSONNALISÉES",color=AscendTheme.accent,fontWeight=FontWeight.Bold,fontSize=12.sp,modifier=Modifier.weight(1f));Text("${categories.size}/40",color=AscendTheme.muted,fontSize=10.sp) }
                Text("Gère les catégories utilisées pour classer tes tâches. Les catégories par défaut sont déjà disponibles.",color=AscendTheme.muted,fontSize=10.sp)
                categories.forEach { item -> Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).background(runCatching { Color(android.graphics.Color.parseColor(item.color)) }.getOrDefault(AscendTheme.accent),RoundedCornerShape(4.dp)))
                    Spacer(Modifier.width(9.dp));Text(item.name,color=AscendTheme.text,modifier=Modifier.weight(1f),fontSize=12.sp)
                    IconButton(onClick={categories=categories.filterNot{it.id==item.id};repo.saveCategories(categories)}) { Icon(Icons.Filled.DeleteOutline,"Supprimer la catégorie",tint=AscendTheme.muted) }
                } }
                OutlinedButton(onClick={newCategory=true},modifier=Modifier.fillMaxWidth(),enabled=categories.size<40){Text("Ajouter une catégorie")}
            }
        }
        if(newCategory) AlertDialog(onDismissRequest={newCategory=false},containerColor=AscendTheme.surface,title={Text("Nouvelle catégorie",color=AscendTheme.text)},
            text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(categoryName,{categoryName=it.take(32)},singleLine=true,label={Text("Nom de la catégorie")})
                Text("Couleur",color=AscendTheme.muted,fontSize=11.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("#3987FF","#35C995","#FF8295","#F4B860","#A78BFA","#42C8D8","#C18BFF").forEach{c->Surface(onClick={categoryColor=c},color=runCatching{Color(android.graphics.Color.parseColor(c))}.getOrDefault(AscendTheme.accent),shape=RoundedCornerShape(50),modifier=Modifier.size(27.dp),border=if(categoryColor==c) androidx.compose.foundation.BorderStroke(2.dp,Color.White) else null){}}}
            }},
            confirmButton={TextButton(enabled=categoryName.isNotBlank()&&categories.none{it.name.equals(categoryName.trim(),true)},onClick={categories=categories+UserCategory("custom_${System.currentTimeMillis()}",categoryName.trim(),categoryColor);repo.saveCategories(categories);categoryName="";newCategory=false}){Text("Créer",color=AscendTheme.accent)}},
            dismissButton={TextButton(onClick={newCategory=false}){Text("Annuler")}})
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111722)),shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("Widgets de l'accueil",color=Color.White,fontWeight=FontWeight.Bold)
                val options=listOf("summary" to "Progression et indice de discipline","habits" to "Résumé du jour","tasks" to "Compteurs d'habitudes et tâches","goals" to "Objectifs en cours","shortcuts" to "Raccourcis rapides")
                options.forEach { (key,label) ->
                    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked=key in widgets,onCheckedChange={checked ->
                            widgets=if(checked) widgets+key else widgets-key
                            repo.saveHomeWidgets(widgets)
                            onWidgetsChanged(widgets)
                        })
                        Text(label,color=Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111722)),shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row { Icon(Icons.Filled.Backup,null,tint=Color(0xFF3987FF)); Spacer(Modifier.width(8.dp)); Text("Sauvegarde et restauration",color=Color.White,fontWeight=FontWeight.Bold) }
                Text("La sauvegarde contient tes données ASCEND locales. Conserve le texte exporté dans un endroit sûr.",color=Color(0xFF929EAF),fontSize=11.sp)
                OutlinedButton(onClick={backup=repo.exportBackup();message="Sauvegarde générée. Copie le contenu ci-dessous."},modifier=Modifier.fillMaxWidth()) { Text("Générer une sauvegarde") }
                if(backup.isNotBlank()) OutlinedTextField(backup,{backup=it},modifier=Modifier.fillMaxWidth(),minLines=4,maxLines=8,label={Text("Sauvegarde JSON")})
                OutlinedTextField(importText,{importText=it},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=6,label={Text("Coller une sauvegarde JSON")})
                OutlinedButton(onClick={message=if(repo.importBackup(importText)) "Restauration réussie. Redémarre ASCEND pour recharger tous les écrans." else "Sauvegarde invalide ou incompatible."},enabled=importText.isNotBlank(),modifier=Modifier.fillMaxWidth()) { Text("Restaurer cette sauvegarde") }
                if(message.isNotBlank()) Text(message,color=Color(0xFF3987FF),fontSize=11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF211317)),shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF63303A))) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(Icons.Filled.RestartAlt,null,tint=Color(0xFFFF777F))
                    Spacer(Modifier.width(8.dp))
                    Text("Réinitialisation d'usine",color=Color.White,fontWeight=FontWeight.Bold)
                }
                Text("Efface toutes les données locales : profil, habitudes, tâches, objectifs, séances, progression, pièces, paramètres et configuration initiale. ASCEND redémarrera comme lors de la première installation.",color=Color(0xFFC6AEB2),fontSize=11.sp)
                OutlinedButton(onClick={confirmFactoryReset=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=Color(0xFFFF777F))) {
                    Text("Réinitialiser complètement ASCEND")
                }
            }
        }
        if(confirmFactoryReset) AlertDialog(
            onDismissRequest={confirmFactoryReset=false},
            containerColor=Color(0xFF151018),
            title={Text("Réinitialisation d'usine ?",color=Color.White,fontWeight=FontWeight.Bold)},
            text={Text("Cette action est irréversible. Toutes les données stockées sur cet appareil seront supprimées. Une sauvegarde préalable est recommandée.",color=Color(0xFFD0C5CC))},
            confirmButton={TextButton(onClick={repo.resetAll();confirmFactoryReset=false;(context as? Activity)?.recreate()}) { Text("Tout effacer",color=Color(0xFFFF777F)) }},
            dismissButton={TextButton(onClick={confirmFactoryReset=false}) { Text("Annuler",color=Color(0xFFB8C5D8)) }}
        )
    }
}
