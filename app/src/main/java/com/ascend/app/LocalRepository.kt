package com.ascend.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Habit(val id: Long, val title: String, val completedOn: String = "")
data class TaskItem(val id: Long, val title: String, val done: Boolean = false)
data class Goal(val id: Long, val title: String, val target: Int, val progress: Int = 0, val dueDate: String = "")
data class SportSession(val id: Long, val activity: String, val durationSeconds: Int, val calories: Int, val date: String)

class LocalRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ascend_local_v1", Context.MODE_PRIVATE)
    fun today() = LocalDate.now().toString()
    fun nextId() = System.currentTimeMillis()
    private fun array(key: String): List<JSONObject> = try {
        val a = JSONArray(prefs.getString(key, "[]") ?: "[]")
        (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    } catch (_: Exception) { emptyList() }
    private fun write(key: String, value: JSONArray) { prefs.edit().putString(key, value.toString()).apply() }
    fun habits() = array("habits").map { Habit(it.getLong("id"), it.optString("title"), it.optString("completedOn")) }
    fun tasks() = array("tasks").map { TaskItem(it.getLong("id"), it.optString("title"), it.optBoolean("done")) }
    fun goals() = array("goals").map { Goal(it.getLong("id"), it.optString("title"), it.optInt("target", 1), it.optInt("progress"), it.optString("dueDate")) }
    fun saveHabits(v: List<Habit>) = write("habits", JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("completedOn",it.completedOn)) } })
    fun saveTasks(v: List<TaskItem>) = write("tasks", JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("done",it.done)) } })
    fun saveGoals(v: List<Goal>) = write("goals", JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("title",it.title).put("target",it.target).put("progress",it.progress).put("dueDate",it.dueDate)) } })
    fun sportSessions() = array("sport_sessions").map { SportSession(it.getLong("id"), it.optString("activity"), it.optInt("durationSeconds"), it.optInt("calories"), it.optString("date")) }
    fun saveSportSessions(v: List<SportSession>) = write("sport_sessions", JSONArray().apply { v.forEach { put(JSONObject().put("id",it.id).put("activity",it.activity).put("durationSeconds",it.durationSeconds).put("calories",it.calories).put("date",it.date)) } })
}
