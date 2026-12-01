package dev.nexterm

import android.content.Context

/** Histórico de comandos persistido em SharedPreferences (máx. 200). */
class History(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("history", Context.MODE_PRIVATE)
    private val items = (prefs.getString("items", "") ?: "").split("\n").filter { it.isNotBlank() }.toMutableList()
    private var cursor = items.size

    fun add(cmd: String) {
        items.remove(cmd); items.add(cmd)
        while (items.size > 200) items.removeAt(0)
        prefs.edit().putString("items", items.joinToString("\n")).apply()
        cursor = items.size
    }
    fun prev(): String? { if (items.isEmpty()) return null; cursor = (cursor - 1).coerceAtLeast(0); return items[cursor] }
    fun next(): String? { if (cursor >= items.size - 1) { cursor = items.size; return "" }; cursor++; return items[cursor] }
}
