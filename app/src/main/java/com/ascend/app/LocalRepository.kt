package com.ascend.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Habit(val id: Long, val title: String, val completedOn: String = "", val completionDates: List<String> = emptyList(), val description:String="", val category:String="Personnel", val frequency:String="Quotidienne", val target:Int=1, val unit:String="fois", val reminder:String="", val difficulty:String="Normale", val notes:String="")
data class TaskItem(val id: Long, val title: String, val done: Boolean = false, val description:String="", val category:String="Personnel", val priority:String="Normale", val dueDate:String="", val dueTime:String="", val estimatedMinutes:Int=0, val notes:String="", val archived:Boolean=false, val repeatRule:String="Aucune", val subtasks:List<String> = emptyList())
data class Goal(val id: Long, val title: String, val target: Int, val progress: Int = 0, val dueDate: String = "", val description:String="", val category:String="Personnel", val unit:String="étapes", val startDate:String="", val motivation:String="")
data class SportSession(val id: Long, val activity: String, val durationSeconds: Int, val calories: Int, val date: String, val intensity:String="Modérée", val location:String="", val notes:String="", val weightKg:Double=70.0)
data class Routine(val id: Long, val title: String, val daysMask: Int = 127, val completedOn: String = "", val description:String="", val category:String="Personnel", val time:String="", val durationMinutes:Int=15)
data class PlannerEntry(val id: Long, val title: String, val date: String, val time: String, val notes: String = "", val category:String="Personnel", val description:String="", val location:String="", val durationMinutes:Int=30, val priority:String="Normale")
data class Challenge(val id: Long, val title: String, val target: Int, val progress: Int = 0, val rewardXp: Int = 50, val rewardCoins: Int = 10, val description:String="", val category:String="Personnel", val durationDays:Int=7, val unit:String="étapes")
data class Progression(val xp: Int = 0, val coins: Int = 0)
data class UserProfile(val displayName: String = "Mon profil", val username: String = "@ascender", val bio: String = "", val focus: String = "Équilibre personnel", val dailyTarget: Int = 3, val motto:String="", val preferredActivity:String="", val availability:String="", val preferredUnits:String="Métrique", val personalNotes:String="", val avatarStyle:String="Initiale", val statusMessage:String="", val interests:String="")
data class UserCategory(val id:String,val name:String,val color:String="#3987FF",val icon:String="Tag")
data class StoreItem(val id: String, val category: String, val title: String, val description: String, val cost: Int, val symbol: String)
data class NalaPreferences(val personality:String="Compagne bienveillante",val tone:String="Naturel et chaleureux",val greeting:String="Coucou ! Ça me fait plaisir de te retrouver.",val responseSpeed:Int=18,val showTyping:Boolean=true,val smallTalk:Boolean=true,val allowActions:Boolean=true,val customFallback:String="Je ne connais pas encore cette réponse.",val animateCharacter:Boolean=true,val useProgressContext:Boolean=true,val dailySuggestions:Boolean=true,val compactReplies:Boolean=false,val memoryEnabled:Boolean=true,val conversationMode:String="Libre")
data class AppPreferences(val floatingNalaEnabled:Boolean=true,val animationsEnabled:Boolean=true,val compactCards:Boolean=false,val hapticFeedback:Boolean=true,val progressHints:Boolean=true,val soundEffects:Boolean=true,val typingSounds:Boolean=true)

data class RewardSettings(
    val habitXp: Int = 10, val habitCoins: Int = 2,
    val taskXp: Int = 5, val taskCoins: Int = 1,
    val goalXp: Int = 15, val goalCoins: Int = 3,
    val sportXpPerMinute: Int = 1, val sportCoinsPerTenMinutes: Int = 2
)

class LocalRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ascend_local_v1", Context.MODE_PRIVATE)
    fun today() = LocalDate.now().toString()
    private fun array(key: String): List<JSONObject> = try {
        val a = JSONArray(prefs.getString(key, "[]") ?: "[]")
        (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    } catch (_: Exception) { emptyList() }
    private fun write(key: String, value: JSONArray) { prefs.edit().putString(key, value.toString()).apply() }
    fun habits() = array("habits").map { h -> val d=h.optJSONArray("completionDates")?:JSONArray(); Habit(h.getLong("id"),h.optString("title"),h.optString("completedOn"),(0 until d.length()).map{d.optString(it)}.filter{it.isNotBlank()}.distinct(),h.optString("description"),h.optString("category","Personnel"),h.optString("frequency","Quotidienne"),h.optInt("target",1),h.optString("unit","fois"),h.optString("reminder"),h.optString("difficulty","Normale"),h.optString("notes")) }
    fun tasks() = array("tasks").map { TaskItem(it.getLong("id"),it.optString("title"),it.optBoolean("done"),it.optString("description"),it.optString("category","Personnel"),it.optString("priority","Normale"),it.optString("dueDate"),it.optString("dueTime"),it.optInt("estimatedMinutes"),it.optString("notes"),it.optBoolean("archived"),it.optString("repeatRule","Aucune"),(it.optJSONArray("subtasks")?.let { a -> (0 until a.length()).map { n -> a.optString(n) } } ?: emptyList())) }
    fun goals() = array("goals").map { Goal(it.getLong("id"),it.optString("title"),it.optInt("target",1),it.optInt("progress"),it.optString("dueDate"),it.optString("description"),it.optString("category","Personnel"),it.optString("unit","étapes"),it.optString("startDate"),it.optString("motivation")) }
    fun saveHabits(v: List<Habit>) = write("habits",JSONArray().apply { v.forEach { h -> put(JSONObject().put("id",h.id).put("title",h.title).put("completedOn",h.completedOn).put("completionDates",JSONArray(h.completionDates.distinct())).put("description",h.description).put("category",h.category).put("frequency",h.frequency).put("target",h.target).put("unit",h.unit).put("reminder",h.reminder).put("difficulty",h.difficulty).put("notes",h.notes)) } })
    fun saveTasks(v: List<TaskItem>) = write("tasks",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("done",it.done).put("description",it.description).put("category",it.category).put("priority",it.priority).put("dueDate",it.dueDate).put("dueTime",it.dueTime).put("estimatedMinutes",it.estimatedMinutes).put("notes",it.notes).put("archived",it.archived).put("repeatRule",it.repeatRule).put("subtasks",JSONArray(it.subtasks))) } })
    fun saveGoals(v: List<Goal>) = write("goals",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("target",it.target).put("progress",it.progress).put("dueDate",it.dueDate).put("description",it.description).put("category",it.category).put("unit",it.unit).put("startDate",it.startDate).put("motivation",it.motivation)) } })
    fun routines() = array("routines").map { Routine(it.getLong("id"),it.optString("title"),it.optInt("daysMask",127).coerceIn(1,127),it.optString("completedOn"),it.optString("description"),it.optString("category","Personnel"),it.optString("time"),it.optInt("durationMinutes",15)) }
    fun saveRoutines(v: List<Routine>) = write("routines",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("daysMask",it.daysMask).put("completedOn",it.completedOn).put("description",it.description).put("category",it.category).put("time",it.time).put("durationMinutes",it.durationMinutes)) } })
    fun plannerEntries() = array("planner_entries").map { PlannerEntry(it.getLong("id"),it.optString("title"),it.optString("date"),it.optString("time"),it.optString("notes"),it.optString("category","Personnel"),it.optString("description"),it.optString("location"),it.optInt("durationMinutes",30),it.optString("priority","Normale")) }
    fun savePlannerEntries(v: List<PlannerEntry>) = write("planner_entries",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("date",it.date).put("time",it.time).put("notes",it.notes).put("category",it.category).put("description",it.description).put("location",it.location).put("durationMinutes",it.durationMinutes).put("priority",it.priority)) } })
    fun sportSessions() = array("sport_sessions").map { SportSession(it.getLong("id"),it.optString("activity"),it.optInt("durationSeconds"),it.optInt("calories"),it.optString("date"),it.optString("intensity","Modérée"),it.optString("location"),it.optString("notes"),it.optDouble("weightKg",70.0)) }
    fun saveSportSessions(v: List<SportSession>) = write("sport_sessions",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("activity",it.activity).put("durationSeconds",it.durationSeconds).put("calories",it.calories).put("date",it.date).put("intensity",it.intensity).put("location",it.location).put("notes",it.notes).put("weightKg",it.weightKg)) } })

    fun profile(): UserProfile {
        val j = try { JSONObject(prefs.getString("user_profile", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        return UserProfile(j.optString("displayName", "Mon profil"), j.optString("username", "@ascender"),
            j.optString("bio",""),j.optString("focus","Équilibre personnel"),j.optInt("dailyTarget",3).coerceIn(1,20),j.optString("motto"),j.optString("preferredActivity"),j.optString("availability"),j.optString("preferredUnits","Métrique"),j.optString("personalNotes"),j.optString("avatarStyle","Initiale"),j.optString("statusMessage"),j.optString("interests"))
    }
    fun saveProfile(profile: UserProfile) {
        prefs.edit().putString("user_profile", JSONObject()
            .put("displayName", profile.displayName.take(40)).put("username", profile.username.take(24))
            .put("bio", profile.bio.take(160)).put("focus", profile.focus.take(40))
            .put("dailyTarget",profile.dailyTarget.coerceIn(1,20)).put("motto",profile.motto.take(100)).put("preferredActivity",profile.preferredActivity.take(60)).put("availability",profile.availability.take(100)).put("preferredUnits",profile.preferredUnits).put("personalNotes",profile.personalNotes.take(500)).put("avatarStyle",profile.avatarStyle).put("statusMessage",profile.statusMessage.take(100)).put("interests",profile.interests.take(200)).toString()).apply()
    }

    private val defaultCategories = listOf(UserCategory("personal","Personnel"),UserCategory("work","Travail","#A78BFA"),UserCategory("sport","Sport","#35C995"),UserCategory("health","Santé et bien-être","#FF8295"),UserCategory("home","Maison","#F4B860"),UserCategory("projects","Projets","#42C8D8"),UserCategory("leisure","Loisirs","#C18BFF"),UserCategory("admin","Administratif","#9AA9BC"),UserCategory("finance","Finances","#69C6A0"),UserCategory("other","Autre","#8B98AA"))
    fun categories():List<UserCategory>{val raw=try{JSONArray(prefs.getString("custom_categories","[]")?:"[]")}catch(_:Exception){JSONArray()};if(raw.length()==0)return defaultCategories;return (0 until raw.length()).mapNotNull{i->raw.optJSONObject(i)?.let{UserCategory(it.optString("id"),it.optString("name"),it.optString("color"),it.optString("icon","Tag"))}}.ifEmpty{defaultCategories}}
    fun saveCategories(value:List<UserCategory>){prefs.edit().putString("custom_categories",JSONArray().apply{value.filter{it.name.isNotBlank()}.distinctBy{it.name.trim().lowercase()}.take(40).forEach{put(JSONObject().put("id",it.id).put("name",it.name.trim().take(32)).put("color",it.color).put("icon",it.icon))}}.toString()).apply()}
    fun progression() = Progression(prefs.getInt("progress_xp", 0), prefs.getInt("progress_coins", 0))
    fun saveProgression(value: Progression) {
        prefs.edit().putInt("progress_xp", value.xp.coerceAtLeast(0))
            .putInt("progress_coins", value.coins.coerceAtLeast(0)).apply()
    }
    fun adjustProgression(xpDelta: Int, coinDelta: Int) {
        val old = progression()
        saveProgression(Progression((old.xp + xpDelta).coerceAtLeast(0), (old.coins + coinDelta).coerceAtLeast(0)))
    }
    fun rewards(): RewardSettings {
        val j = try { JSONObject(prefs.getString("reward_settings", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        val d = RewardSettings()
        return RewardSettings(
            j.optInt("habitXp", d.habitXp).coerceIn(0, 10000), j.optInt("habitCoins", d.habitCoins).coerceIn(0, 10000),
            j.optInt("taskXp", d.taskXp).coerceIn(0, 10000), j.optInt("taskCoins", d.taskCoins).coerceIn(0, 10000),
            j.optInt("goalXp", d.goalXp).coerceIn(0, 10000), j.optInt("goalCoins", d.goalCoins).coerceIn(0, 10000),
            j.optInt("sportXpPerMinute", d.sportXpPerMinute).coerceIn(0, 1000),
            j.optInt("sportCoinsPerTenMinutes", d.sportCoinsPerTenMinutes).coerceIn(0, 1000)
        )
    }
    fun saveRewards(r: RewardSettings) {
        prefs.edit().putString("reward_settings", JSONObject()
            .put("habitXp",r.habitXp).put("habitCoins",r.habitCoins)
            .put("taskXp",r.taskXp).put("taskCoins",r.taskCoins)
            .put("goalXp",r.goalXp).put("goalCoins",r.goalCoins)
            .put("sportXpPerMinute",r.sportXpPerMinute)
            .put("sportCoinsPerTenMinutes",r.sportCoinsPerTenMinutes).toString()).apply()
    }
    fun awardOnce(key: String, xp: Int, coins: Int): Boolean {
        val awarded = try { JSONArray(prefs.getString("awarded_rewards", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        for (i in 0 until awarded.length()) if (awarded.optString(i) == key) return false
        awarded.put(key)
        prefs.edit().putString("awarded_rewards", awarded.toString()).apply()
        adjustProgression(xp.coerceAtLeast(0), coins.coerceAtLeast(0))
        return true
    }
    fun clearModule(module: String) {
        val key = when(module) {
            "habits" -> "habits"
            "tasks" -> "tasks"
            "goals" -> "goals"
            "sport" -> "sport_sessions"
            "routines" -> "routines"
            "planner" -> "planner_entries"
            "challenges" -> "challenges"
            else -> return
        }
        prefs.edit().putString(key, "[]").apply()
    }
    fun resetProgression() {
        prefs.edit().putInt("progress_xp",0).putInt("progress_coins",0)
            .putString("awarded_rewards","[]").apply()
    }
    fun ownedItems(): List<String> {
        val a = try { JSONArray(prefs.getString("shop_owned", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        return (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() }.distinct()
    }
    fun equippedItems(): Map<String, String> {
        val j = try { JSONObject(prefs.getString("shop_equipped", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        return j.keys().asSequence().associateWith { j.optString(it) }
    }
    @Synchronized fun purchaseItem(item: StoreItem): Boolean {
        val owned = ownedItems()
        if (item.id in owned || item.cost < 0) return false
        val current = progression()
        if (current.coins < item.cost) return false
        val nextOwned = JSONArray().apply { (owned + item.id).distinct().forEach { put(it) } }
        return prefs.edit().putInt("progress_coins", current.coins - item.cost)
            .putString("shop_owned", nextOwned.toString()).commit()
    }
    @Synchronized fun equipItem(item: StoreItem): Boolean {
        if (item.id !in ownedItems()) return false
        val equipped = JSONObject().apply {
            equippedItems().forEach { (category, id) -> put(category, id) }
            put(item.category, item.id)
        }
        return prefs.edit().putString("shop_equipped", equipped.toString()).commit()
    }

    fun challenges() = array("challenges").map { Challenge(it.getLong("id"),it.optString("title"),it.optInt("target",1).coerceAtLeast(1),it.optInt("progress").coerceAtLeast(0),it.optInt("rewardXp",50).coerceAtLeast(0),it.optInt("rewardCoins",10).coerceAtLeast(0),it.optString("description"),it.optString("category","Personnel"),it.optInt("durationDays",7),it.optString("unit","étapes")) }
    fun saveChallenges(v: List<Challenge>) = write("challenges",JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("target",it.target).put("progress",it.progress).put("rewardXp",it.rewardXp).put("rewardCoins",it.rewardCoins).put("description",it.description).put("category",it.category).put("durationDays",it.durationDays).put("unit",it.unit)) } })
    fun nalaPreferences(): NalaPreferences {
        val j=try { JSONObject(prefs.getString("nala_preferences","{}") ?: "{}") } catch (_:Exception) { JSONObject() }
        val d=NalaPreferences()
        return NalaPreferences(j.optString("personality",d.personality),j.optString("tone",d.tone),j.optString("greeting",d.greeting),j.optInt("responseSpeed",d.responseSpeed).coerceIn(1,80),j.optBoolean("showTyping",d.showTyping),j.optBoolean("smallTalk",d.smallTalk),j.optBoolean("allowActions",d.allowActions),j.optString("customFallback",d.customFallback),j.optBoolean("animateCharacter",d.animateCharacter),j.optBoolean("useProgressContext",d.useProgressContext),j.optBoolean("dailySuggestions",d.dailySuggestions),j.optBoolean("compactReplies",d.compactReplies),j.optBoolean("memoryEnabled",d.memoryEnabled),j.optString("conversationMode",d.conversationMode))
    }
    fun saveNalaPreferences(v:NalaPreferences) {
        prefs.edit().putString("nala_preferences",JSONObject().put("personality",v.personality.take(60)).put("tone",v.tone.take(60)).put("greeting",v.greeting.take(240)).put("responseSpeed",v.responseSpeed.coerceIn(1,80)).put("showTyping",v.showTyping).put("smallTalk",v.smallTalk).put("allowActions",v.allowActions).put("customFallback",v.customFallback.take(300)).put("animateCharacter",v.animateCharacter).put("useProgressContext",v.useProgressContext).put("dailySuggestions",v.dailySuggestions).put("compactReplies",v.compactReplies).put("memoryEnabled",v.memoryEnabled).put("conversationMode",v.conversationMode.take(20)).toString()).apply()
    }
    fun nalaMemories(): List<String> {
        val a = try { JSONArray(prefs.getString("nala_memories", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        return (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() }.distinct()
    }
    @Synchronized fun rememberForNala(value: String) {
        val clean = value.trim().take(180)
        if (clean.length < 3) return
        val memories = (nalaMemories().filterNot { it.equals(clean, true) } + clean).takeLast(40)
        prefs.edit().putString("nala_memories", JSONArray(memories).toString()).apply()
    }
    fun clearNalaMemories() { prefs.edit().remove("nala_memories").apply() }
    @Synchronized fun nextId(): Long {
        val now=System.currentTimeMillis()
        val previous=prefs.getLong("last_generated_id",0L)
        val next=maxOf(now,previous+1L)
        prefs.edit().putLong("last_generated_id",next).apply()
        return next
    }
    fun appPreferences(): AppPreferences {
        val j=try { JSONObject(prefs.getString("app_preferences","{}") ?: "{}") } catch (_:Exception) { JSONObject() }
        val d=AppPreferences()
        return AppPreferences(j.optBoolean("floatingNalaEnabled",d.floatingNalaEnabled),j.optBoolean("animationsEnabled",d.animationsEnabled),j.optBoolean("compactCards",d.compactCards),j.optBoolean("hapticFeedback",d.hapticFeedback),j.optBoolean("progressHints",d.progressHints),j.optBoolean("soundEffects",d.soundEffects),j.optBoolean("typingSounds",d.typingSounds))
    }
    fun saveAppPreferences(v:AppPreferences) {
        prefs.edit().putString("app_preferences",JSONObject().put("floatingNalaEnabled",v.floatingNalaEnabled).put("animationsEnabled",v.animationsEnabled).put("compactCards",v.compactCards).put("hapticFeedback",v.hapticFeedback).put("progressHints",v.progressHints).put("soundEffects",v.soundEffects).put("typingSounds",v.typingSounds).toString()).apply()
    }
    fun themeName() = prefs.getString("theme_name","AMOLED bleu") ?: "AMOLED bleu"
    fun saveThemeName(value:String) { prefs.edit().putString("theme_name",value).apply() }
    fun homeWidgets(): Set<String> = prefs.getStringSet("home_widgets",setOf("summary","habits","tasks","goals","shortcuts"))?.toSet() ?: setOf("summary","habits","tasks","goals","shortcuts")
    fun saveHomeWidgets(value:Set<String>) { prefs.edit().putStringSet("home_widgets",value).apply() }
    fun betaProfile() = prefs.getString("beta_profile","Explorateur") ?: "Explorateur"
    fun saveBetaProfile(value:String) { prefs.edit().putString("beta_profile",value).apply() }
    fun exportBackup(): String {
        val root = JSONObject()
        prefs.all.forEach { (key,value) ->
            when(value) {
                is String -> root.put(key,JSONObject().put("type","string").put("value",value))
                is Int -> root.put(key,JSONObject().put("type","int").put("value",value))
                is Long -> root.put(key,JSONObject().put("type","long").put("value",value))
                is Float -> root.put(key,JSONObject().put("type","float").put("value",value.toDouble()))
                is Boolean -> root.put(key,JSONObject().put("type","boolean").put("value",value))
                is Set<*> -> root.put(key,JSONObject().put("type","strings").put("value",JSONArray(value.filterIsInstance<String>())))
            }
        }
        return JSONObject().put("format","ASCEND_BACKUP_V1").put("createdAt",System.currentTimeMillis()).put("data",root).toString(2)
    }
    fun importBackup(raw:String): Boolean {
        return try {
            val root=JSONObject(raw)
            if(root.optString("format")!="ASCEND_BACKUP_V1") return false
            val data=root.getJSONObject("data")
            val editor=prefs.edit().clear()
            val keys=data.keys()
            while(keys.hasNext()) {
                val key=keys.next()
                val item=data.getJSONObject(key)
                val value=item.opt("value")
                when(item.optString("type")) {
                    "string" -> editor.putString(key,value as? String ?: "")
                    "int" -> editor.putInt(key,(value as Number).toInt())
                    "long" -> editor.putLong(key,(value as Number).toLong())
                    "float" -> editor.putFloat(key,(value as Number).toFloat())
                    "boolean" -> editor.putBoolean(key,value as? Boolean ?: false)
                    "strings" -> { val a=value as JSONArray; editor.putStringSet(key,(0 until a.length()).map { a.optString(it) }.toSet()) }
                }
            }
            editor.commit()
        } catch (_:Exception) { false }
    }

    fun shouldShowNalaIntroduction(): Boolean = !prefs.getBoolean("nala_intro_complete", false)
    fun completeNalaIntroduction() { prefs.edit().putBoolean("nala_intro_complete", true).apply() }

    fun shouldShowFirstLaunch(): Boolean = !prefs.getBoolean("first_launch_complete",false) &&
        prefs.all.keys.none { it != "first_launch_complete" && it != "nala_intro_complete" }

    fun completeFirstLaunch() { prefs.edit().putBoolean("first_launch_complete",true).apply() }

    fun resetAll() { prefs.edit().clear().apply() }
}
