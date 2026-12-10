package com.ascend.app

import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val Night get() = AscendTheme.background
private val Panel get() = AscendTheme.surface
private object AscendAccent { var color by mutableStateOf(AscendTheme.accent) }
private val Blue: Color get() = AscendAccent.color
private val Muted get() = AscendTheme.muted
private val White get() = AscendTheme.text
private val Line get() = AscendTheme.outline

private fun menuHint(index:Int):String = when(index) { 0->"Ton point de départ";1->"Bouge et renforce-toi";2->"Construis tes habitudes";3->"Une étape à la fois";4->"Garde le cap";5->"Ancre tes routines";6->"Organise tes journées";7->"Ton évolution";8->"Mesure tes progrès";9->"Relève des défis";10->"Personnalise ton espace";11->"Comprends ASCEND";12->"Ton compagnon";else->"Récompenses et style" }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveMode()
        setContent { AscendApp(LocalRepository(applicationContext)) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }

    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

@Composable
private fun AscendApp(repo: LocalRepository) {
    var loading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        repeat(100) { index -> delay(50); loadProgress = (index + 1) / 100f }
        loading = false
    }
    var showNalaIntroduction by remember { mutableStateOf(repo.shouldShowNalaIntroduction()) }
    var onboarding by remember { mutableStateOf(repo.shouldShowFirstLaunch()) }
    if (loading) AscendLoadingScreen(loadProgress)
    else if (showNalaIntroduction) NalaWelcomeScreen(
        onBegin = { repo.completeNalaIntroduction(); showNalaIntroduction = false }
    )
    else if (onboarding) FirstLaunchSetup(
        initialProfile=repo.profile(),
        onComplete={ profile,theme -> repo.saveProfile(profile);repo.saveThemeName(theme);repo.completeFirstLaunch();onboarding=false }
    )
    else AscendAppContent(repo)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AscendAppContent(repo: LocalRepository) {
    var tab by remember { mutableIntStateOf(0) }
    var lastSoundTab by remember { mutableIntStateOf(0) }
    LaunchedEffect(tab) { if(tab!=lastSoundTab) AscendAudio.navigation(repo.appPreferences().soundEffects); lastSoundTab=tab }
    var progression by remember { mutableStateOf(repo.progression()) }
    var rewards by remember { mutableStateOf(repo.rewards()) }
    var profile by remember { mutableStateOf(repo.profile()) }
    var homeWidgets by remember { mutableStateOf(repo.homeWidgets()) }
    SideEffect {
        AscendTheme.apply(repo.themeName())
        AscendAccent.color = AscendTheme.accent
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    fun grant(key: String, xp: Int, coins: Int) {
        if (repo.awardOnce(key, xp, coins)) progression = repo.progression()
    }
    val habits = remember { mutableStateListOf<Habit>().apply { addAll(repo.habits()) } }
    val tasks = remember { mutableStateListOf<TaskItem>().apply { addAll(repo.tasks()) } }
    val goals = remember { mutableStateListOf<Goal>().apply { addAll(repo.goals()) } }
    val sessions = remember { mutableStateListOf<SportSession>().apply { addAll(repo.sportSessions()) } }
    val routines = remember { mutableStateListOf<Routine>().apply { addAll(repo.routines()) } }
    val plannerEntries = remember { mutableStateListOf<PlannerEntry>().apply { addAll(repo.plannerEntries()) } }
    val challengeItems = remember { mutableStateListOf<Challenge>().apply { addAll(repo.challenges()) } }

    val menuItems = buildList {
        add(0 to ("Accueil" to Icons.Filled.Home))
        add(1 to ("Sport" to Icons.Filled.FitnessCenter))
        add(2 to ("Habitudes" to Icons.Filled.Repeat))
        add(3 to ("Tâches" to Icons.Filled.CheckCircle))
        add(4 to ("Objectifs" to Icons.Filled.Flag))
        add(5 to ("Routines" to Icons.Filled.EventAvailable))
        add(6 to ("Planning" to Icons.Filled.CalendarMonth))
        add(7 to ("Profil" to Icons.Filled.AccountCircle))
        add(8 to ("Statistiques" to Icons.Filled.Insights))
        add(9 to ("Défis" to Icons.Filled.EmojiEvents))
        add(10 to ("Paramètres" to Icons.Filled.Tune))
        add(11 to ("Guide complet" to Icons.Filled.School))
        add(12 to ("Nala" to Icons.Filled.Pets))
        add(13 to ("Boutique" to Icons.Filled.ShoppingCart))
    }
    val currentTitle = menuItems.firstOrNull { it.first == tab }?.second?.first ?: "ASCEND"

    MaterialTheme(colorScheme = darkColorScheme(primary=Blue, background=Night, surface=Panel, onSurface=White)) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            scrimColor = Color.Black.copy(alpha = 0.72f),
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(292.dp),
                    drawerContainerColor = Color(0xFF090F18),
                    drawerContentColor = White,
                    drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
                ) {
                    Column(Modifier.fillMaxHeight().padding(horizontal = 14.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                                AscendBrandMark(38.dp)
                                Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                    Text("ASCEND",color=White,fontSize=21.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp)
                                    Text("ESPACE PERSONNEL",color=Muted,fontSize=9.sp,letterSpacing=1.5.sp)
                                }
                            }
                            IconButton(onClick={scope.launch { drawerState.close() }}) { Icon(Icons.Filled.Close,"Fermer le menu",tint=Muted) }
                        }
                        Card(
                            modifier=Modifier.fillMaxWidth().clickable { tab=7;scope.launch { drawerState.close() } },
                            colors=CardDefaults.cardColors(containerColor=Color(0xFF111D2D)),
                            shape=RoundedCornerShape(20.dp),
                            border=androidx.compose.foundation.BorderStroke(1.dp,Line)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).background(Color(0xFF1B3557),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) {
                                    Text(profile.displayName.firstOrNull()?.uppercase() ?: "A",color=Blue,fontSize=20.sp,fontWeight=FontWeight.Bold)
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(profile.displayName,color=White,fontWeight=FontWeight.SemiBold,fontSize=13.sp,maxLines=1)
                                    Text("Niveau ${progression.xp/100+1}  ·  ${progression.coins} pièces",color=Muted,fontSize=10.sp)
                                }
                                Icon(Icons.Filled.ChevronRight,null,tint=Muted)
                            }
                        }
                        Text("MENU PRINCIPAL",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp,modifier=Modifier.padding(start=8.dp,top=3.dp))
                        LazyColumn(modifier=Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp),contentPadding=PaddingValues(bottom=8.dp)) {
                            items(menuItems,key={it.first}) { (index,item) ->
                                NavigationDrawerItem(
                                    label={Column(verticalArrangement=Arrangement.spacedBy(1.dp)) { Text(item.first,fontSize=12.sp,fontWeight=if(tab==index) FontWeight.SemiBold else FontWeight.Medium); Text(menuHint(index),fontSize=9.sp,color=if(tab==index) Color(0xFFB7D2FF) else Muted,maxLines=1) }},
                                    selected=tab==index,
                                    onClick={tab=index;scope.launch { drawerState.close() }},
                                    icon={Icon(item.second,contentDescription=null,modifier=Modifier.size(21.dp))},
                                    colors=NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor=AscendTheme.selected,selectedIconColor=Blue,selectedTextColor=White,
                                        unselectedIconColor=Muted,unselectedTextColor=Muted
                                    ),
                                    shape=RoundedCornerShape(14.dp),
                                    modifier=Modifier.fillMaxWidth().height(57.dp)
                                )
                            }
                        }
                        HorizontalDivider(color=Line)
                        Row(Modifier.fillMaxWidth().padding(horizontal=7.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security,null,tint=Blue,modifier=Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("100 % local · hors ligne",color=Muted,fontSize=10.sp,modifier=Modifier.weight(1f))
                            Text("V1 STABLE",color=Blue,fontSize=9.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = Night,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(currentTitle, color=White, fontSize=18.sp, fontWeight=FontWeight.SemiBold)
                                Text("ASCEND  •  Construis ta constance", color=Muted, fontSize=10.sp)
                            }
                        },
                        navigationIcon = {
                            Surface(modifier=Modifier.padding(start=8.dp),color=Color(0xFF13233A),shape=RoundedCornerShape(14.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
                                IconButton(onClick={
                                    scope.launch { if(drawerState.isOpen) drawerState.close() else drawerState.open() }
                                },modifier=Modifier.size(44.dp)) {
                                    Icon(if(drawerState.isOpen) Icons.Filled.Close else Icons.Filled.Menu,"Ouvrir ou fermer le menu",tint=Blue)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor=Night, titleContentColor=White)
                    )
                }
            ) { pad ->
                Box(Modifier.fillMaxSize()) {
                    when(tab) {
                        0 -> Home(Modifier.padding(pad), habits, tasks, goals, sessions, repo, progression, homeWidgets) { tab = it }
                        1 -> SportPage(Modifier.padding(pad), sessions, repo, rewards, ::grant)
                        2 -> HabitsPage(Modifier.padding(pad), habits, repo, rewards, ::grant)
                        3 -> TasksPage(Modifier.padding(pad), tasks, repo, rewards, ::grant)
                        4 -> GoalsPage(Modifier.padding(pad), goals, repo, rewards, ::grant)
                        5 -> RoutinePage(Modifier.padding(pad), routines, repo, rewards) { key, xp, coins -> grant(key, xp, coins); progression = repo.progression() }
                        6 -> PlannerPage(Modifier.padding(pad), plannerEntries, repo)
                        7 -> ProfilePage(Modifier.padding(pad), profile, { profile = it; repo.saveProfile(it) }, progression, habits, tasks, goals, sessions, repo)
                        8 -> StatsPage(Modifier.padding(pad), habits, tasks, goals, sessions, routines, plannerEntries, progression, profile.dailyTarget)
                        9 -> ChallengesPage(Modifier.padding(pad), challengeItems, repo) { key, xp, coins -> grant(key, xp, coins); progression = repo.progression() }
                        10 -> SettingsPage(Modifier.padding(pad), repo, { AscendAccent.color = it }, { homeWidgets = it })
                        11 -> GuidePage(Modifier.padding(pad)) { destination -> tab = destination }
                        12 -> NalaPage(Modifier.padding(pad), progression, habits, tasks, goals, sessions, routines, plannerEntries, challengeItems, repo) { progression = repo.progression() }
                        else -> ShopPage(Modifier.padding(pad), repo, progression, { progression = repo.progression() })
                    }
                    if(tab != 12 && repo.appPreferences().floatingNalaEnabled) NalaFloatingCompanion(
                        currentTab=tab,
                        repo=repo,
                        onOpenChat={ tab=12 },
                        onRewardChanged={ progression=repo.progression() }
                    )
                }
            }
        }
    }
}

