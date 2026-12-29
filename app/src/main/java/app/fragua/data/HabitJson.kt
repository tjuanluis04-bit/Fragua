package app.fragua.data

import org.json.JSONArray
import org.json.JSONObject

internal fun Habit.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("pkg", packageName)
    put("app", appLabel)
    put("h", hour)
    put("m", minute)
    put("days", JSONArray(days.sorted()))
    put("on", enabled)
    put("note", note)
    put("icon", icon)
    put("done", JSONArray(done.sorted()))
}

internal fun JSONObject.toHabit(): Habit {
    val d = getJSONArray("days")
    val x = optJSONArray("done") ?: JSONArray()
    return Habit(
        id = getString("id"),
        name = getString("name"),
        packageName = getString("pkg"),
        appLabel = optString("app"),
        hour = getInt("h"),
        minute = getInt("m"),
        days = (0 until d.length()).map { d.getInt(it) }.toSet(),
        enabled = optBoolean("on", true),
        note = optString("note"),
        icon = optString("icon", "flame"),
        done = (0 until x.length()).map { x.getString(it) }.toSet(),
    )
}
