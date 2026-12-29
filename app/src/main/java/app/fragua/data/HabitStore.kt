package app.fragua.data

import android.content.Context
import android.content.SharedPreferences
import app.fragua.system.Scheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import java.time.LocalDate
import java.util.UUID

/** Única fuente de verdad. Cada cambio se guarda y reprograma sus alarmas. */
class HabitStore private constructor(private val appContext: Context) {

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("fragua", Context.MODE_PRIVATE)

    private val _habits = MutableStateFlow(load())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private fun load(): List<Habit> = try {
        val arr = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        (0 until arr.length()).map { arr.getJSONObject(it).toHabit() }
    } catch (e: Exception) {
        emptyList()
    }

    private fun persist(list: List<Habit>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY, arr.toString()).apply()
        _habits.value = list
    }

    fun newId(): String = UUID.randomUUID().toString()

    fun upsert(habit: Habit) {
        val list = _habits.value
        val next = if (list.any { it.id == habit.id }) {
            list.map { if (it.id == habit.id) habit else it }
        } else {
            list + habit
        }
        persist(next)
        Scheduler.schedule(appContext, habit)
    }

    fun delete(id: String) {
        persist(_habits.value.filterNot { it.id == id })
        Scheduler.cancel(appContext, id)
    }

    fun setDone(id: String, date: LocalDate, value: Boolean) {
        update(id) { it.withDone(date, value) }
    }

    private fun update(id: String, change: (Habit) -> Habit): Habit? {
        val current = _habits.value.firstOrNull { it.id == id } ?: return null
        val updated = change(current)
        persist(_habits.value.map { if (it.id == id) updated else it })
        return updated
    }

    companion object {
        private const val KEY = "habits"

        @Volatile
        private var instance: HabitStore? = null

        fun get(context: Context): HabitStore =
            instance ?: synchronized(this) {
                instance ?: HabitStore(context.applicationContext).also { instance = it }
            }
    }
}