@Composable
private fun Home(modifier: Modifier, habits: List<Habit>, tasks: List<TaskItem>, goals: List<Goal>, sessions: List<SportSession>, repo: LocalRepository, progression: Progression, widgets: Set<String>, navigate: (Int)->Unit) {
    val today = repo.today()
    val doneHabits = habits.count { it.completedOn == today }
    val pendingTasks = tasks.count { !it.done }
    val doneTasks = tasks.count { it.done }
    val discipline = disciplineIndex(habits,tasks,goals,sessions,today)
    val todayLabel = runCatching { java.time.LocalDate.parse(today).format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM",Locale.FRENCH)) }.getOrDefault(today)
    LazyColumn(
        modifier.fillMaxSize().background(Night),
        contentPadding=PaddingValues(start=18.dp,end=18.dp,top=18.dp,bottom=30.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text(todayLabel.replaceFirstChar { it.uppercase() },color=Muted,fontSize=11.sp)
                    Text("Bonjour, ${repo.profile().displayName.ifBlank { "ASCENDER" }}",color=White,fontSize=24.sp,fontWeight=FontWeight.Bold)
                    Text("Prends le temps d'avancer, une action après l'autre.",color=Muted,fontSize=12.sp)
                }
                Surface(color=Color(0xFF10294A),shape=RoundedCornerShape(16.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
                    AscendBrandMark(42.dp,Modifier.padding(10.dp))
                }
            }
        }
        if("summary" in widgets) item {
            Card(
                colors=CardDefaults.cardColors(containerColor=AscendTheme.hero),
                shape=RoundedCornerShape(26.dp),
                border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF28558A))
            ) {
                Column(Modifier.fillMaxWidth().padding(19.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text("TA PROGRESSION",color=Color(0xFF91BFFF),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
                            Text("Niveau ${progression.xp/100+1}",color=White,fontSize=26.sp,fontWeight=FontWeight.Bold)
                            Text("${progression.xp} XP cumulés",color=Muted,fontSize=11.sp)
                        }
                        Box(Modifier.size(76.dp).background(Color(0xFF1D4B80),RoundedCornerShape(24.dp)),contentAlignment=Alignment.Center) {
                            Text("$discipline",color=White,fontSize=26.sp,fontWeight=FontWeight.Bold)
                            Text(" /100",color=Color(0xFFB8D4FF),fontSize=8.sp,modifier=Modifier.padding(top=39.dp))
                        }
                    }
                    LinearProgressIndicator(progress={(progression.xp%100)/100f},modifier=Modifier.fillMaxWidth().height(7.dp),color=Color(0xFF6AA6FF),trackColor=Color(0xFF294463))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("${progression.xp%100} / 100 XP vers le prochain niveau",color=Color(0xFFB8CBE3),fontSize=10.sp,modifier=Modifier.weight(1f))
                        Text("◆ ${progression.coins}",color=Color(0xFF9CC5FF),fontWeight=FontWeight.Bold,fontSize=12.sp)
                    }
                }
            }
        }
        if("tasks" in widgets) item {
            Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                HomeMetric(" $doneHabits / ${habits.size}","Habitudes",Icons.Filled.Repeat,Modifier.weight(1f))
                HomeMetric("$pendingTasks","Tâches restantes",Icons.Filled.CheckCircle,Modifier.weight(1f))
                HomeMetric("${sessions.size}","Séances",Icons.Filled.FitnessCenter,Modifier.weight(1f))
            }
        }
        if("habits" in widgets) item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                HomeSectionTitle("Tes habitudes","Voir tout",onClick={navigate(2)})
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(horizontal=15.dp,vertical=7.dp)) {
                        if(habits.isEmpty()) Empty("Aucune habitude","Ajoute une habitude pour commencer ton suivi.")
                        else habits.take(4).forEach { h ->
                            Row(Modifier.fillMaxWidth().padding(vertical=11.dp),verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(34.dp).background(Color(0xFF142D4D),RoundedCornerShape(11.dp)),contentAlignment=Alignment.Center) {
                                    Icon(Icons.Filled.Repeat,null,tint=Blue,modifier=Modifier.size(17.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(h.title,color=White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
                                    Text(if(h.completedOn==today) "Validée aujourd'hui" else "À réaliser aujourd'hui",color=Muted,fontSize=10.sp)
                                }
                                Icon(if(h.completedOn==today) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,null,tint=if(h.completedOn==today) Blue else Muted)
                            }
                            if(h.id!=habits.take(4).lastOrNull()?.id) HorizontalDivider(color=Line.copy(alpha=0.65f))
                        }
                    }
                }
            }
        }
        if("goals" in widgets) item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                HomeSectionTitle("Objectifs en cours","Explorer",onClick={navigate(4)})
                if(goals.isEmpty()) Empty("Aucun objectif","Définis un cap et suis tes étapes.")
                else goals.take(3).forEach { goal ->
                    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text(goal.title,color=White,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
                                Text("${(goal.progress.toFloat()/goal.target.coerceAtLeast(1)*100).toInt().coerceIn(0,100)}%",color=Blue,fontSize=12.sp,fontWeight=FontWeight.Bold)
                            }
                            LinearProgressIndicator(progress={(goal.progress.toFloat()/goal.target.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(6.dp),color=Blue,trackColor=Line)
                            Text("${goal.progress} / ${goal.target} étapes",color=Muted,fontSize=10.sp)
                        }
                    }
                }
            }
        }
        if("shortcuts" in widgets) item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("ACCÈS RAPIDE",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    listOf(1 to ("Sport" to Icons.Filled.FitnessCenter),2 to ("Habitudes" to Icons.Filled.Repeat),3 to ("Tâches" to Icons.Filled.CheckCircle),6 to ("Planning" to Icons.Filled.CalendarMonth)).forEach { (target,item) ->
                        Surface(onClick={navigate(target)},modifier=Modifier.weight(1f),color=Panel,shape=RoundedCornerShape(15.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
                            Column(Modifier.padding(vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                Icon(item.second,null,tint=Blue,modifier=Modifier.size(20.dp))
                                Text(item.first,color=White,fontSize=9.sp,fontWeight=FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        if("tasks" in widgets) item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                HomeSectionTitle("Priorités","Gérer",onClick={navigate(3)})
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(horizontal=15.dp,vertical=7.dp)) {
                        if(tasks.isEmpty()) Empty("Aucune tâche","Tu peux ajouter une tâche depuis cette rubrique.")
                        else tasks.filter { !it.done }.take(4).forEach { task ->
                            Row(Modifier.fillMaxWidth().padding(vertical=11.dp),verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Filled.RadioButtonUnchecked,null,tint=Blue)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(task.title,color=White,fontSize=12.sp,fontWeight=FontWeight.Medium)
                                    Text("À faire",color=Muted,fontSize=10.sp)
                                }
                                Icon(Icons.Filled.ChevronRight,null,tint=Muted)
                            }
                        }
                        if(doneTasks>0) Text("$doneTasks tâche(s) déjà terminée(s)",color=Muted,fontSize=10.sp,modifier=Modifier.padding(vertical=7.dp))
                    }
                }
            }
        }
        item { Text("Tes données restent sur cet appareil. ASCEND fonctionne hors ligne.",color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=4.dp)) }
    }
}

