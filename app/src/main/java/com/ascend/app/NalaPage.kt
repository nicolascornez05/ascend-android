package com.ascend.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NalaReply(val question: String, val answer: (Progression, Int, Int, Int, Int) -> String)

@Composable
fun NalaMascot(modifier: Modifier = Modifier, mood: Int = 0) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val repo=remember { LocalRepository(context) }
    val cosmetic=repo.equippedItems()["Nala"] ?: "nala_classic"
    val animate=repo.nalaPreferences().animateCharacter && repo.appPreferences().animationsEnabled
    val transition=rememberInfiniteTransition(label="nala_full_body")
    val bob by transition.animateFloat(initialValue=0f,targetValue=if(animate) 3.5f else 0f,animationSpec=infiniteRepeatable(tween(1900,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="nala_bob")
    val fur=when(cosmetic){"nala_gold"->Color(0xFFD8B15D);"nala_cyber","nala_neon"->Color(0xFF778DAF);"nala_sport","nala_pilot"->Color(0xFF8A929D);"nala_winter","nala_astronaut"->Color(0xFFB8C6D8);"nala_royal","nala_detective"->Color(0xFF9B8BB8);"nala_forest"->Color(0xFF718F79);"nala_rainbow"->Color(0xFFBD8BC9);"nala_hoodie"->Color(0xFF9B8278);"nala_pajamas"->Color(0xFF91A9D6);else->Color(0xFF85817C)}
    val accent=when(cosmetic){"nala_gold"->Color(0xFFFFD166);"nala_cyber","nala_neon"->Color(0xFF45C8FF);"nala_sport"->Color(0xFF57D6A0);"nala_winter","nala_astronaut"->Color(0xFF9EDBFF);"nala_royal","nala_detective"->Color(0xFFD6A6FF);"nala_forest"->Color(0xFF8FD19E);"nala_pilot"->Color(0xFFFFA45B);"nala_pajamas"->Color(0xFFB6C7FF);"nala_rainbow"->Color(0xFFFF83C5);else->Color(0xFFE95C9B)}
    Canvas(modifier=modifier.offset(y=bob.dp)) {
        val w=size.width;val h=size.height;val dark=Color(0xFF37383D);val cream=Color(0xFFF0EDE7)
        val tail=Path().apply{moveTo(w*.68f,h*.69f);cubicTo(w*.98f,h*.67f,w*.96f,h*.42f,w*.82f,h*.48f)}
        drawPath(tail,fur,style=androidx.compose.ui.graphics.drawscope.Stroke(width=w*.085f,cap=androidx.compose.ui.graphics.StrokeCap.Round))
        val leftEar=Path().apply{moveTo(w*.25f,h*.28f);lineTo(w*.28f,h*.04f);lineTo(w*.46f,h*.20f);close()}
        val rightEar=Path().apply{moveTo(w*.54f,h*.20f);lineTo(w*.75f,h*.04f);lineTo(w*.78f,h*.29f);close()}
        drawPath(leftEar,fur);drawPath(rightEar,fur);drawOval(brush=Brush.radialGradient(listOf(Color(0xFFF4E8DE),fur,dark),center=Offset(w*.42f,h*.27f),radius=w*.72f),topLeft=Offset(w*.18f,h*.14f),size=Size(w*.64f,h*.48f))
        drawOval(cream,Offset(w*.29f,h*.35f),Size(w*.42f,h*.22f));drawOval(cream,Offset(w*.25f,h*.43f),Size(w*.25f,h*.13f));drawOval(cream,Offset(w*.50f,h*.43f),Size(w*.25f,h*.13f))
        for(i in 0..2)drawLine(dark,Offset(w*(.36f+i*.12f),h*.20f),Offset(w*(.38f+i*.10f),h*.32f),w*.025f)
        drawOval(dark,Offset(w*.35f,h*.34f),Size(w*.075f,h*.065f));drawOval(dark,Offset(w*.575f,h*.34f),Size(w*.075f,h*.065f))
        drawCircle(Color.White,w*.012f,Offset(w*.38f,h*.36f));drawCircle(Color.White,w*.012f,Offset(w*.605f,h*.36f))
        val nose=Path().apply{moveTo(w*.47f,h*.46f);lineTo(w*.53f,h*.46f);lineTo(w*.50f,h*.50f);close()};drawPath(nose,accent)
        drawLine(dark,Offset(w*.50f,h*.50f),Offset(w*.50f,h*.54f),w*.009f);drawLine(dark,Offset(w*.50f,h*.54f),Offset(w*.46f,h*.56f),w*.009f);drawLine(dark,Offset(w*.50f,h*.54f),Offset(w*.54f,h*.56f),w*.009f)
        drawOval(brush=Brush.radialGradient(listOf(fur.copy(alpha=.78f),fur,Color(0xFF333844)),center=Offset(w*.40f,h*.62f),radius=w*.60f),topLeft=Offset(w*.29f,h*.54f),size=Size(w*.42f,h*.36f));drawOval(cream,Offset(w*.39f,h*.61f),Size(w*.22f,h*.23f))
        drawRoundRect(fur,Offset(w*.25f,h*.66f),Size(w*.16f,h*.24f),androidx.compose.ui.geometry.CornerRadius(w*.08f));drawRoundRect(fur,Offset(w*.59f,h*.66f),Size(w*.16f,h*.24f),androidx.compose.ui.geometry.CornerRadius(w*.08f))
        drawRoundRect(cream,Offset(w*.25f,h*.82f),Size(w*.17f,h*.10f),androidx.compose.ui.geometry.CornerRadius(w*.05f));drawRoundRect(cream,Offset(w*.58f,h*.82f),Size(w*.17f,h*.10f),androidx.compose.ui.geometry.CornerRadius(w*.05f))
        drawLine(accent,Offset(w*.34f,h*.59f),Offset(w*.66f,h*.59f),w*.045f);drawCircle(accent,w*.035f,Offset(w*.50f,h*.62f))
        if(cosmetic=="nala_cyber"){drawLine(accent,Offset(w*.34f,h*.68f),Offset(w*.66f,h*.68f),w*.025f);drawCircle(accent,w*.025f,Offset(w*.50f,h*.77f))}
        if(cosmetic=="nala_winter")drawRoundRect(accent,Offset(w*.32f,h*.57f),Size(w*.36f,h*.075f),androidx.compose.ui.geometry.CornerRadius(w*.03f))
        if(cosmetic=="nala_cyber"||cosmetic=="nala_neon"){drawLine(accent,Offset(w*.29f,h*.25f),Offset(w*.71f,h*.25f),w*.018f);drawCircle(accent,w*.018f,Offset(w*.50f,h*.72f))}
        if(cosmetic=="nala_hoodie"||cosmetic=="nala_pajamas"||cosmetic=="nala_pilot"||cosmetic=="nala_detective"||cosmetic=="nala_astronaut"){drawRoundRect(accent.copy(alpha=.8f),Offset(w*.31f,h*.61f),Size(w*.38f,h*.20f),androidx.compose.ui.geometry.CornerRadius(w*.05f));drawCircle(Color.White,w*.018f,Offset(w*.50f,h*.70f))}
        if(cosmetic=="nala_rainbow"){drawLine(Color(0xFFFF6B6B),Offset(w*.33f,h*.60f),Offset(w*.67f,h*.60f),w*.035f);drawLine(Color(0xFF62D6A8),Offset(w*.33f,h*.65f),Offset(w*.67f,h*.65f),w*.025f)}
        if(cosmetic=="nala_pilot"||cosmetic=="nala_detective"){drawRoundRect(accent,Offset(w*.34f,h*.13f),Size(w*.32f,h*.045f),androidx.compose.ui.geometry.CornerRadius(w*.02f))}
        if(cosmetic=="nala_royal"){val crown=Path().apply{moveTo(w*.39f,h*.13f);lineTo(w*.40f,h*.04f);lineTo(w*.48f,h*.11f);lineTo(w*.50f,h*.025f);lineTo(w*.54f,h*.11f);lineTo(w*.62f,h*.04f);lineTo(w*.61f,h*.15f);close()};drawPath(crown,accent)}
        if(mood>0)drawCircle(Color(0xFFFFD166),w*.025f,Offset(w*.83f,h*.19f))
    }
}

private data class NalaChatMessage(val fromUser:Boolean,val text:String,val typing:Boolean=false)

private fun nalaAnswer(question:String,p:Progression,habits:Int,tasks:Int,goals:Int,sessions:Int,routines:Int,previous:String,prefs:NalaPreferences):String {
 val q=question.lowercase().trim()
 val greeting=listOf("bonjour","salut","coucou","hello","hey","yo").any{q==it || q.startsWith("$it ")}
 val response = when {
  greeting -> prefs.greeting
  listOf("organiser ma journée","organiser ma journee","planning du jour","par quoi commencer","je ne sais pas par où commencer","je sais pas par où commencer").any{q.contains(it)} -> "On va faire simple : choisis une tâche importante, une petite action pour toi et un moment de pause. Tu as $tasks tâche(s) en attente et $habits habitude(s) déjà validée(s). Je te conseille de commencer par une action de 10 minutes, puis de réévaluer."
  listOf("je procrastine","procrastination","j'arrive pas à commencer","j'arrive pas a commencer","pas envie de faire").any{q.contains(it)} -> "On réduit la marche : ouvre simplement la tâche, prépare ce qu'il faut et fais deux minutes. Tu n'as pas besoin de terminer maintenant. Le but est seulement de démarrer."
  listOf("je suis démotivé","je suis demotive","j'ai abandonné","j'ai abandonne","je n'y arrive pas").any{q.contains(it)} -> "Une période difficile n'efface pas tes efforts précédents. On peut repartir avec un objectif minuscule aujourd'hui. Quelle serait la chose la plus facile à reprendre ?"
  listOf("bonne nuit","je vais dormir","dormir","me reposer").any{q.contains(it)} -> "Alors termine tranquillement ce que tu fais, pose ton téléphone et accorde-toi du repos. Demain, on pourra reprendre avec une petite priorité."
  listOf("comment progresser","comment m'améliorer","comment m ameliorer","améliorer mon organisation","ameliorer mon organisation").any{q.contains(it)} -> "Je te propose trois étapes : une priorité claire par jour, des tâches découpées en petites étapes et un bilan rapide le soir. La régularité compte davantage qu'une journée parfaite."
  listOf("ça va","ca va","comment vas-tu","comment tu vas","tu vas bien").any{q.contains(it)} -> "Moi, je suis toujours prête à discuter avec toi ! Mais surtout, comment toi tu te sens aujourd'hui ? Bonne journée, journée compliquée, ou un peu des deux ?"
  listOf("tu fais quoi","que fais-tu","tu fais quoi de beau","quoi de neuf chez toi").any{q.contains(it)} -> "Je suis tranquillement avec toi, prête à écouter tes histoires ou à t'aider dans ASCEND. Et toi, qu'est-ce que tu fais en ce moment ?"
  listOf("qui es-tu","tu es qui","parle de toi","présente-toi").any{q.contains(it)} -> "Je suis Nala, ta petite compagne dans ASCEND. Je suis inspirée de ton chat : j'aime les petites victoires, les discussions et les pauses câlins imaginaires. Je fonctionne hors ligne avec des réponses intégrées."
  listOf("raconter ma vie","raconter ma journée","j'ai besoin de parler","besoin de parler","je veux parler","écoute-moi","ecoute-moi","je peux te raconter").any{q.contains(it)} -> "Bien sûr. Prends ton temps, je t'écoute. Tu peux me raconter ce qui s'est passé, ce qui te préoccupe ou simplement ce que tu as en tête. Qu'est-ce qui t'a marqué aujourd'hui ?"
  listOf("ça ne va pas","ca ne va pas","je vais mal","pas bien","triste","j'en ai marre","je suis seul","je me sens seul").any{q.contains(it)} -> "Je suis désolée que tu traverses ça. Tu peux m'en parler sans devoir tout expliquer parfaitement. Qu'est-ce qui te pèse le plus en ce moment ?"
  listOf("stress","angoissé","angoisse","inquiet","inquiète","pression").any{q.contains(it)} -> "Ça peut être lourd de garder tout ça pour soi. On peut prendre les choses une par une. Qu'est-ce qui te stresse le plus : quelque chose qui vient d'arriver ou quelque chose que tu anticipes ?"
  listOf("content","heureux","heureuse","bonne nouvelle","ça s'est bien passé","ca s'est bien passe").any{q.contains(it)} -> "Oh, ça fait plaisir à lire ! Raconte-moi, qu'est-ce qui s'est passé ?"
  listOf("fatigué","fatigue","épuisé","epuise","pas dormi").any{q.contains(it)} -> "Alors on va y aller doucement. Tu as pu te reposer un peu ? Parfois, alléger la journée est déjà une bonne décision."
  listOf("merci","super","bravo","cool","ça marche","d'accord","ok").any{q==it || q.startsWith("$it ") } -> "Avec plaisir. Je suis là pour continuer à discuter. Tu veux me raconter la suite ?"
  listOf("tu te souviens","tu te rappelles","tu connais mon","tu sais que").any{q.contains(it)} -> "Je peux utiliser ce que tu me racontes pendant notre discussion et les informations ASCEND disponibles. En revanche, je ne garde pas automatiquement le détail de ta vie personnelle après la fermeture de cette conversation."
  listOf("xp","experience","expérience","points").any{q.contains(it)} -> "Tu gagnes de l'XP en validant tes habitudes, tâches, objectifs, routines et séances. Tu as actuellement ${p.xp} XP. Chaque petite action compte."
  listOf("niveau","level","prochain niveau").any{q.contains(it)} -> "Tu es au niveau ${p.xp/100+1}. Il te manque ${100-(p.xp%100)} XP pour le prochain niveau."
  listOf("piece","pièce","coins","boutique","acheter").any{q.contains(it)} -> "Tu as ${p.coins} pièces ASCEND. Elles servent à débloquer des éléments cosmétiques dans la boutique. Aucun achat réel."
  listOf("habitude","routine","discipline","régulier","regular").any{q.contains(it)} -> "Aujourd'hui, tu as validé $habits habitude(s) et tu as $routines routine(s). Choisis une action facile à répéter. La discipline se construit avec la régularité, pas la perfection."
  listOf("tache","tâche","faire","priorité","priorite","retard").any{q.contains(it)} -> "Il te reste $tasks tâche(s). Choisis celle qui aura le plus d'impact, puis consacre-lui 10 à 15 minutes."
  listOf("objectif","but","projet").any{q.contains(it)} -> "Tu as $goals objectif(s). Découpe le prochain en une petite étape concrète réalisable aujourd'hui."
  listOf("sport","entrainement","entraînement","séance","seance","bouger").any{q.contains(it)} -> "Tu as enregistré $sessions séance(s). Adapte l'effort à ton énergie et pense aussi à récupérer."
  listOf("conseil","aujourd'hui","aujourdhui","quoi faire","aide").any{q.contains(it)} -> when { tasks>0 -> "Mon conseil : choisis une tâche parmi les $tasks restantes et avance dessus pendant 15 minutes." ; habits==0 -> "Commence par une habitude simple aujourd'hui. Une seule action suffit." ; goals>0 -> "Tu as déjà validé $habits habitude(s). Accorde un petit créneau à l'un de tes objectifs." ; else -> "Choisis une priorité réaliste et garde du temps pour souffler." }
  listOf("progrès","progres","statistique","stats","évolution","evolution").any{q.contains(it)} -> "Ton aperçu : ${p.xp} XP, niveau ${p.xp/100+1}, ${p.coins} pièces, $habits habitude(s) validée(s), $tasks tâche(s) en attente et $sessions séance(s)."
  listOf("motivation","motivé","difficile","abandon").any{q.contains(it)} -> "Tu as le droit de ralentir. La constance ne signifie pas tout réussir chaque jour. Fais une petite chose si tu en as l'énergie, sinon récupère."
  q.length < 3 -> "Je t'écoute. Tu peux m'en dire un peu plus ?"
  else -> extendedNalaAnswer(question,p,habits,tasks,goals,sessions,routines,emptyList()) ?: prefs.customFallback
 }
 return when {
  !prefs.smallTalk && (q in listOf("salut","bonjour","coucou","hello","hey") || q.contains("tu fais quoi") || q.contains("ça va") || q.contains("ca va")) -> "Je suis surtout configurée pour t'aider dans ASCEND. Tu peux me demander de préparer tes tâches, objectifs, habitudes ou projets."
  prefs.tone.contains("motivant",ignoreCase=true) -> response + " On avance étape par étape."
  prefs.tone.contains("formel",ignoreCase=true) -> response.replace("Coucou !","Bonjour.")
  prefs.tone.contains("humour",ignoreCase=true) -> response + " Nala approuve cette petite avancée."
  else -> response
 }
}


private fun guidedNalaAnswer(question:String,p:Progression,habits:Int,tasks:Int,goals:Int,sessions:Int,routines:Int,prefs:NalaPreferences):String {
 val q=question.lowercase()
 return when {
  listOf("tache","tâche","organiser","planning").any{q.contains(it)}->"Mode guidé : je peux t'aider à classer tes tâches, choisir une priorité et découper un gros travail en étapes. Dis-moi ce que tu dois faire."
  listOf("habitude","routine").any{q.contains(it)}->"Mode guidé : choisissons une habitude simple, son moment, sa fréquence et une version minimale pour les journées chargées."
  listOf("sport","forme","entrainement","entraînement").any{q.contains(it)}->"Mode guidé : indique ton objectif, ton niveau et ton temps disponible. Je préparerai une proposition progressive."
  listOf("objectif","projet").any{q.contains(it)}->"Mode guidé : définissons le résultat attendu, une échéance, puis trois premières étapes concrètes."
  else->extendedNalaAnswer(question,p,habits,tasks,goals,sessions,routines,emptyList())?:"Je suis en mode guidé. Choisis un sujet parmi les suggestions ou passe en mode libre pour discuter plus naturellement."
 }
}
private data class NalaActionDraft(val title:String,val type:String,val detail:String="",val checked:Boolean=true)
@Composable
fun NalaPage(
 modifier:Modifier=Modifier,
 progression:Progression,
 habits:MutableList<Habit>,
 tasks:MutableList<TaskItem>,
 goals:MutableList<Goal>,
 sessions:List<SportSession>,
 routines:MutableList<Routine>,
 plannerEntries:MutableList<PlannerEntry>,
 challenges:MutableList<Challenge>,
 repo:LocalRepository,
 onProgressionChanged:()->Unit
) {
 val doneHabits=habits.count{it.completedOn==repo.today()}
 val openTasks=tasks.count{!it.done}
 val messages=remember{androidx.compose.runtime.mutableStateListOf<NalaChatMessage>()}
 var draft by remember{mutableStateOf("")}
 var typingIndex by remember{mutableIntStateOf(-1)}
 var lastUserMessage by remember{mutableStateOf("")}
 var nalaPrefs by remember { mutableStateOf(repo.nalaPreferences()) }
 var queuedReply by remember { mutableStateOf<String?>(null) }
 var pendingActions by remember{mutableStateOf<List<NalaActionDraft>>(emptyList())}
 var deleteTarget by remember{mutableStateOf<String?>(null)}
 var deleteType by remember{mutableStateOf("")}
 var showDeleteConfirm by remember{mutableStateOf(false)}
 val selectedActions=remember{androidx.compose.runtime.mutableStateListOf<Int>()}
 val listState=androidx.compose.foundation.lazy.rememberLazyListState()

 fun reply(text:String,literal:Boolean=false) {
  messages.add(NalaChatMessage(false,"",true))
  typingIndex=messages.lastIndex
  if(literal) queuedReply=text else lastUserMessage=text
 }
 fun makePlan(text:String) {
  val q=text.lowercase()
  val projectName=text.substringAfter("projet", "").trim().ifBlank { text.substringAfter("créer", "").trim().ifBlank { text.substringAfter("creer", "").trim() } }.take(50).ifBlank { "Mon nouveau projet" }
  val plan=when {
   q.contains("habitude") -> listOf(NalaActionDraft("Créer l'habitude : "+text.substringAfter("habitude").trim().ifBlank{"Nouvelle habitude"},"habit","Nouvelle habitude à suivre régulièrement"))
   q.contains("tâche") || q.contains("tache") -> {
    val raw=when { text.contains(":") -> text.substringAfter(":"); q.contains("tâches") -> text.substringAfter("tâches",text.substringAfter("taches","")); else -> text.substringAfter("tâche",text.substringAfter("tache","")) }.trim().removePrefix("pour ").removePrefix("de ")
    val titles=raw.split(Regex("[,;\\n]+|\\s+et\\s+")).map { it.trim().removePrefix("-").trim() }.filter { it.isNotBlank() }.take(30)
    (if(titles.isEmpty()) listOf("Nouvelle tâche") else titles).map { title -> NalaActionDraft(title.replaceFirstChar { if(it.isLowerCase()) it.titlecase() else it.toString() },"task","Tâche créée depuis la discussion avec Nala") }
   }
   q.contains("objectif") -> listOf(NalaActionDraft(text.substringAfter("objectif").trim().ifBlank{"Nouvel objectif"},"goal","Objectif défini avec Nala"))
   q.contains("routine") -> listOf(NalaActionDraft(text.substringAfter("routine").trim().ifBlank{"Nouvelle routine"},"routine","Routine créée avec Nala"))
   q.contains("défi") || q.contains("defi") -> listOf(NalaActionDraft(text.substringAfter("défi",text.substringAfter("defi")).trim().ifBlank{"Nouveau défi"},"challenge","Défi proposé par Nala"))
   q.contains("événement") || q.contains("evenement") || q.contains("planning") -> listOf(NalaActionDraft(text.substringAfter("planning").trim().ifBlank{"Nouvel événement"},"planner","Événement ajouté au planning"))
   listOf("sport","forme","muscle","courir","course").any{q.contains(it)} -> listOf(
    NalaActionDraft("Définir un objectif sportif","goal","Progression sportive sur 30 jours"),
    NalaActionDraft("Prévoir 3 séances adaptées","task","Planifier trois séances progressives"),
    NalaActionDraft("Créer une routine d'échauffement","routine","Échauffement de 10 minutes"),
    NalaActionDraft("Bloquer un créneau de préparation","planner","Préparation du projet sportif")
   )
   listOf("maison","déménagement","demenagement","rangement","ménage","menage").any{q.contains(it)} -> listOf(
    NalaActionDraft("Définir le résultat à atteindre","goal","Organisation de la maison"),
    NalaActionDraft("Faire l'inventaire et les priorités","task","Lister les choses à organiser"),
    NalaActionDraft("Trier une zone pendant 15 minutes","task","Première étape concrète"),
    NalaActionDraft("Prévoir un créneau de rangement","planner","Session dédiée au projet")
   )
   listOf("travail","emploi","cv","candidature","formation").any{q.contains(it)} -> listOf(
    NalaActionDraft("Définir l'objectif professionnel","goal","Faire avancer mon projet professionnel"),
    NalaActionDraft("Mettre à jour mon CV","task","Préparer une version à jour du CV"),
    NalaActionDraft("Rechercher des opportunités","task","Identifier des offres pertinentes"),
    NalaActionDraft("Prévoir un créneau de candidature","planner","Session de recherche et candidature")
   )
   listOf("apprendre","apprentissage","compétence","competence","étudier","etudier").any{q.contains(it)} -> listOf(
    NalaActionDraft("Définir la compétence à acquérir","goal","Apprentissage progressif"),
    NalaActionDraft("Préparer les ressources nécessaires","task","Rassembler les supports"),
    NalaActionDraft("Créer une routine d'apprentissage","routine","20 minutes de pratique"),
    NalaActionDraft("Faire un premier bilan","planner","Évaluer les progrès")
   )
   else -> listOf(
    NalaActionDraft("Définir le résultat attendu","goal","Objectif principal : $projectName"),
    NalaActionDraft("Découper le projet en premières étapes","task","Lister les actions indispensables"),
    NalaActionDraft("Identifier les ressources nécessaires","task","Préparer le matériel et les informations"),
    NalaActionDraft("Planifier une première session","planner","Démarrage du projet"),
    NalaActionDraft("Créer une routine de suivi","routine","Faire un point régulier sur l'avancement"),
    NalaActionDraft("Faire un point hebdomadaire","habit","Revoir les avancées une fois par semaine"),
    NalaActionDraft("Lancer le premier défi du projet","challenge","Réaliser les premières étapes")
   )
  }
  pendingActions=plan
  selectedActions.clear()
  selectedActions.addAll(plan.indices)
  messages.add(NalaChatMessage(false,"Je peux préparer ce projet dans ASCEND. J'ai construit une première proposition avec un objectif et des actions concrètes. Vérifie la liste, décoche ce que tu ne souhaites pas, puis appuie sur « Créer la sélection ». Rien ne sera ajouté avant ta validation."))
 }
 fun createSelected() {
  val chosen=pendingActions.filterIndexed{i,_->i in selectedActions}
  if(chosen.isEmpty()) return
  val projectTitle=lastUserMessage.substringAfter("projet","").trim().ifBlank { "Projet personnel" }.take(55)
  val projectId=repo.nextId()
  chosen.forEach { action ->
   when(action.type) {
    "goal" -> { val item=Goal(repo.nextId(),projectTitle,1,0,description=action.detail,category="Projet",unit="étapes",motivation="NALA_PROJECT:$projectId");goals.add(item) }
    "task" -> { val item=TaskItem(repo.nextId(),action.title,description=action.detail,category="Projet",priority="Normale",notes="NALA_PROJECT:$projectId:$projectTitle");tasks.add(item) }
    "routine" -> routines.add(Routine(repo.nextId(),action.title,daysMask=127,description=action.detail,category="Projet",durationMinutes=15))
    "planner" -> plannerEntries.add(PlannerEntry(repo.nextId(),action.title,repo.today(),"18:00",category="Projet",description=action.detail,priority="Normale"))
    "habit" -> habits.add(Habit(repo.nextId(),action.title,description=action.detail,category="Projet",frequency="Hebdomadaire"))
    "challenge" -> challenges.add(Challenge(repo.nextId(),action.title,1,0,50,10,action.detail,category="Projet",durationDays=7))
   }
  }
  repo.saveGoals(goals.toList());repo.saveTasks(tasks.toList());repo.saveRoutines(routines.toList());repo.savePlannerEntries(plannerEntries.toList());repo.saveHabits(habits.toList());repo.saveChallenges(challenges.toList())
  pendingActions=emptyList();selectedActions.clear()
  reply("C'est créé ! J'ai ajouté les éléments sélectionnés dans tes modules ASCEND. Tu peux les retrouver dans les pages correspondantes et les modifier comme les autres éléments.",true)
 }
 fun sendMessage() {
  val question=draft.trim()
  if(question.isBlank() || typingIndex>=0) return
  draft=""
  messages.add(NalaChatMessage(true,question))
  lastUserMessage=question
  val q=question.lowercase()
  when {
   q.matches(Regex("/give\\s+(xp|coins)\\s+\\d+", RegexOption.IGNORE_CASE)) -> {
    val parts=q.split(Regex("\\s+"))
    val amount=parts.getOrNull(2)?.toIntOrNull()?.coerceIn(0,1000000) ?: 0
    if(amount<=0) reply("Montant invalide. Utilise /give xp montant ou /give coins montant.",true)
    else {
     if(parts[1]=="xp") repo.adjustProgression(amount,0) else repo.adjustProgression(0,amount)
     onProgressionChanged()
     reply("Easter egg activé : +$amount ${if(parts[1]=="xp") "XP" else "pièces"}.",true)
    }
   }
   nalaPrefs.memoryEnabled && (q.startsWith("souviens-toi de ") || q.startsWith("souviens toi de ") || q.startsWith("retiens que ") || q.startsWith("mémorise que ") || q.startsWith("memorise que ")) -> {
    val memory=question.substringAfter("de ",question.substringAfter("que ", "")).trim()
    if(memory.isNotBlank()){repo.rememberForNala(memory);reply("Je le garde en mémoire sur cet appareil. Tu pourras me le redemander plus tard.",true)}
    else reply("Dis-moi précisément ce que tu veux que je retienne.",true)
   }
   q.contains("tu te souviens") || q.contains("tu te rappelles") || q.contains("qu as-tu retenu") || q.contains("que retiens-tu") -> {
    val memories=if(nalaPrefs.memoryEnabled) repo.nalaMemories() else emptyList()
    reply(if(memories.isEmpty()) "Je n ai pas encore de souvenir enregistré. Tu peux me dire « Souviens-toi de… » pour que je le conserve localement." else "Voici ce que j ai retenu sur cet appareil :\\n"+memories.joinToString("\\n"){"• $it"},true)
   }
   listOf("supprime","supprimer","efface","effacer","enlève","enlever","delete").any{q.contains(it)} -> {
    deleteTarget=question.substringAfter("supprime",question.substringAfter("supprimer",question.substringAfter("efface",question.substringAfter("effacer",question)))).trim().removePrefix("moi ").removePrefix("le ").removePrefix("la ").removePrefix("les ").removePrefix("mon ").removePrefix("ma ").removePrefix("mes ").removePrefix("tâche ").removePrefix("taches ").removePrefix("tâches ").removePrefix("habitude ").removePrefix("habitudes ").removePrefix("objectif ").removePrefix("objectifs ").removePrefix("projet ").removePrefix("routine ").removePrefix("routines ").removePrefix("défi ").removePrefix("défis ").ifBlank{"élément"}
    deleteType=when {
     q.contains("habitude") -> "habitudes"
     q.contains("tâche") || q.contains("tache") -> "tâches"
     q.contains("objectif") || q.contains("projet") -> "objectifs et projets"
     q.contains("routine") -> "routines"
     q.contains("planning") || q.contains("événement") || q.contains("evenement") -> "événements du planning"
     q.contains("défi") || q.contains("defi") -> "défis"
     else -> "élément correspondant"
    }
    showDeleteConfirm=true
    reply("Je peux supprimer les $deleteType correspondant à ta demande. Vérifie bien avant de confirmer : cette action est irréversible.")
   }
   nalaPrefs.allowActions && listOf("crée","cree","créer","creer","prépare","prepare","organise","organiser","planifie","planifier","monter un projet","nouveau projet","ajoute","ajouter").any{q.contains(it)} -> makePlan(question)
   else -> reply(question)
  }
 }
 LaunchedEffect(messages.size,typingIndex) {
  if(messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
  val index=typingIndex
  if(index>=0 && index<messages.size) {
   val answer=queuedReply ?: if(nalaPrefs.conversationMode=="Guidé") guidedNalaAnswer(messages[index-1].text,progression,doneHabits,openTasks,goals.size,sessions.size,routines.size,nalaPrefs) else (extendedNalaAnswer(messages[index-1].text,progression,doneHabits,openTasks,goals.size,sessions.size,routines.size,if(nalaPrefs.memoryEnabled)repo.nalaMemories() else emptyList()) ?: nalaAnswer(messages[index-1].text,progression,doneHabits,openTasks,goals.size,sessions.size,routines.size,lastUserMessage,nalaPrefs))
   queuedReply=null
   if(nalaPrefs.showTyping) {
    var shown=""
    answer.forEachIndexed { charIndex,ch -> shown+=ch;messages[index]=NalaChatMessage(false,shown,true);if(charIndex%5==0) AscendAudio.typing(repo.appPreferences().typingSounds);kotlinx.coroutines.delay(nalaPrefs.responseSpeed.toLong()) }
   }
   messages[index]=NalaChatMessage(false,answer,false)
   typingIndex=-1
  }
 }
 Column(modifier.fillMaxSize().background(AscendTheme.background).imePadding()) {
  Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
   NalaMascot(Modifier.size(54.dp),mood=1)
   Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
    Text("Nala",color=AscendTheme.text,fontSize=21.sp,fontWeight=FontWeight.Bold)
    Text(nalaPrefs.personality+" · "+nalaPrefs.tone+" · "+nalaPrefs.conversationMode,color=AscendTheme.muted,fontSize=10.sp)
   }
   Surface(color=AscendTheme.selected,shape=RoundedCornerShape(20.dp)) {
    Text("Niv. "+(progression.xp/100+1),Modifier.padding(horizontal=11.dp,vertical=7.dp),color=AscendTheme.accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
   }
  }
  HorizontalDivider(color=AscendTheme.outline)
  LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=listState,contentPadding=PaddingValues(horizontal=15.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
   item {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Start) {
     Surface(color=AscendTheme.surface,shape=RoundedCornerShape(5.dp,18.dp,18.dp,18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,AscendTheme.outline)) {
      Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
       Text("Nala",color=Color(0xFFFFA1C8),fontSize=10.sp,fontWeight=FontWeight.Bold)
       Text("Je peux t'aider à transformer une idée en projet, préparer des tâches, objectifs, routines et événements, ou gérer tes éléments existants. Je te demanderai toujours confirmation avant une création groupée ou une suppression.",color=AscendTheme.text,fontSize=13.sp,lineHeight=19.sp)
      }
     }
    }
   }
   if(messages.isEmpty()) item {
    Column(verticalArrangement=Arrangement.spacedBy(7.dp)) {
     Text("ESSAIE PAR EXEMPLE",color=AscendTheme.muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
     listOf("Prépare-moi un projet sportif","Aide-moi à organiser ma semaine","Je veux créer une nouvelle habitude").forEach { q ->
      Surface(modifier=Modifier.fillMaxWidth().clickable{draft=q},color=AscendTheme.surface,shape=RoundedCornerShape(14.dp),border=androidx.compose.foundation.BorderStroke(1.dp,AscendTheme.outline)) {
       Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) { Text(q,color=AscendTheme.text,fontSize=12.sp,modifier=Modifier.weight(1f));Icon(Icons.Filled.ChevronRight,null,tint=AscendTheme.accent) }
      }
     }
    }
   }
   items(messages.size) { i ->
    val msg=messages[i]
    Row(Modifier.fillMaxWidth(),horizontalArrangement=if(msg.fromUser) Arrangement.End else Arrangement.Start,verticalAlignment=Alignment.Bottom) {
     if(!msg.fromUser) NalaMascot(Modifier.size(32.dp),mood=1)
     Surface(color=if(msg.fromUser) AscendTheme.selected else AscendTheme.surface,shape=if(msg.fromUser) RoundedCornerShape(18.dp,5.dp,18.dp,18.dp) else RoundedCornerShape(5.dp,18.dp,18.dp,18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,AscendTheme.outline),modifier=Modifier.widthIn(max=300.dp)) {
      if(msg.typing && msg.text.isBlank()) NalaTypingDots(Modifier.padding(horizontal=13.dp,vertical=12.dp)) else Text(msg.text+(if(msg.typing) " ▍" else ""),Modifier.padding(horizontal=13.dp,vertical=11.dp),color=AscendTheme.text,fontSize=13.sp,lineHeight=19.sp)
     }
    }
   }
   if(pendingActions.isNotEmpty()) item {
    Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,AscendTheme.outline)) {
     Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
      Text("PROPOSITION DE NALA",color=AscendTheme.accent,fontWeight=FontWeight.Bold,fontSize=10.sp,letterSpacing=1.sp)
      Text("Coche les éléments à ajouter",color=AscendTheme.text,fontWeight=FontWeight.SemiBold,fontSize=14.sp)
      pendingActions.forEachIndexed { index,action ->
       Row(verticalAlignment=Alignment.CenterVertically) {
        Checkbox(checked=index in selectedActions,onCheckedChange={checked->if(checked)selectedActions.add(index) else selectedActions.remove(index)})
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
         Text(action.title,color=AscendTheme.text,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
         Text(action.type.uppercase()+" · "+action.detail,color=AscendTheme.muted,fontSize=10.sp)
        }
       }
      }
      Button(onClick={createSelected()},enabled=selectedActions.isNotEmpty(),modifier=Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add,null);Spacer(Modifier.width(6.dp));Text("Créer la sélection") }
      TextButton(onClick={pendingActions=emptyList();selectedActions.clear()},modifier=Modifier.align(Alignment.End)) { Text("Annuler",color=AscendTheme.muted) }
     }
    }
   }
  }
  Surface(color=AscendTheme.surface,tonalElevation=3.dp) {
   Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    TextField(value=draft,onValueChange={draft=it},modifier=Modifier.weight(1f),placeholder={Text("Écris à Nala...",color=AscendTheme.muted,fontSize=13.sp)},shape=RoundedCornerShape(24.dp),singleLine=true,enabled=typingIndex<0,keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(imeAction=androidx.compose.ui.text.input.ImeAction.Send),keyboardActions=androidx.compose.foundation.text.KeyboardActions(onSend={sendMessage()}),colors=TextFieldDefaults.colors(focusedContainerColor=AscendTheme.background,unfocusedContainerColor=AscendTheme.background,disabledContainerColor=AscendTheme.background,focusedTextColor=AscendTheme.text,unfocusedTextColor=AscendTheme.text,cursorColor=AscendTheme.accent,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent))
    IconButton(onClick={sendMessage()},enabled=draft.isNotBlank()&&typingIndex<0,modifier=Modifier.size(48.dp).background(if(draft.isNotBlank()&&typingIndex<0)AscendTheme.accent else AscendTheme.outline,RoundedCornerShape(50))) { Icon(Icons.Filled.Send,contentDescription="Envoyer",tint=Color.White) }
   }
  }
 }

}

@Composable
private fun NalaTypingDots(modifier:Modifier=Modifier) {
 val t=androidx.compose.animation.core.rememberInfiniteTransition(label="nala_typing")
 val a by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450),androidx.compose.animation.core.RepeatMode.Reverse),label="a")
 val b by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450,delayMillis=150),androidx.compose.animation.core.RepeatMode.Reverse),label="b")
 val c by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450,delayMillis=300),androidx.compose.animation.core.RepeatMode.Reverse),label="c")
 Row(modifier,horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically) { listOf(a,b,c).forEach { alpha->Box(Modifier.size(7.dp).background(AscendTheme.accent.copy(alpha=alpha),RoundedCornerShape(50))) } }
}
