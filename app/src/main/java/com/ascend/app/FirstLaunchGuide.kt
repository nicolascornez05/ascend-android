package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val IntroBg=AscendTheme.background
private val IntroCard=AscendTheme.surface
private val IntroBlue=AscendTheme.accent
private val IntroText=AscendTheme.text
private val IntroMuted=AscendTheme.muted
private val IntroLine=AscendTheme.outline

@Composable
fun FirstLaunchSetup(initialProfile:UserProfile,onComplete:(UserProfile,String)->Unit) {
    var step by remember { mutableIntStateOf(0) }
    var displayName by remember { mutableStateOf(initialProfile.displayName.takeIf { it!="Mon profil" } ?: "") }
    var username by remember { mutableStateOf(initialProfile.username.takeIf { it!="@ascender" } ?: "") }
    var bio by remember { mutableStateOf(initialProfile.bio) }
    var motto by remember { mutableStateOf(initialProfile.motto) }
    var focus by remember { mutableStateOf(initialProfile.focus.takeIf { it!="Équilibre personnel" } ?: "Bien-être général") }
    var activity by remember { mutableStateOf(initialProfile.preferredActivity) }
    var availability by remember { mutableStateOf(initialProfile.availability) }
    var dailyTarget by remember { mutableStateOf(initialProfile.dailyTarget.toString()) }
    var units by remember { mutableStateOf(initialProfile.preferredUnits) }
    var theme by remember { mutableStateOf("AMOLED bleu") }
    val titles=listOf("Bienvenue dans ASCEND","Ton espace personnel","Tes priorités","Ton rythme et ton apparence","Tout est prêt")
    val valid=step!=1 || displayName.isNotBlank()
    Column(Modifier.fillMaxSize().background(IntroBg).padding(horizontal=22.dp, vertical=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                AscendBrandMark(34.dp)
                Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    Text("ASCEND",color=IntroText,fontSize=16.sp,fontWeight=FontWeight.Black,letterSpacing=2.5.sp)
                    Text("CONFIGURATION INITIALE",color=IntroMuted,fontSize=9.sp,letterSpacing=1.5.sp)
                }
            }
            Text("${step+1} / 5",color=IntroMuted,fontSize=12.sp)
        }
        LinearProgressIndicator(progress={(step+1)/5f},modifier=Modifier.fillMaxWidth(),color=IntroBlue,trackColor=IntroLine)
        Text(titles[step],color=IntroText,fontSize=29.sp,fontWeight=FontWeight.Bold)
        Card(colors=CardDefaults.cardColors(containerColor=IntroCard),shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,IntroLine)) {
            Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                NalaMascot(Modifier.size(58.dp),mood=if(step>=3) 1 else 0)
                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("Nala · Ton guide",color=Color(0xFFFFA1C8),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text(listOf("Bienvenue ! Je vais t'accompagner pour découvrir ASCEND.","Présente-toi : ces informations servent à personnaliser ton espace.","Choisis tes priorités. On progresse à ton rythme.","Configure ton rythme et ton apparence, sans pression.","Tout est prêt ! Je serai disponible depuis les pages de l'application.")[step],color=IntroText,fontSize=11.sp,lineHeight=15.sp)
                }
            }
        }
        when(step) {
            0 -> Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Avant de commencer, configurons ASCEND selon tes habitudes et tes objectifs.",color=IntroMuted,fontSize=14.sp)
                IntroInfo("Un espace personnel","Tes habitudes, tâches, objectifs, séances et notes sont réunis au même endroit.")
                IntroInfo("À ton rythme","Tu choisis tes priorités et ton niveau d'engagement. Rien ne t'oblige à tout remplir.")
                IntroInfo("Tes données restent privées","ASCEND fonctionne localement sur cet appareil. Aucun compte n'est nécessaire.")
                IntroInfo("Un guide intégré","Après la configuration, le tutoriel te présentera chaque écran et chaque fonctionnalité.")
            }
            1 -> Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("Ces informations servent à personnaliser ton profil. Tu pourras les modifier plus tard.",color=IntroMuted,fontSize=12.sp)
                IntroField("Nom affiché *",displayName,{displayName=it},60)
                IntroField("Identifiant",username,{username=it},24)
                IntroField("Petite présentation",bio,{bio=it},160,2)
                IntroField("Ta devise personnelle",motto,{motto=it},100)
            }
            2 -> Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("Choisis ce que tu souhaites améliorer en priorité. Tu pourras gérer plusieurs domaines ensuite.",color=IntroMuted,fontSize=12.sp)
                Text("DOMAINE PRIORITAIRE",color=IntroMuted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Column(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    listOf("Bien-être général","Santé","Forme physique","Organisation","Développement personnel","Sommeil","Projets personnels").chunked(2).forEach { pair ->
                        Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) { pair.forEach { item -> FilterChip(selected=focus==item,onClick={focus=item},label={Text(item,fontSize=10.sp)}) } }
                    }
                }
                IntroField("Activité que tu préfères",activity,{activity=it},60)
                IntroField("Objectif quotidien (1 à 20 actions)",dailyTarget,{dailyTarget=it.filter(Char::isDigit).take(2)},2)
                Text("L'objectif quotidien sert de repère. Il ne bloque aucune fonctionnalité.",color=IntroMuted,fontSize=10.sp)
            }
            3 -> Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("Définis un rythme réaliste et choisis l'apparence de départ.",color=IntroMuted,fontSize=12.sp)
                IntroField("Tes disponibilités habituelles",availability,{availability=it},100,2)
                Text("UNITÉS DE MESURE",color=IntroMuted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("Métrique","Impérial").forEach { FilterChip(selected=units==it,onClick={units=it},label={Text(it)} ) } }
                Text("THÈME DE L'APPLICATION",color=IntroMuted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    listOf("AMOLED bleu","Océan","Violet","Ambre").forEach { FilterChip(selected=theme==it,onClick={theme=it},label={Text(it)},modifier=Modifier.fillMaxWidth()) }
                }
            }
            else -> Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                IntroInfo("Profil","$displayName · ${username.ifBlank { "@ascender" }}")
                IntroInfo("Priorité",focus)
                IntroInfo("Activité",activity.ifBlank { "Non définie" })
                IntroInfo("Rythme","${dailyTarget.toIntOrNull()?.coerceIn(1,20) ?: 3} actions par jour · ${availability.ifBlank { "À définir" }}")
                IntroInfo("Préférences","$units · $theme")
                Text("En terminant, ton profil sera enregistré et tu arriveras sur l'accueil. Tu pourras ensuite suivre le tutoriel complet.",color=IntroMuted,fontSize=12.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.CenterVertically) {
            if(step>0) OutlinedButton(onClick={step--},modifier=Modifier.weight(1f)) { Text("Retour") }
            Button(onClick={
                if(step<4) step++ else {
                    val finalProfile=UserProfile(
                        displayName.trim().ifBlank { "Mon profil" },
                        username.trim().let { if(it.isBlank()) "@ascender" else if(it.startsWith("@")) it else "@$it" },
                        bio.trim(),focus,(dailyTarget.toIntOrNull()?:3).coerceIn(1,20),motto.trim(),activity.trim(),availability.trim(),units
                    )
                    onComplete(finalProfile,theme)
                }
            },enabled=valid,modifier=Modifier.weight(2f),colors=ButtonDefaults.buttonColors(containerColor=IntroBlue)) {
                Text(if(step==4) "Terminer la configuration" else "Continuer",fontWeight=FontWeight.SemiBold)
            }
        }
        Text("Tu pourras modifier ces choix depuis ton profil et les paramètres.",color=IntroMuted,fontSize=10.sp)
    }
}