@Composable
private fun HomeMetric(value:String,label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(17.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
        Column(Modifier.fillMaxWidth().padding(11.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
            Icon(icon,null,tint=Blue,modifier=Modifier.size(17.dp))
            Text(value,color=White,fontSize=17.sp,fontWeight=FontWeight.Bold)
            Text(label,color=Muted,fontSize=9.sp,maxLines=1)
        }
    }
}

@Composable
private fun HomeSectionTitle(title:String,action:String,onClick:()->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Text(title,color=White,fontSize=17.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
        TextButton(onClick=onClick) { Text("$action  →",color=Blue,fontSize=10.sp) }
    }
}

@Composable
private fun HabitsPage(modifier: Modifier, list: MutableList<Habit>, repo: LocalRepository, rewards: RewardSettings, grant: (String,Int,Int)->Unit) {
    var add by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes habitudes","Répète les actions qui comptent.") { add=true }
        if(list.isEmpty()) Empty("Aucune habitude","Ajoute une habitude simple à répéter chaque jour.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(list.toList(),key={it.id}) { h ->
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(h.completedOn==repo.today(),{ checked ->
                            val i=list.indexOfFirst{it.id==h.id}; if(i>=0) list[i]=h.copy(completedOn=if(checked) repo.today() else "", completionDates=if(checked) (h.completionDates+repo.today()).distinct() else h.completionDates-repo.today())
                            repo.saveHabits(list.toList())
                            if(checked) grant("habit:${h.id}:${repo.today()}", rewards.habitXp, rewards.habitCoins)
                        })
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text(h.title,color=White)
                            if(h.description.isNotBlank()) Text(h.description,color=Muted,fontSize=10.sp)
                            Text("${h.category} · ${h.frequency} · ${h.target} ${h.unit} · ${h.difficulty}",color=Blue,fontSize=10.sp)
                            if(h.reminder.isNotBlank()) Text("Rappel : ${h.reminder}",color=Muted,fontSize=10.sp)
                            val recent=(0..6).map { java.time.LocalDate.now().minusDays(it.toLong()).toString() }
                            Text("Série : ${habitStreak(h)} j  ·  7 derniers jours : ${h.completionDates.count { it in recent }}/7",color=Muted,fontSize=10.sp)
                        }
                        IconButton(onClick={list.removeAll{it.id==h.id};repo.saveHabits(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted) }
                    }
                }
            }
        }
    }
    if(add) HabitDetailsDialog(onDismiss={add=false}) { title,description,category,frequency,target,unit,reminder,difficulty,notes -> list.add(Habit(repo.nextId(),title,description=description,category=category,frequency=frequency,target=target,unit=unit,reminder=reminder,difficulty=difficulty,notes=notes));repo.saveHabits(list.toList());add=false }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasksPage(modifier: Modifier, list: MutableList<TaskItem>, repo: LocalRepository, rewards: RewardSettings, grant: (String,Int,Int)->Unit) {
    var add by remember { mutableStateOf(false) }; var editing by remember { mutableStateOf<TaskItem?>(null) }
    var query by remember { mutableStateOf("") }; var filter by remember { mutableStateOf("À faire") }
    var category by remember { mutableStateOf("Toutes") }; var sort by remember { mutableStateOf("Échéance") }
    val categories=repo.categories().map { it.name }; val today=repo.today()
    val visible=list.filter { t -> val matches=when(filter) { "À faire"->!t.done&&!t.archived; "Terminées"->t.done&&!t.archived; "En retard"->!t.done&&!t.archived&&t.dueDate.isNotBlank()&&t.dueDate<today; "Archivées"->t.archived; else->!t.archived }; matches&&(category=="Toutes"||t.category==category)&&(query.isBlank()||t.title.contains(query,true)||t.description.contains(query,true)||t.notes.contains(query,true)) }.let { values -> when(sort) { "Priorité"->values.sortedBy{when(it.priority){"Urgente"->0;"Haute"->1;"Normale"->2;else->3}}; "Création"->values.sortedByDescending{it.id}; else->values.sortedWith(compareBy<TaskItem>{if(it.dueDate.isBlank())"9999-99-99" else it.dueDate}.thenBy{it.dueTime}) } }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes tâches","Un espace complet pour organiser tes actions.") { add=true }
        OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Rechercher une tâche")},colors=fieldColors())
        Spacer(Modifier.height(8.dp))
        FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp),verticalArrangement=Arrangement.spacedBy(7.dp),maxItemsInEachRow=3) { listOf("À faire","Toutes","Terminées","En retard","Archivées").forEach { v -> FilterChip(selected=filter==v,onClick={filter=v},label={Text(v,fontSize=11.sp,maxLines=1)}) } }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            var catMenu by remember { mutableStateOf(false) }; var sortMenu by remember { mutableStateOf(false) }
            Box(Modifier.weight(1f)) { OutlinedButton(onClick={catMenu=true},modifier=Modifier.fillMaxWidth()){Text(category,modifier=Modifier.weight(1f),maxLines=1);Text("⌄")};DropdownMenu(expanded=catMenu,onDismissRequest={catMenu=false}){(listOf("Toutes")+categories).forEach{DropdownMenuItem(text={Text(it)},onClick={category=it;catMenu=false})}} }
            Box(Modifier.weight(1f)) { OutlinedButton(onClick={sortMenu=true},modifier=Modifier.fillMaxWidth()){Text("Tri : $sort",modifier=Modifier.weight(1f),maxLines=1);Text("⌄")};DropdownMenu(expanded=sortMenu,onDismissRequest={sortMenu=false}){listOf("Échéance","Priorité","Création").forEach{DropdownMenuItem(text={Text(it)},onClick={sort=it;sortMenu=false})}} }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) { Stat("${list.count{!it.done&&!it.archived}}","À faire",Modifier.weight(1f));Stat("${list.count{it.done&&!it.archived}}","Terminées",Modifier.weight(1f));Stat("${list.count{!it.done&&!it.archived&&it.dueDate.isNotBlank()&&it.dueDate<today}}","En retard",Modifier.weight(1f)) }
        Spacer(Modifier.height(8.dp))
        if(visible.isEmpty()) Empty("Aucune tâche ici","Modifie les filtres ou ajoute une nouvelle tâche.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=24.dp)) {
            items(visible,key={it.id}) { t -> Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(11.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(checked=t.done,onCheckedChange={v->val i=list.indexOfFirst{it.id==t.id};if(i>=0)list[i]=t.copy(done=v);repo.saveTasks(list.toList());if(v)grant("task:${t.id}",rewards.taskXp,rewards.taskCoins)})
                        Column(Modifier.weight(1f)){Text(t.title,color=if(t.done)Muted else White,fontWeight=FontWeight.SemiBold);Text("${t.category} · ${t.priority}"+if(t.dueDate.isNotBlank())" · ${t.dueDate}" else "",color=Blue,fontSize=10.sp)}
                        IconButton(onClick={editing=t}){Icon(Icons.Filled.Edit,"Modifier",tint=Blue)}
                        IconButton(onClick={val i=list.indexOfFirst{it.id==t.id};if(i>=0)list[i]=t.copy(archived=!t.archived);repo.saveTasks(list.toList())}){Icon(Icons.Filled.Archive,"Archiver / restaurer",tint=Muted)}
                        IconButton(onClick={list.removeAll{it.id==t.id};repo.saveTasks(list.toList())}){Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted)}
                    }
                    if(t.description.isNotBlank())Text(t.description,color=Muted,fontSize=11.sp)
                    if(t.dueTime.isNotBlank()||t.estimatedMinutes>0||t.repeatRule!="Aucune")Text(listOfNotNull(t.dueTime.takeIf{it.isNotBlank()},t.estimatedMinutes.takeIf{it>0}?.let{"${it} min"},t.repeatRule.takeIf{it!="Aucune"}).joinToString(" · "),color=Muted,fontSize=10.sp)
                    if(t.subtasks.isNotEmpty())Text("Sous-tâches : ${t.subtasks.joinToString(" · ")}",color=Muted,fontSize=10.sp)
                    if(t.notes.isNotBlank())Text(t.notes,color=Muted,fontSize=10.sp)
                }
            } }
        }
    }
    if(add) TaskEditorDialog(onDismiss={add=false},categories=categories,onSave={title,description,cat,priority,date,time,minutes,notes,repeat,subtasks->list.add(TaskItem(repo.nextId(),title,description=description,category=cat,priority=priority,dueDate=date,dueTime=time,estimatedMinutes=minutes,notes=notes,repeatRule=repeat,subtasks=subtasks));repo.saveTasks(list.toList());add=false})
    editing?.let { t->TaskEditorDialog(initial=t,onDismiss={editing=null},categories=categories,onSave={title,description,cat,priority,date,time,minutes,notes,repeat,subtasks->val i=list.indexOfFirst{it.id==t.id};if(i>=0)list[i]=t.copy(title=title,description=description,category=cat,priority=priority,dueDate=date,dueTime=time,estimatedMinutes=minutes,notes=notes,repeatRule=repeat,subtasks=subtasks);repo.saveTasks(list.toList());editing=null}) }
}

