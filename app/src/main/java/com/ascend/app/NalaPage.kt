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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Lock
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
    val transition = rememberInfiniteTransition(label = "nala_idle")
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nala_bob"
    )
    Canvas(modifier = modifier.offset(y = bob.dp)) {
        val w = size.width
        val h = size.height
        val fur = Color(0xFF77736F)
        val dark = Color(0xFF37383D)
        val white = Color(0xFFF0EDE7)
        val pink = Color(0xFFE95C9B)
        // Ears and head: soft shaded 2.5D silhouette.
        val leftEar = Path().apply { moveTo(w*.22f,h*.40f); lineTo(w*.25f,h*.05f); lineTo(w*.46f,h*.24f); close() }
        val rightEar = Path().apply { moveTo(w*.56f,h*.24f); lineTo(w*.79f,h*.04f); lineTo(w*.82f,h*.43f); close() }
        drawPath(leftEar, Brush.linearGradient(listOf(Color(0xFF99918A), dark), Offset(0f,0f), Offset(w*.4f,h*.4f)))
        drawPath(rightEar, Brush.linearGradient(listOf(Color(0xFF9B9289), dark), Offset(w*.5f,0f), Offset(w,h*.4f)))
        drawOval(Brush.linearGradient(listOf(Color(0xFFA9A19A), fur, dark), Offset(0f,0f), Offset(w,h)), topLeft=Offset(w*.16f,h*.20f), size=Size(w*.68f,h*.66f))
        // White face blaze and cheeks.
        drawOval(Brush.linearGradient(listOf(Color.White, white), Offset(w*.3f,h*.25f), Offset(w*.7f,h*.85f)), topLeft=Offset(w*.27f,h*.43f), size=Size(w*.46f,h*.37f))
        drawOval(white, topLeft=Offset(w*.23f,h*.57f), size=Size(w*.28f,h*.22f))
        drawOval(white, topLeft=Offset(w*.51f,h*.57f), size=Size(w*.28f,h*.22f))
        // Tabby markings.
        for (i in 0..2) {
            val x = w*(.35f + i*.12f)
            drawLine(dark.copy(alpha=.78f), Offset(x,h*.27f), Offset(x + (i-1)*w*.035f,h*.43f), w*.035f)
        }
        drawLine(dark, Offset(w*.22f,h*.48f), Offset(w*.34f,h*.56f), w*.035f)
        drawLine(dark, Offset(w*.78f,h*.48f), Offset(w*.66f,h*.56f), w*.035f)
        // Eyes and nose.
        val eyeY = h*.54f
        drawOval(Color(0xFF20252D), Offset(w*.35f,eyeY), Size(w*.085f,h*.075f))
        drawOval(Color(0xFF20252D), Offset(w*.565f,eyeY), Size(w*.085f,h*.075f))
        drawCircle(Color.White, w*.014f, Offset(w*.38f,h*.56f))
        drawCircle(Color.White, w*.014f, Offset(w*.595f,h*.56f))
        val nose = Path().apply { moveTo(w*.47f,h*.65f); lineTo(w*.53f,h*.65f); lineTo(w*.50f,h*.69f); close() }
        drawPath(nose,pink)
        drawLine(dark,Offset(w*.50f,h*.69f),Offset(w*.50f,h*.73f),w*.012f)
        drawLine(dark,Offset(w*.50f,h*.73f),Offset(w*.46f,h*.75f),w*.012f)
        drawLine(dark,Offset(w*.50f,h*.73f),Offset(w*.54f,h*.75f),w*.012f)
        // Whiskers.
        for (i in 0..1) {
            val y=h*(.68f+i*.055f)
            drawLine(dark.copy(alpha=.55f),Offset(w*.27f,y),Offset(w*.43f,y-.025f*h),w*.008f)
            drawLine(dark.copy(alpha=.55f),Offset(w*.57f,y-.025f*h),Offset(w*.73f,y),w*.008f)
        }
        // Pink collar.
        drawLine(pink,Offset(w*.29f,h*.82f),Offset(w*.71f,h*.82f),w*.055f)
        drawCircle(Color(0xFFFFA4C8),w*.045f,Offset(w*.50f,h*.86f))
        if (mood > 0) drawCircle(Color(0xFFFFD166),w*.035f,Offset(w*.83f,h*.22f))
    }
}


private data class NalaChatMessage(val fromUser:Boolean,val text:String,val typing:Boolean=false)