@Composable
private fun IntroField(label:String,value:String,onChange:(String)->Unit,max:Int,lines:Int=1) {
    OutlinedTextField(value=value,onValueChange={onChange(it.take(max))},modifier=Modifier.fillMaxWidth(),label={Text(label)},singleLine=lines==1,minLines=lines,maxLines=if(lines==1)1 else 3,colors=OutlinedTextFieldDefaults.colors(focusedTextColor=IntroText,unfocusedTextColor=IntroText,focusedBorderColor=IntroBlue,unfocusedBorderColor=IntroLine,focusedLabelColor=IntroBlue,unfocusedLabelColor=IntroMuted,cursorColor=IntroBlue))
}
@Composable
private fun IntroInfo(title:String,description:String) {
    Card(colors=CardDefaults.cardColors(containerColor=IntroCard),shape=RoundedCornerShape(21.dp),border=androidx.compose.foundation.BorderStroke(1.dp,IntroLine)) {
        Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(title,color=IntroBlue,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
            Text(description,color=IntroText,fontSize=12.sp)
        }
    }
}

private data class GuideTopic(val title:String,val section:String,val description:String,val howTo:String,val destination:Int?)

@Composable
fun GuidePage(modifier:Modifier,experimental:Boolean,onNavigate:(Int)->Unit) {
    val topics=buildList {
        add(GuideTopic("Accueil","Navigation","L'accueil résume ta journée et ta progression. Les cartes dépendent des modules que tu as choisis d'afficher.","Consulte les habitudes du jour, les tâches restantes, les objectifs et les accès rapides. Utilise le bouton menu en haut à gauche pour changer de rubrique.",0))
        add(GuideTopic("Menu latéral","Navigation","Le menu vertical donne accès à toutes les rubriques d'ASCEND.","Appuie sur le bouton hamburger en haut à gauche. Sélectionne une rubrique ; le menu se referme automatiquement. Le bandeau du haut affiche la page ouverte.",null))
        add(GuideTopic("Sport","Suivi sportif","Enregistre une séance et conserve un historique local de tes activités.","Choisis une activité, règle le poids utilisé pour l'estimation, lance le chronomètre puis mets-le en pause ou termine la séance. Ajoute l'intensité, le lieu et tes notes. Les calories sont une estimation, pas une mesure médicale.",1))
        add(GuideTopic("Habitudes","Régularité","Les habitudes suivent les petites actions que tu souhaites répéter.","Crée une habitude avec une description, un domaine, une fréquence, une cible, une unité et éventuellement une heure de rappel. Coche-la quand elle est faite. Consulte la série et l'historique des jours validés.",2))
        add(GuideTopic("Tâches","Organisation","Les tâches représentent les actions ponctuelles à terminer.","Ajoute un titre, une description, une catégorie, une priorité, une échéance, une heure limite et une durée estimée. Coche la tâche lorsqu'elle est terminée. Supprime celles qui ne sont plus utiles.",3))
        add(GuideTopic("Objectifs","Progression","Les objectifs permettent de suivre un résultat sur plusieurs étapes.","Définis le domaine, la valeur cible, l'unité, les dates et ta motivation. Mets à jour la progression au fil du temps. L'indicateur visuel montre le chemin restant.",4))
        add(GuideTopic("Routines","Rituels","Une routine regroupe des actions planifiées selon les jours de la semaine.","Choisis les jours, le moment, l'heure et la durée prévue. Consulte les routines dues aujourd'hui et valide leur réalisation. Une validation quotidienne ne rapporte sa récompense qu'une fois par jour.",5))
        add(GuideTopic("Planning","Calendrier","Le planning sert à organiser tes événements et rendez-vous datés.","Choisis un jour de la semaine puis ajoute un événement avec titre, description, date, heure, lieu, durée, catégorie, priorité et notes de préparation. Tu peux naviguer entre les semaines.",6))
        add(GuideTopic("Profil","Espace personnel","Le profil rassemble tes informations, tes préférences, tes statistiques principales et tes éléments cosmétiques équipés.","Modifie le nom affiché, l'identifiant, la biographie, ton domaine prioritaire, ton objectif quotidien, ta devise, ton activité préférée, tes disponibilités, les unités et tes notes. Les changements sont enregistrés sur l'appareil.",7))
        add(GuideTopic("Statistiques","Analyse","Les statistiques regroupent tes données d'activité afin de visualiser ta régularité.","Consulte les minutes de sport, les séances, les calories estimées, les objectifs atteints, la progression hebdomadaire et les éléments à venir. Les résultats dépendent des données que tu saisis.",8))
        add(GuideTopic("Défis","Motivation","Les défis ajoutent des objectifs temporaires et des récompenses virtuelles.","Crée un défi avec des règles, un domaine, une cible, une unité, une durée et des récompenses XP/pièces. Mets à jour son avancement et vérifie s'il est terminé.",9))
        add(GuideTopic("Paramètres","Personnalisation","Les paramètres permettent d'adapter l'apparence et l'organisation de l'application.","Choisis un thème, règle les cartes visibles sur l'accueil et consulte les options de sauvegarde ou de gestion des données disponibles dans cette version.",10))
        add(GuideTopic("XP, niveaux et pièces","Progression","Les actions prises en charge peuvent attribuer des points d'expérience et des pièces virtuelles.","L'XP fait progresser ton niveau. Les pièces servent à acheter des éléments cosmétiques dans la boutique. Les récompenses sont locales et ne représentent pas de l'argent réel.",null))
        add(GuideTopic("Boutique","Personnalisation","La boutique propose des éléments cosmétiques à débloquer avec les pièces gagnées dans l'application.","Parcours les avatars, cadres, titres, icônes et thèmes. Achète avec les pièces virtuelles puis équipe les éléments depuis la boutique ou ton profil. Aucun paiement réel n'est demandé.",if(experimental)13 else 12))
        if(experimental) add(GuideTopic("Administration BETA","Outils expérimentaux","Le panneau d'administration est réservé aux versions expérimentales et sert à tester les réglages internes.","Utilise-le uniquement pour les tests. Certaines actions peuvent effacer des données locales ou réinitialiser la progression. Il n'est pas proposé dans la version stable.",12))
        add(GuideTopic("Données et confidentialité","À savoir","ASCEND est conçu pour fonctionner sans compte et sans serveur obligatoire.","Les informations restent dans le stockage local de l'application. Désinstaller l'application ou effacer ses données Android peut supprimer ces informations. Utilise les fonctions de sauvegarde disponibles dans les paramètres pour conserver une copie.",10))
    }
    LazyColumn(modifier.fillMaxSize().background(IntroBg),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        item {
            Text("CENTRE D'AIDE",color=IntroBlue,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text("Guide complet d'ASCEND",color=IntroText,fontSize=25.sp,fontWeight=FontWeight.Bold)
            Text("Découvre chaque rubrique, son utilité et les étapes pour bien l'utiliser. Tu peux revenir ici à tout moment.",color=IntroMuted,fontSize=12.sp)
            Spacer(Modifier.height(5.dp))
            LinearProgressIndicator(progress={1f},modifier=Modifier.fillMaxWidth(),color=IntroBlue,trackColor=IntroLine)
        }
        items(topics) { topic ->
            Card(colors=CardDefaults.cardColors(containerColor=IntroCard),shape=RoundedCornerShape(19.dp),border=androidx.compose.foundation.BorderStroke(1.dp,IntroLine)) {
                Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text(topic.section.uppercase(),color=IntroBlue,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    Text(topic.title,color=IntroText,fontSize=16.sp,fontWeight=FontWeight.Bold)
                    Text(topic.description,color=IntroMuted,fontSize=12.sp)
                    Text(topic.howTo,color=IntroText,fontSize=12.sp,lineHeight=18.sp)
                    if(topic.destination!=null) {
                        TextButton(onClick={onNavigate(topic.destination)}) { Text("Ouvrir cette rubrique  →",color=IntroBlue) }
                    }
                }
            }
        }
        item { Text("Besoin de revoir une explication ? Ce guide reste accessible depuis le menu latéral.",color=IntroMuted,fontSize=11.sp,modifier=Modifier.padding(vertical=8.dp)) }
    }
}


@Composable
fun NalaWelcomeScreen(onBegin: () -> Unit) {
    val messages = remember {
        listOf(
            "Salut ! Moi, c'est Nala. Avant que tu configures ASCEND, je veux te montrer comment je peux t'accompagner. Installe-toi, je vais tout t'expliquer.",
            "Je suis ton compagnon intégré à ASCEND. Tu peux m'ouvrir depuis ma rubrique dans le menu ou grâce à mon petit raccourci flottant. Tu peux m'écrire naturellement : une question, une idée, une tâche à organiser ou simplement quelques mots sur ta journée.",
            "Je fonctionne directement sur ton appareil, même sans connexion Internet. Mes réponses viennent d'un moteur local et de scénarios intégrés : je peux discuter, donner des conseils simples et utiliser les informations déjà enregistrées dans ASCEND. Je ne suis pas un service d'intelligence artificielle connecté au cloud et je ne connais pas automatiquement tout ce qui se passe dans ta vie.",
            "Je peux t'aider à organiser ton quotidien. Selon ta demande, je peux préparer des tâches, des habitudes, des objectifs, des routines ou des éléments de planning et de défi. Quand une action est proposée, vérifie son contenu puis valide-la avant qu'elle soit ajoutée. Tu gardes le contrôle de tes données et de ce qui est enregistré.",
            "Je peux aussi consulter les informations disponibles dans ASCEND pour te répondre : tes tâches en attente, tes habitudes validées, tes objectifs, tes séances, ton niveau, ton XP et tes pièces. Plus tu renseignes correctement l'application, plus mes réponses liées à ton activité peuvent être pertinentes.",
            "Tes actions dans ASCEND peuvent te faire gagner de l'expérience et des pièces virtuelles. L'XP fait évoluer ton niveau et les pièces permettent de débloquer des éléments cosmétiques dans la boutique. Ces pièces n'ont aucune valeur monétaire et ne sont pas de l'argent réel.",
            "Tu peux personnaliser ma façon de te parler dans mes paramètres : ton, personnalité, vitesse d'écriture, petits échanges et certaines réponses. Je peux afficher une animation pendant que je prépare ma réponse. Ces réglages restent enregistrés localement sur ton appareil.",
            "Dans les versions expérimentales, des outils de test supplémentaires peuvent être disponibles. Le mode debug sert à examiner certains éléments de mon fonctionnement. Le mode Dark Nala permet d'ajuster manuellement l'XP et les pièces après saisie du code PIN. Les actions sensibles de l'administration sont également protégées par ce code.",
            "Une précision importante : je peux me tromper ou ne pas comprendre une phrase. Reformule simplement ta demande ou utilise directement les rubriques d'ASCEND. Je ne remplace pas un professionnel, je ne réalise pas d'actions en dehors de l'application et je ne peux pas garantir qu'une suggestion soit toujours adaptée.",
            "Voilà, tu sais maintenant comment je fonctionne. La suite, c'est ton espace : tu vas pouvoir créer ton profil, choisir tes priorités et régler ASCEND à ton rythme. Je resterai accessible pendant ton aventure. À toi de jouer !"
        )
    }
    val revealed = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    var writing by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        messages.forEach { message ->
            val buffer = StringBuilder()
            message.forEach { character ->
                buffer.append(character)
                writing = buffer.toString()
                delay(if (character == '.' || character == '!' || character == '?') 105 else 17)
            }
            revealed.add(message)
            writing = ""
            delay(520)
        }
        finished = true
    }
    Column(
        Modifier.fillMaxSize().background(IntroBg).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NalaMascot(Modifier.size(46.dp), mood = 1)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("NALA", color = IntroText, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text(if (finished) "PRÉSENTATION TERMINÉE" else "NALA EST EN TRAIN D'ÉCRIRE", color = IntroMuted, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
            Text("ASCEND", color = IntroBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        }
        LinearProgressIndicator(
            progress = { if (messages.isEmpty()) 1f else (revealed.size + if (writing.isNotEmpty()) 0.5f else 0f) / messages.size.toFloat() },
            modifier = Modifier.fillMaxWidth(),
            color = IntroBlue,
            trackColor = IntroLine
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            revealed.forEachIndexed { index, message ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = IntroCard),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IntroLine)
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (index == 0) NalaMascot(Modifier.size(38.dp))
                        else Surface(color = Color(0xFF172A43), shape = RoundedCornerShape(12.dp)) {
                            Text("N", color = IntroBlue, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
                        }
                        Text(message, color = IntroText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (writing.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10213A)),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IntroBlue.copy(alpha = 0.55f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NalaMascot(Modifier.size(38.dp), mood = 1)
                        Text(writing + "▍", color = IntroText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Button(
            onClick = onBegin,
            enabled = finished,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IntroBlue, disabledContainerColor = IntroLine),
            shape = RoundedCornerShape(17.dp)
        ) {
            Text("COMMENCER L'AVENTURE", fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
        Text(
            if (finished) "La configuration initiale commence maintenant." else "Prends le temps de lire : Nala termine son explication…",
            color = IntroMuted,
            fontSize = 10.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