@Composable
private fun GoalsPage(modifier: Modifier, list: MutableList<Goal>, repo: LocalRepository, rewards: RewardSettings, grant: (String,Int,Int)->Unit) {
    var add by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Header("Mes objectifs","Découpe tes ambitions en étapes.") { add=true }
        if(list.isEmpty()) Empty("Aucun objectif défini","Choisis un objectif concret et mesure tes progrès.")
        else LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
            items(list.toList(),key={it.id}) { g ->
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(g.title,color=White,fontWeight=FontWeight.SemiBold);Text("${g.category} · ${g.target} ${g.unit}",color=Blue,fontSize=10.sp) }
                            IconButton(onClick={list.removeAll{it.id==g.id};repo.saveGoals(list.toList())}) { Icon(Icons.Filled.DeleteOutline,"Supprimer",tint=Muted) }
                        }
                        LinearProgressIndicator(progress={(g.progress.toFloat()/g.target.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=Blue,trackColor=Line)
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text(g.progress.toString()+" / "+g.target+" "+g.unit,color=Muted,fontSize=12.sp,modifier=Modifier.weight(1f))
                            TextButton(enabled=g.progress<g.target,onClick={
                                val i=list.indexOfFirst{it.id==g.id};if(i>=0)list[i]=g.copy(progress=g.progress+1)
                                repo.saveGoals(list.toList())
                                grant("goal:${g.id}:${g.progress+1}", rewards.goalXp, rewards.goalCoins)
                            }) { Text("+1 étape",color=Blue) }
                        }
                        if(g.description.isNotBlank()) Text(g.description,color=Muted,fontSize=11.sp)
                        if(g.motivation.isNotBlank()) Text("Motivation : "+g.motivation,color=Muted,fontSize=10.sp)
                        if(g.dueDate.isNotBlank()) Text("Échéance : "+g.dueDate,color=Muted,fontSize=11.sp)
                    }
                }
            }
        }
    }
    if(add) GoalDetailsDialog({add=false}) { title,description,category,target,unit,start,due,motivation -> list.add(Goal(repo.nextId(),title,target,0,due,description,category,unit,start,motivation));repo.saveGoals(list.toList());add=false }
}


