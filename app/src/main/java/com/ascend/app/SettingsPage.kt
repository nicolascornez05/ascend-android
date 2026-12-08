package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsPage(modifier: Modifier, repo: LocalRepository, onAccentChanged:(Color)->Unit, onWidgetsChanged:(Set<String>)->Unit) {
    var theme by remember { mutableStateOf(repo.themeName()) }
    var widgets by remember { mutableStateOf(repo.homeWidgets()) }
    var backup by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val themes=listOf("AMOLED bleu" to Color(0xFF3987FF),"Océan" to Color(0xFF20B8C5),"Violet" to Color(0xFF9A75FF),"Ambre" to Color(0xFFFFB547))
    Column(modifier.fillMaxSize().background(Color(0xFF05070C)).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("PERSONNALISATION",color=Color(0xFF3987FF),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
        Text("Paramètres",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
        Text("Apparence, tableau de bord et sauvegarde locale.",color=Color(0xFF929EAF),fontSize=12.sp)
        Spacer(Modifier.height(14.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111722)),shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row { Icon(Icons.Filled.Palette,null,tint=Color(0xFF3987FF)); Spacer(Modifier.width(8.dp)); Text("Thème et couleur",color=Color.White,fontWeight=FontWeight.Bold) }
                themes.forEach { (name,color) ->
                    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected=theme==name,onClick={theme=name;repo.saveThemeName(name);onAccentChanged(color)})
                        Text(name,color=Color.White,modifier=Modifier.weight(1f))
                        Box(Modifier.size(18.dp).background(color,RoundedCornerShape(50)))
                    }
                }
            }
        }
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
    }
}
