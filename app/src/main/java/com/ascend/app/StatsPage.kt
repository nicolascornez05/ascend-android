package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val StatsNight = AscendTheme.background
private val StatsPanel = AscendTheme.surface
private val StatsBlue = AscendTheme.accent
private val StatsMuted = AscendTheme.muted
private val StatsWhite = AscendTheme.text
private val StatsLine = AscendTheme.outline

@Composable
fun StatsPage(
    modifier: Modifier,
    habits: List<Habit>,
    tasks: List<TaskItem>,
    goals: List<Goal>,
    sessions: List<SportSession>,
    routines: List<Routine>,
    plannerEntries: List<PlannerEntry>,
    progression: Progression,
    dailyTarget: Int
) {
    val today = LocalDate.now()
    val todayText = today.toString()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0..6).map { weekStart.plusDays(it.toLong()) }
    val weekSessions = sessions.mapNotNull { session ->
        runCatching { LocalDate.parse(session.date) }.getOrNull()?.let { date -> session to date }
    }.filter { (_, date) -> !date.isBefore(weekStart) && !date.isAfter(weekStart.plusDays(6)) }
    val minutesByDay = weekDays.map { day ->
        weekSessions.filter { it.second == day }.sumOf { it.first.durationSeconds.coerceAtLeast(0) } / 60
    }
    val totalWeekMinutes = minutesByDay.sum()
    val totalMinutes = sessions.sumOf { it.durationSeconds.coerceAtLeast(0) } / 60
    val totalCalories = sessions.sumOf { it.calories.coerceAtLeast(0) }
    val completedHabits = habits.count { it.completedOn == todayText }
    val completedRoutines = routines.count { it.completedOn == todayText }
    val completedTasks = tasks.count { it.done }
    val achievedGoals = goals.count { it.target > 0 && it.progress >= it.target }
    val actionsToday = completedHabits + completedRoutines + completedTasks
    val upcomingEvents = plannerEntries.mapNotNull { entry ->
        runCatching { LocalDate.parse(entry.date) }.getOrNull()?.let { entry to it }
    }.filter { (_, date) -> !date.isBefore(today) && !date.isAfter(today.plusDays(6)) }
        .sortedWith(compareBy({ it.second }, { it.first.time }))
    val maxBar = (minutesByDay.maxOrNull() ?: 0).coerceAtLeast(1)
    val dateFormat = DateTimeFormatter.ofPattern("EEE d", Locale.FRENCH)

    LazyColumn(
        modifier.fillMaxSize().background(StatsNight),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ASCEND  /  ANALYSE PERSONNELLE", color=StatsBlue, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
            Text("Ton évolution", color=StatsWhite, fontSize=29.sp, fontWeight=FontWeight.Bold)
            Text("Un aperçu concret de tes efforts et de ta régularité.", color=StatsMuted, fontSize=12.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PROGRESSION", color=StatsMuted, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.2.sp)
                            Text("Niveau ${progression.xp / 100 + 1}", color=StatsWhite, fontSize=22.sp, fontWeight=FontWeight.Bold)
                        }
                        Icon(Icons.Filled.Insights, null, tint=StatsBlue, modifier=Modifier.size(28.dp))
                    }
                    val levelProgress = (progression.xp % 100) / 100f
                    LinearProgressIndicator(progress={levelProgress}, modifier=Modifier.fillMaxWidth(), color=StatsBlue, trackColor=StatsLine)
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("${progression.xp % 100} / 100 XP vers le prochain niveau", color=StatsMuted, fontSize=11.sp, modifier=Modifier.weight(1f))
                        Text("${progression.coins} pièces", color=StatsBlue, fontSize=11.sp, fontWeight=FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Text("BILAN GLOBAL", color=StatsMuted, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.2.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                MetricCard("${sessions.size}", "Séances sport", Modifier.weight(1f))
                MetricCard("${totalMinutes} min", "Sport cumulé", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                MetricCard("${totalCalories}", "Calories estimées", Modifier.weight(1f))
                MetricCard("${achievedGoals}/${goals.size}", "Objectifs atteints", Modifier.weight(1f))
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text("ACTIVITÉ SPORTIVE", color=StatsWhite, fontSize=16.sp, fontWeight=FontWeight.Bold)
                        Text("Minutes enregistrées cette semaine · ${totalWeekMinutes} min", color=StatsMuted, fontSize=11.sp)
                    }
                    Row(
                        Modifier.fillMaxWidth().height(126.dp),
                        horizontalArrangement=Arrangement.spacedBy(7.dp),
                        verticalAlignment=Alignment.Bottom
                    ) {
                        weekDays.forEachIndexed { index, day ->
                            val minutes = minutesByDay[index]
                            val barHeight = if (minutes == 0) 4.dp else (78f * minutes / maxBar).coerceIn(8f, 78f).dp
                            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Bottom) {
                                Text(if(minutes > 0) minutes.toString() else "·", color=StatsMuted, fontSize=9.sp)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier.fillMaxWidth(0.72f).height(barHeight)
                                        .background(if(day == today) StatsBlue else Color(0xFF28518A), RoundedCornerShape(topStart=6.dp,topEnd=6.dp))
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(day.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT,Locale.FRENCH).take(2), color=if(day==today) StatsBlue else StatsMuted, fontSize=9.sp, fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("AUJOURD'HUI", color=StatsWhite, fontSize=16.sp, fontWeight=FontWeight.Bold)
                    Text("$actionsToday / ${dailyTarget.coerceAtLeast(1)} actions vers ton objectif quotidien", color=StatsMuted, fontSize=11.sp)
                    LinearProgressIndicator(
                        progress={(actionsToday.toFloat() / dailyTarget.coerceAtLeast(1)).coerceIn(0f,1f)},
                        modifier=Modifier.fillMaxWidth(), color=StatsBlue, trackColor=StatsLine
                    )
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        MetricCard("$completedHabits/${habits.size}", "Habitudes", Modifier.weight(1f))
                        MetricCard("$completedRoutines/${routines.count { (it.daysMask and (1 shl (today.dayOfWeek.value - 1))) != 0 }}", "Routines du jour", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        MetricCard("$completedTasks/${tasks.size}", "Tâches", Modifier.weight(1f))
                        MetricCard("${upcomingEvents.size}", "Événements à 7 j", Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Text("SÉANCES RÉCENTES", color=StatsMuted, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.2.sp)
        }
        if (sessions.isEmpty()) {
            item {
                EmptyStats("Aucune séance enregistrée", "Tes prochaines activités sportives apparaîtront ici.")
            }
        } else {
            items(sessions.sortedByDescending { it.date + it.id }.take(5), key={it.id}) { session ->
                Card(colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).background(AscendTheme.selected,RoundedCornerShape(12.dp)), contentAlignment=Alignment.Center) {
                            Icon(Icons.Filled.FitnessCenter, null, tint=StatsBlue)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text(session.activity, color=StatsWhite, fontWeight=FontWeight.SemiBold, fontSize=13.sp)
                            Text(runCatching { LocalDate.parse(session.date).format(dateFormat) }.getOrDefault(session.date), color=StatsMuted, fontSize=10.sp)
                        }
                        Column(horizontalAlignment=Alignment.End, verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text("${session.durationSeconds.coerceAtLeast(0) / 60} min", color=StatsBlue, fontWeight=FontWeight.Bold, fontSize=13.sp)
                            Text("${session.calories.coerceAtLeast(0)} kcal", color=StatsMuted, fontSize=10.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("ÉVÉNEMENTS À VENIR", color=StatsMuted, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.2.sp)
        }
        if (upcomingEvents.isEmpty()) {
            item { EmptyStats("Rien de planifié", "Tes événements des sept prochains jours apparaîtront ici.") }
        } else {
            items(upcomingEvents.take(5), key={it.first.id}) { (entry, date) ->
                Row(Modifier.fillMaxWidth().background(StatsPanel,RoundedCornerShape(14.dp)).padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.width(54.dp)) {
                        Text(date.format(DateTimeFormatter.ofPattern("dd/MM")), color=StatsBlue, fontWeight=FontWeight.Bold, fontSize=12.sp)
                        Text(entry.time, color=StatsMuted, fontSize=10.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.title, color=StatsWhite, fontSize=12.sp, fontWeight=FontWeight.SemiBold)
                        if(entry.notes.isNotBlank()) Text(entry.notes, color=StatsMuted, fontSize=10.sp, maxLines=1)
                    }
                }
            }
        }
        item { Text("Les statistiques sont calculées depuis les données enregistrées sur cet appareil.", color=StatsMuted, fontSize=10.sp) }
    }
}

@Composable
private fun MetricCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier=modifier, colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(value, color=StatsWhite, fontSize=19.sp, fontWeight=FontWeight.Bold)
            Text(label, color=StatsMuted, fontSize=10.sp)
        }
    }
}

@Composable
private fun EmptyStats(title: String, description: String) {
    Card(colors=CardDefaults.cardColors(containerColor=StatsPanel), shape=RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.QueryStats, null, tint=StatsBlue, modifier=Modifier.size(25.dp))
            Text(title, color=StatsWhite, fontWeight=FontWeight.SemiBold)
            Text(description, color=StatsMuted, fontSize=11.sp)
        }
    }
}