@Composable
private fun RoutinePage(
    modifier: Modifier,
    routines: MutableList<Routine>,
    repo: LocalRepository,
    rewards: RewardSettings,
    grant: (String, Int, Int) -> Unit
) {
    var add by remember { mutableStateOf(false) }
    val todayBit = 1 shl (java.time.LocalDate.now().dayOfWeek.value - 1)
    val todayNames = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    val todayName = todayNames[java.time.LocalDate.now().dayOfWeek.value - 1]
    val todayRoutines = routines.filter { (it.daysMask and todayBit) != 0 }
    val completed = todayRoutines.count { it.completedOn == repo.today() }

    Column(modifier.fillMaxSize().background(Night).padding(horizontal=20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top=26.dp,bottom=18.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MES ROUTINES",color=Blue,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.6.sp)
                Text("Organise ta semaine.",color=White,fontSize=25.sp,fontWeight=FontWeight.Bold)
                Text("$todayName · $completed / ${todayRoutines.size} terminée(s)",color=Muted,fontSize=12.sp)
            }
            FilledTonalIconButton(onClick={add=true}) { Icon(Icons.Filled.Add,"Créer une routine",tint=Blue) }
        }
        Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("PROGRESSION DU JOUR",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
                LinearProgressIndicator(
                    progress={if(todayRoutines.isEmpty()) 0f else completed.toFloat()/todayRoutines.size},
                    modifier=Modifier.fillMaxWidth(),color=Blue,trackColor=Line
                )
                Text(if(todayRoutines.isEmpty()) "Aucune routine prévue aujourd'hui" else "$completed sur ${todayRoutines.size} routines validées",color=White,fontSize=13.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("À FAIRE AUJOURD'HUI",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp)
        if(todayRoutines.isEmpty()) {
            Empty("Aucune routine prévue","Crée une routine et choisis les jours où tu souhaites la répéter.")
        } else {
            LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=18.dp)) {
                items(todayRoutines,key={it.id}) { routine ->
                    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(17.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Checkbox(
                                checked=routine.completedOn==repo.today(),
                                onCheckedChange={ checked ->
                                    val i=routines.indexOfFirst{it.id==routine.id}
                                    if(i>=0) {
                                        routines[i]=routine.copy(completedOn=if(checked) repo.today() else "")
                                        repo.saveRoutines(routines.toList())
                                        if(checked) grant("routine:${routine.id}:${repo.today()}",8,2)
                                    }
                                }
                            )
                            Column(Modifier.weight(1f)) {
                                Text(routine.title,color=if(routine.completedOn==repo.today()) Muted else White,fontWeight=FontWeight.SemiBold)
                                Text("${routine.category} · ${routine.time.ifBlank { "Horaire libre" }} · ${routine.durationMinutes} min",color=Blue,fontSize=10.sp)
                                if(routine.description.isNotBlank()) Text(routine.description,color=Muted,fontSize=10.sp)
                            }
                            IconButton(onClick={routines.removeAll{it.id==routine.id};repo.saveRoutines(routines.toList())}) {
                                Icon(Icons.Filled.DeleteOutline,"Supprimer la routine",tint=Muted)
                            }
                        }
                    }
                }
            }
        }
        Text("Récompense : 8 XP et 2 pièces par routine validée chaque jour.",color=Muted,fontSize=10.sp)
    }
    if(add) RoutineDetailsDialog(onDismiss={add=false},onSave={title,mask,description,category,time,duration -> routines.add(Routine(repo.nextId(),title,mask,description=description,category=category,time=time,durationMinutes=duration));repo.saveRoutines(routines.toList());add=false})
}