private fun nalaAnswer(question:String,p:Progression,habits:Int,tasks:Int,goals:Int,sessions:Int,routines:Int,previous:String,prefs:NalaPreferences):String {
 val q=question.lowercase().trim()
 val greeting=listOf("bonjour","salut","coucou","hello","hey","yo").any{q==it || q.startsWith("$it ")}
 val response = when {
  greeting -> prefs.greeting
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
  else -> prefs.customFallback
 }
 return when {
  !prefs.smallTalk && (q in listOf("salut","bonjour","coucou","hello","hey") || q.contains("tu fais quoi") || q.contains("ça va") || q.contains("ca va")) -> "Je suis surtout configurée pour t'aider dans ASCEND. Tu peux me demander de préparer tes tâches, objectifs, habitudes ou projets."
  prefs.tone.contains("motivant",ignoreCase=true) -> response + " On avance étape par étape."
  prefs.tone.contains("formel",ignoreCase=true) -> response.replace("Coucou !","Bonjour.")
  prefs.tone.contains("humour",ignoreCase=true) -> response + " Nala approuve cette petite avancée."
  else -> response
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
 var showDebug by remember { mutableStateOf(false) }
 var showDarkNala by remember { mutableStateOf(false) }
 var showDarkPin by remember { mutableStateOf(false) }
 var darkXp by remember { mutableStateOf("10") }
 var darkCoins by remember { mutableStateOf("5") }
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
   val answer=queuedReply ?: nalaAnswer(messages[index-1].text,progression,doneHabits,openTasks,goals.size,sessions.size,routines.size,lastUserMessage,nalaPrefs)
   queuedReply=null
   if(nalaPrefs.showTyping) {
    var shown=""
    answer.forEach { ch -> shown+=ch;messages[index]=NalaChatMessage(false,shown,true);kotlinx.coroutines.delay(nalaPrefs.responseSpeed.toLong()) }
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
    Text(nalaPrefs.personality+" · "+nalaPrefs.tone,color=AscendTheme.muted,fontSize=10.sp)
   }
   Surface(color=AscendTheme.selected,shape=RoundedCornerShape(20.dp)) {
    Text("Niv. "+(progression.xp/100+1),Modifier.padding(horizontal=11.dp,vertical=7.dp),color=AscendTheme.accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
   }
   IconButton(onClick={showDarkPin=true}) { Icon(Icons.Filled.Lock,"Dark Nala",tint=Color(0xFF9B7BFF)) }
   if(BuildConfig.EXPERIMENTAL_BUILD) IconButton(onClick={showDebug=true}) { Icon(Icons.Filled.Settings,"Mode DEBUG Nala",tint=AscendTheme.muted) }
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
 if(showDebug) NalaDebugDialog(initial=nalaPrefs,onDismiss={showDebug=false},onSave={value->nalaPrefs=value;repo.saveNalaPreferences(value);showDebug=false})
  if(showDarkPin) AscendPinDialog(title="Accès Dark Nala",onDismiss={showDarkPin=false},onVerified={showDarkPin=false;showDarkNala=true})
  if(showDarkNala) AlertDialog(onDismissRequest={showDarkNala=false},containerColor=AscendTheme.surface,title={Text("DARK NALA",color=Color(0xFFB69AFF),fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
    Text("Attribution manuelle de récompenses. Chaque attribution est volontaire et nécessite le PIN.",color=AscendTheme.muted,fontSize=12.sp)
    OutlinedTextField(darkXp,{darkXp=it.filter(Char::isDigit).take(6)},label={Text("XP à attribuer")},singleLine=true)
    OutlinedTextField(darkCoins,{darkCoins=it.filter(Char::isDigit).take(6)},label={Text("Pièces à attribuer")},singleLine=true)
   }
  },confirmButton={TextButton(onClick={
   val xp=(darkXp.toIntOrNull()?:0).coerceIn(0,100000)
   val coins=(darkCoins.toIntOrNull()?:0).coerceIn(0,100000)
   repo.adjustProgression(xp,coins);onProgressionChanged();showDarkNala=false;reply("Dark Nala a attribué $xp XP et $coins pièces à ta progression.",true)
  }){Text("Attribuer",color=Color(0xFFB69AFF))}},dismissButton={TextButton(onClick={showDarkNala=false}){Text("Annuler",color=AscendTheme.muted)}})
  if(showDeleteConfirm) AlertDialog(
  onDismissRequest={showDeleteConfirm=false},
  containerColor=AscendTheme.surface,
  title={Text("Confirmer la suppression ?",color=AscendTheme.text)},
  text={Text("Demande : $deleteTarget. Nala ne supprimera que les éléments dont le nom correspond. Pour vider un module, précise « toutes les tâches », « toutes les habitudes », etc. Cette action ne peut pas être annulée.",color=AscendTheme.muted)},
  confirmButton={TextButton(onClick={
   val target=deleteTarget.orEmpty().lowercase()
   val all=target.contains("tous") || target.contains("toutes") || target.contains("tout ")
   when(deleteType) {
    "habitudes"->{if(all) habits.clear() else habits.removeAll{it.title.lowercase().contains(target)};repo.saveHabits(habits.toList())}
    "tâches"->{if(all) tasks.clear() else tasks.removeAll{it.title.lowercase().contains(target)};repo.saveTasks(tasks.toList())}
    "objectifs et projets"->{if(all) goals.removeAll{it.category=="Projet"} else goals.removeAll{it.title.lowercase().contains(target) && it.category=="Projet"};repo.saveGoals(goals.toList());if(all) tasks.removeAll{it.category=="Projet"} else tasks.removeAll{it.category=="Projet" && it.notes.contains(target,ignoreCase=true)};repo.saveTasks(tasks.toList())}
    "routines"->{if(all) routines.clear() else routines.removeAll{it.title.lowercase().contains(target)};repo.saveRoutines(routines.toList())}
    "événements du planning"->{if(all) plannerEntries.clear() else plannerEntries.removeAll{it.title.lowercase().contains(target)};repo.savePlannerEntries(plannerEntries.toList())}
    "défis"->{if(all) challenges.clear() else challenges.removeAll{it.title.lowercase().contains(target)};repo.saveChallenges(challenges.toList())}
   }
   showDeleteConfirm=false
   reply("C'est fait. Les éléments sélectionnés ont été supprimés du stockage local d'ASCEND.")
  }) { Text("Supprimer",color=AscendTheme.accent) }},
  dismissButton={TextButton(onClick={showDeleteConfirm=false}){Text("Annuler",color=AscendTheme.muted)}}
 )
}

@Composable
private fun NalaTypingDots(modifier:Modifier=Modifier) {
 val t=androidx.compose.animation.core.rememberInfiniteTransition(label="nala_typing")
 val a by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450),androidx.compose.animation.core.RepeatMode.Reverse),label="a")
 val b by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450,delayMillis=150),androidx.compose.animation.core.RepeatMode.Reverse),label="b")
 val c by t.animateFloat(0.25f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(450,delayMillis=300),androidx.compose.animation.core.RepeatMode.Reverse),label="c")
 Row(modifier,horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically) { listOf(a,b,c).forEach { alpha->Box(Modifier.size(7.dp).background(AscendTheme.accent.copy(alpha=alpha),RoundedCornerShape(50))) } }
}
@Composable
private fun NalaDebugDialog(initial:NalaPreferences,onDismiss:()->Unit,onSave:(NalaPreferences)->Unit) {
 var personality by remember(initial){mutableStateOf(initial.personality)}
 var tone by remember(initial){mutableStateOf(initial.tone)}
 var greeting by remember(initial){mutableStateOf(initial.greeting)}
 var fallback by remember(initial){mutableStateOf(initial.customFallback)}
 var speed by remember(initial){mutableFloatStateOf(initial.responseSpeed.toFloat())}
 var typing by remember(initial){mutableStateOf(initial.showTyping)}
 var smallTalk by remember(initial){mutableStateOf(initial.smallTalk)}
 var actions by remember(initial){mutableStateOf(initial.allowActions)}
 AlertDialog(onDismissRequest=onDismiss,containerColor=AscendTheme.surface,title={Text("DEBUG NALA",color=AscendTheme.text,fontWeight=FontWeight.Bold)},text={
  Column(Modifier.fillMaxWidth().heightIn(max=520.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   Text("PERSONNALITÉ",color=AscendTheme.accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
   OutlinedTextField(personality,{personality=it},label={Text("Personnalité")},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(tone,{tone=it},label={Text("Ton de voix")},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(greeting,{greeting=it},label={Text("Salutation")},modifier=Modifier.fillMaxWidth(),minLines=2)
   OutlinedTextField(fallback,{fallback=it},label={Text("Réponse si inconnue")},modifier=Modifier.fillMaxWidth(),minLines=3)
   Text("Vitesse : ${speed.toInt()} ms / caractère",color=AscendTheme.text,fontSize=12.sp)
   Slider(value=speed,onValueChange={speed=it},valueRange=1f..80f)
   Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(typing,{typing=it});Text("Animation d'écriture",color=AscendTheme.text,fontSize=12.sp) }
   Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(smallTalk,{smallTalk=it});Text("Conversations quotidiennes",color=AscendTheme.text,fontSize=12.sp) }
   Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(actions,{actions=it});Text("Autoriser les actions ASCEND",color=AscendTheme.text,fontSize=12.sp) }
  }
 },confirmButton={TextButton(onClick={onSave(NalaPreferences(personality,tone,greeting,speed.toInt(),typing,smallTalk,actions,fallback))}){Text("Enregistrer",color=AscendTheme.accent)}},dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=AscendTheme.muted)}})
}

@Composable
private fun AscendPinDialog(title:String,onDismiss:()->Unit,onVerified:()->Unit) {
 var pin by remember { mutableStateOf("") }
 var error by remember { mutableStateOf(false) }
 AlertDialog(onDismissRequest=onDismiss,containerColor=AscendTheme.surface,title={Text(title,color=AscendTheme.text)},text={
  Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text("Saisis le code PIN pour continuer.",color=AscendTheme.muted,fontSize=12.sp)
   OutlinedTextField(value=pin,onValueChange={pin=it.filter(Char::isDigit).take(4);error=false},singleLine=true,label={Text("Code PIN")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.NumberPassword),modifier=Modifier.fillMaxWidth())
   if(error) Text("Code PIN incorrect.",color=Color(0xFFFF737B),fontSize=11.sp)
  }
 },confirmButton={TextButton(onClick={if(pin=="0788")onVerified() else error=true}){Text("Déverrouiller",color=AscendTheme.accent)}},dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=AscendTheme.muted)}})
}
