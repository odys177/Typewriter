package com.typewriter.keyboard.typewriter_keyboard

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Clipboard history saved to disk, so it survives keyboard and phone restarts. */
class ClipboardStore(private val file: File, private val maxUnpinned: Int = 30) {
    data class Item(val text: String, val pinned: Boolean)

    private val history = mutableListOf<Item>()

    /** Identifies the last system clip taken in, so a deleted entry does not come back. */
    private var lastClipId = ""

    init {
        load()
    }

    /** Pinned entries first, then the most recent copies. */
    @Synchronized
    fun items(): List<Item> = history.sortedByDescending { it.pinned }

    @Synchronized
    fun add(text: String, clipId: String, isNewCopy: Boolean) {
        if (!isNewCopy && clipId == lastClipId) return
        lastClipId = clipId
        val pinned = history.any { it.text == text && it.pinned }
        history.removeAll { it.text == text }
        history.add(0, Item(text, pinned))
        trim()
        save()
    }

    @Synchronized
    fun setPinned(text: String, pinned: Boolean) {
        val index = history.indexOfFirst { it.text == text }
        if (index < 0) return
        history[index] = Item(text, pinned)
        trim()
        save()
    }

    @Synchronized
    fun delete(text: String) {
        if (history.removeAll { it.text == text }) save()
    }

    @Synchronized
    fun clearUnpinned() {
        if (history.removeAll { !it.pinned }) save()
    }

    private fun trim() {
        var unpinned = 0
        history.removeAll { !it.pinned && ++unpinned > maxUnpinned }
    }

    private fun load() {
        try {
            if (!file.exists()) return
            val root = JSONObject(file.readText())
            lastClipId = root.optString("lastClipId")
            val array = root.getJSONArray("items")
            for (i in 0 until array.length()) {
                val entry = array.getJSONObject(i)
                history.add(Item(entry.getString("text"), entry.optBoolean("pinned")))
            }
        } catch (_: Exception) {
            // A damaged file only loses the history; the keyboard must still start.
        }
    }

    private fun save() {
        try {
            val array = JSONArray()
            for (item in history) {
                array.put(JSONObject().put("text", item.text).put("pinned", item.pinned))
            }
            val tmp = File(file.path + ".tmp")
            tmp.writeText(JSONObject().put("lastClipId", lastClipId).put("items", array).toString())
            if (!tmp.renameTo(file)) tmp.delete()
        } catch (_: Exception) {
        }
    }
}