@Composable
private fun RoutineDialog(onDismiss:()->Unit,onSave:(String,Int)->Unit) {
    val days=listOf("Lun","Mar","Mer","Jeu","Ven","Sam","Dim")
    var title by remember { mutableStateOf("") }
    var mask by remember { mutableIntStateOf(127) }
    AlertDialog(
        onDismissRequest=onDismiss,
        containerColor=Panel,
        title={Text("Nouvelle routine",color=White)},
        text={
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value=title,onValueChange={title=it},singleLine=true,
                    label={Text("Nom de la routine")},placeholder={Text("Ex. Lire 15 minutes")},
                    colors=fieldColors(),modifier=Modifier.fillMaxWidth()
                )
                Text("Jours de répétition",color=Muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
                days.forEachIndexed { index, day ->
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(checked=(mask and (1 shl index))!=0,onCheckedChange={checked ->
                            mask=if(checked) mask or (1 shl index) else mask and (1 shl index).inv()
                        })
                        Text(day,color=White)
                    }
                }
            }
        },
        confirmButton={TextButton(enabled=title.isNotBlank() && mask!=0,onClick={onSave(title.trim(),mask)}){Text("Créer",color=Blue)}},
        dismissButton={TextButton(onClick=onDismiss){Text("Annuler",color=Muted)}}
    )
}

@Composable
private fun Header(title:String,subtitle:String,onAdd:()->Unit) {
    Column(Modifier.fillMaxWidth().padding(top=22.dp,bottom=14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("ASCEND  /  ESPACE PERSONNEL",color=Blue,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
                Text(title,color=White,fontSize=27.sp,fontWeight=FontWeight.Bold)
                Text(subtitle,color=Muted,fontSize=12.sp)
            }
            Surface(color=Color(0xFF142B49),shape=RoundedCornerShape(16.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
                IconButton(onClick=onAdd,modifier=Modifier.size(48.dp)) { Icon(Icons.Filled.Add,"Ajouter",tint=Blue) }
            }
        }
        HorizontalDivider(color=Line.copy(alpha=0.7f))
    }
}
@Composable
private fun Empty(title:String,message:String) {
    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(21.dp),modifier=Modifier.fillMaxWidth(),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
        Column(Modifier.fillMaxWidth().padding(22.dp),horizontalAlignment=Alignment.Start,verticalArrangement=Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(43.dp).background(Color(0xFF142B49),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center) { Icon(Icons.Filled.AutoAwesome,null,tint=Blue) }
            Text(title,color=White,fontWeight=FontWeight.Bold,fontSize=15.sp)
            Text(message,color=Muted,fontSize=12.sp,lineHeight=18.sp)
        }
    }
}
@Composable
private fun Stat(value:String,label:String,modifier:Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Line)) {
        Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(value,color=White,fontSize=21.sp,fontWeight=FontWeight.Bold)
            Text(label,color=Muted,fontSize=10.sp)
        }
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
private fun SportPage(modifier: Modifier, sessions: MutableList<SportSession>, repo: LocalRepository, rewards: RewardSettings, grant: (String,Int,Int)->Unit) {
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
    var intensity by remember { mutableStateOf("Modérée") }
    var location by remember { mutableStateOf("") }
    var sessionNotes by remember { mutableStateOf("") }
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
                    Text("Intensité de la séance",color=Muted,fontSize=11.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) { listOf("Légère","Modérée","Élevée").forEach { level -> FilterChip(selected=intensity==level,onClick={intensity=level},label={Text(level,fontSize=10.sp)}) } }
                    OutlinedTextField(location,{location=it.take(80)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Lieu (facultatif)")},colors=fieldColors())
                    OutlinedTextField(sessionNotes,{sessionNotes=it.take(300)},modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=3,label={Text("Notes : sensations, séries, distance…")},colors=fieldColors())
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
                            sessions.add(0,SportSession(repo.nextId(),selected.name,elapsed,estimatedCalories,repo.today(),intensity,location.trim(),sessionNotes.trim(),weight))
                            repo.saveSportSessions(sessions.toList())
                            val minutes = (elapsed / 60).coerceAtLeast(1)
                            grant("sport:${sessions.first().id}", minutes * rewards.sportXpPerMinute, (minutes / 10) * rewards.sportCoinsPerTenMinutes)
                        }
                        elapsed=0;sessionNotes="";location="";intensity="Modérée"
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
                        Text("~"+s.calories+" kcal · ${s.intensity}",color=Blue,fontSize=11.sp)
                        if(s.location.isNotBlank()) Text("Lieu : ${s.location}",color=Muted,fontSize=10.sp)
                        if(s.notes.isNotBlank()) Text(s.notes,color=Muted,fontSize=10.sp)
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

@Composable
private fun disciplineIndex(habits: List<Habit>, tasks: List<TaskItem>, goals: List<Goal>, sessions: List<SportSession>, today: String): Int {
    val habitScore = if(habits.isEmpty()) 0.0 else habits.count { it.completedOn == today }.toDouble() / habits.size * 40.0
    val taskScore = if(tasks.isEmpty()) 0.0 else tasks.count { it.done }.toDouble() / tasks.size * 25.0
    val goalScore = if(goals.isEmpty()) 0.0 else goals.map { it.progress.toDouble() / it.target.coerceAtLeast(1) }.average().coerceIn(0.0,1.0) * 20.0
    val sportScore = if(sessions.any { it.date == today }) 15.0 else 0.0
    return (habitScore + taskScore + goalScore + sportScore).toInt().coerceIn(0,100)
}

@Composable
private fun ProgressionCard(progression: Progression, discipline: Int) {
    val level = progression.xp / 100 + 1
    val current = progression.xp % 100
    Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.hero),shape=RoundedCornerShape(24.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF28558A))) {
        Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("PROGRESSION ASCEND",color=Color(0xFF91BFFF),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
                    Text("Niveau $level",color=White,fontSize=25.sp,fontWeight=FontWeight.Bold)
                    Text("${progression.xp} XP cumulés",color=Muted,fontSize=10.sp)
                }
                Column(horizontalAlignment=Alignment.End) {
                    Text("◆ ${progression.coins}",color=Color(0xFF9CC5FF),fontSize=20.sp,fontWeight=FontWeight.Bold)
                    Text("pièces ASCEND",color=Muted,fontSize=9.sp)
                }
            }
            LinearProgressIndicator(progress={current/100f},modifier=Modifier.fillMaxWidth().height(7.dp),color=Color(0xFF6AA6FF),trackColor=Color(0xFF294463))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("$current / 100 XP avant le niveau suivant",color=Muted,fontSize=10.sp,modifier=Modifier.weight(1f))
                Text("Discipline $discipline/100",color=Blue,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePage(
    modifier: Modifier, savedProfile: UserProfile, onSave: (UserProfile) -> Unit, progression: Progression,
    habits: List<Habit>, tasks: List<TaskItem>, goals: List<Goal>, sessions: List<SportSession>, repo: LocalRepository
) {
    var displayName by remember(savedProfile) { mutableStateOf(savedProfile.displayName) }
    var username by remember(savedProfile) { mutableStateOf(savedProfile.username) }
    var bio by remember(savedProfile) { mutableStateOf(savedProfile.bio) }
    var focus by remember(savedProfile) { mutableStateOf(savedProfile.focus) }
    var dailyTarget by remember(savedProfile) { mutableStateOf(savedProfile.dailyTarget.toString()) }
    var motto by remember(savedProfile) { mutableStateOf(savedProfile.motto) }
    var preferredActivity by remember(savedProfile) { mutableStateOf(savedProfile.preferredActivity) }
    var availability by remember(savedProfile) { mutableStateOf(savedProfile.availability) }
    var preferredUnits by remember(savedProfile) { mutableStateOf(savedProfile.preferredUnits) }
    var personalNotes by remember(savedProfile) { mutableStateOf(savedProfile.personalNotes) }
    var avatarStyle by remember(savedProfile) { mutableStateOf(savedProfile.avatarStyle) }
    var statusMessage by remember(savedProfile) { mutableStateOf(savedProfile.statusMessage) }
    var interests by remember(savedProfile) { mutableStateOf(savedProfile.interests) }
    var savedMessage by remember { mutableStateOf("") }
    val equipped = repo.equippedItems()
    val owned = repo.ownedItems()
    val level = progression.xp / 100 + 1
    val completedHabits = habits.count { it.completedOn == repo.today() }
    val doneTasks = tasks.count { it.done }
    val sportMinutes = sessions.sumOf { it.durationSeconds } / 60
    val avatar = when(avatarStyle) { "Éclair"->"ϟ"; "Étoile"->"★"; "Feuille"->"❖"; "Flamme"->"♨"; "Lune"->"☾"; else -> when(equipped["Avatars"]) {
        "avatar_lightning" -> "ϟ"; "avatar_star" -> "★"; "avatar_leaf" -> "❖"; "avatar_flame" -> "♨"; else -> "A"
    } }
    val title = when(equipped["Titres"]) {
        "title_runner" -> "Athlète constant"; "title_builder" -> "Bâtisseur"
        "title_focus" -> "Esprit concentré"; "title_creator" -> "Créateur de progrès"; else -> "En progression"
    }
    val frame = if(equipped["Cadres"] == "frame_neon") Blue else if(equipped["Cadres"] == "frame_gold") Color(0xFFFFC857) else Line
    val themeName = when(equipped["Thèmes"]) {
        "theme_ocean" -> "Océan"; "theme_violet" -> "Violet"; "theme_sunset" -> "Crépuscule"; else -> "AMOLED bleu"
    }
    val iconName = when(equipped["Icônes"]) {
        "icon_flame" -> "Flamme"; "icon_star" -> "Étoile"; "icon_leaf" -> "Feuille"; else -> "Classique"
    }
    LazyColumn(modifier.fillMaxSize().background(Night), contentPadding=PaddingValues(18.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item {
            Text("ESPACE PERSONNEL",color=Blue,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text("Mon profil",color=White,fontSize=27.sp,fontWeight=FontWeight.Bold)
            Text("Consulte et modifie toutes tes informations sur cette page.",color=Muted,fontSize=12.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(24.dp),border=androidx.compose.foundation.BorderStroke(1.dp,frame)) {
                Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(76.dp).background(Color(0xFF1B2A40),RoundedCornerShape(26.dp)),contentAlignment=Alignment.Center) {
                        Text(avatar,color=Blue,fontSize=36.sp,fontWeight=FontWeight.Bold)
                    }
                    Text(savedProfile.displayName,color=White,fontSize=22.sp,fontWeight=FontWeight.Bold)
                    Text(savedProfile.username,color=Muted,fontSize=12.sp)
                    if(savedProfile.motto.isNotBlank()) Text("« ${savedProfile.motto} »",color=Blue,fontSize=12.sp)
                    if(savedProfile.statusMessage.isNotBlank()) Text(savedProfile.statusMessage,color=Muted,fontSize=11.sp)
                    if(savedProfile.interests.isNotBlank()) Text("Centres d’intérêt : ${savedProfile.interests}",color=Muted,fontSize=10.sp)
                    Text("Priorité : ${savedProfile.focus}",color=Muted,fontSize=11.sp)
                    Text("Activité : ${savedProfile.preferredActivity.ifBlank { "À définir" }} · Unités : ${savedProfile.preferredUnits}",color=Muted,fontSize=10.sp)
                    Text(title,color=Blue,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
                    if(savedProfile.bio.isNotBlank()) Text(savedProfile.bio,color=Muted,fontSize=12.sp)
                    Text("Niveau $level  •  ${progression.xp} XP  •  ${progression.coins} pièces",color=White,fontSize=12.sp)
                    Text("Thème : $themeName  ·  Icône : $iconName",color=Muted,fontSize=10.sp)
                    Text("Éléments cosmétiques possédés : ${owned.size}",color=Muted,fontSize=10.sp)
                }
            }
        }
        item {
            Text("MES STATISTIQUES",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Stat("$completedHabits/${habits.size}","Habitudes du jour",Modifier.weight(1f))
                Stat("$doneTasks/${tasks.size}","Tâches terminées",Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Stat("${goals.count { it.progress >= it.target }}","Objectifs atteints",Modifier.weight(1f))
                Stat("$sportMinutes min","Sport enregistré",Modifier.weight(1f))
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("MODIFIER MON PROFIL",color=White,fontSize=17.sp,fontWeight=FontWeight.Bold)
                    Text("Les modifications sont enregistrées localement sur cet appareil.",color=Muted,fontSize=11.sp)
                    OutlinedTextField(displayName,{displayName=it.take(40)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Nom affiché")},colors=fieldColors())
                    OutlinedTextField(username,{username=it.filter { c -> c.isLetterOrDigit() || c=='_' }.take(23).let { if(it.isBlank()) "@" else "@$it" }},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Identifiant")},colors=fieldColors())
                    OutlinedTextField(bio,{bio=it.take(160)},modifier=Modifier.fillMaxWidth(),label={Text("Présentation (160 caractères max)")},minLines=2,maxLines=3,colors=fieldColors())
                    OutlinedTextField(focus,{focus=it.take(40)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Domaine prioritaire")},colors=fieldColors())
                    OutlinedTextField(dailyTarget,{dailyTarget=it.filter(Char::isDigit).take(2)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Objectif quotidien (1 à 20 actions)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),colors=fieldColors())
                    OutlinedTextField(motto,{motto=it.take(100)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Devise personnelle")},colors=fieldColors())
                    OutlinedTextField(preferredActivity,{preferredActivity=it.take(60)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Activité préférée")},colors=fieldColors())
                    OutlinedTextField(availability,{availability=it.take(100)},modifier=Modifier.fillMaxWidth(),label={Text("Disponibilités habituelles")},colors=fieldColors())
                    Text("Unités de mesure",color=Muted,fontSize=11.sp)
                    FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) { listOf("Métrique","Impérial").forEach { unit -> FilterChip(selected=preferredUnits==unit,onClick={preferredUnits=unit},label={Text(unit)}) } }
                    OutlinedTextField(personalNotes,{personalNotes=it.take(500)},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=5,label={Text("Notes personnelles et préférences")},colors=fieldColors())
                    Text("Style de l’avatar",color=Muted,fontSize=11.sp)
                    FlowRow(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp),maxItemsInEachRow=3) { listOf("Initiale","Éclair","Étoile","Feuille","Flamme","Lune").forEach { v -> FilterChip(selected=avatarStyle==v,onClick={avatarStyle=v},label={Text(v,fontSize=10.sp,maxLines=1)}) } }
                    OutlinedTextField(statusMessage,{statusMessage=it.take(100)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Statut personnel")},colors=fieldColors())
                    OutlinedTextField(interests,{interests=it.take(200)},modifier=Modifier.fillMaxWidth(),minLines=2,label={Text("Centres d’intérêt")},colors=fieldColors())
                    Button(onClick={
                        val next=UserProfile(displayName.trim().ifBlank { "Mon profil" },username.trim().ifBlank { "@ascender" },bio.trim(),focus.trim().ifBlank { "Équilibre personnel" },(dailyTarget.toIntOrNull()?:3).coerceIn(1,20),motto.trim(),preferredActivity.trim(),availability.trim(),preferredUnits,personalNotes.trim(),avatarStyle,statusMessage.trim(),interests.trim())
                        onSave(next);displayName=next.displayName;username=next.username;bio=next.bio;focus=next.focus;dailyTarget=next.dailyTarget.toString();avatarStyle=next.avatarStyle;statusMessage=next.statusMessage;interests=next.interests;savedMessage="Profil complet enregistré."
                    },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Blue)) { Text("Enregistrer mon profil") }
                    if(savedMessage.isNotBlank()) Text(savedMessage,color=Blue,fontSize=12.sp)
                }
            }
        }
        item { Text("Ton profil est privé et reste stocké sur ton appareil. Aucun compte en ligne n'est créé.",color=Muted,fontSize=10.sp) }
    }
}

private fun habitStreak(habit: Habit): Int {
    val completed = habit.completionDates.toSet() + listOf(habit.completedOn).filter { it.isNotBlank() }
    var date = java.time.LocalDate.now()
    if(date.toString() !in completed) date=date.minusDays(1)
    var streak=0
    while(date.toString() in completed && streak<3650) { streak++; date=date.minusDays(1) }
    return streak
}
