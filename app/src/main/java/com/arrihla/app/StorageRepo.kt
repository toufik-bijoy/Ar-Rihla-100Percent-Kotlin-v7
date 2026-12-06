package com.arrihla.app

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

class StorageRepo(context: Context) {
    private val prefs = context.getSharedPreferences("ar_rihla_native_prefs", Context.MODE_PRIVATE)

    fun loadAll(): AppSnapshot {
        val raw = prefs.getString("state_json", null) ?: return AppSnapshot()
        return parseSnapshot(raw) ?: AppSnapshot()
    }

    fun saveAll(snapshot: AppSnapshot) {
        prefs.edit().putString("state_json", exportJson(snapshot, pretty = false)).apply()
    }

    fun exportJson(snapshot: AppSnapshot, pretty: Boolean = true): String {
        val root = JSONObject()
        val pArr = JSONArray()
        for (p in snapshot.people) {
            val pObj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("relation", p.relation)
                put("pinned", p.pinned)
                val eArr = JSONArray()
                for (e in p.events) {
                    val eObj = JSONObject().apply {
                        put("id", e.id)
                        put("name", e.name)
                        put("category", e.category)
                        put("icon", e.icon)
                        put("date", e.date)
                        if (e.refEventId != null) put("refEventId", e.refEventId)
                        put("note", e.note)
                    }
                    eArr.put(eObj)
                }
                put("events", eArr)
            }
            pArr.put(pObj)
        }
        root.put("people", pArr)
        root.put("uid", snapshot.uid)
        root.put("theme", snapshot.theme)
        root.put("accent", snapshot.accent)
        root.put("pinCode", snapshot.pinCode)

        val cObj = JSONObject()
        for (c in snapshot.customCategories) {
            cObj.put(c.key, JSONObject().apply {
                put("label", c.label)
                put("color", colorToHex(c.color))
                put("bg", colorToHex(c.bg))
                put("icon", c.icon)
            })
        }
        root.put("customCats", cObj)
        root.put("exportedAt", Instant.now().toString())
        return if (pretty) root.toString(2) else root.toString()
    }

    fun parseSnapshot(raw: String): AppSnapshot? {
        return try {
            val root = JSONObject(raw)
            val pArr = root.optJSONArray("people") ?: return null
            val people = mutableListOf<PersonItem>()
            for (i in 0 until pArr.length()) {
                val pObj = pArr.getJSONObject(i)
                val eArr = pObj.optJSONArray("events") ?: JSONArray()
                val events = mutableListOf<EventItem>()
                for (j in 0 until eArr.length()) {
                    val eObj = eArr.getJSONObject(j)
                    val refRaw = eObj.optLong("refEventId", -1L)
                    events.add(
                        EventItem(
                            id = eObj.optLong("id", System.nanoTime()),
                            name = eObj.optString("name", ""),
                            category = eObj.optString("category", "other"),
                            icon = mapLegacyIcon(eObj.optString("icon", "star")),
                            date = eObj.optString("date", "2025-01-01"),
                            refEventId = if (refRaw > 0) refRaw else null,
                            note = eObj.optString("note", "")
                        )
                    )
                }
                people.add(
                    PersonItem(
                        id = pObj.optLong("id", System.nanoTime()),
                        name = pObj.optString("name", ""),
                        relation = pObj.optString("relation", ""),
                        pinned = pObj.optBoolean("pinned", false),
                        events = events
                    )
                )
            }

            val customCats = mutableListOf<CategoryDef>()
            val cObj = root.optJSONObject("customCats")
            if (cObj != null) {
                val keys = cObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val item = cObj.getJSONObject(k)
                    customCats.add(
                        CategoryDef(
                            key = k,
                            label = item.optString("label", k),
                            color = parseHexColor(item.optString("color", "#175C4E"), Color(0xFF175C4E)),
                            bg = parseHexColor(item.optString("bg", "#E5F3EA"), Color(0xFFE5F3EA)),
                            icon = mapLegacyIcon(item.optString("icon", "star")),
                            isCustom = true
                        )
                    )
                }
            }

            AppSnapshot(
                people = people,
                uid = root.optLong("uid", 200L),
                theme = root.optString("theme", if (root.optBoolean("dark", false)) "dark" else "light"),
                accent = root.optInt("accent", 0),
                pinCode = root.optString("pinCode", ""),
                customCategories = customCats
            )
        } catch (e: Exception) {
            null
        }
    }
}

data class AppSnapshot(
    val people: List<PersonItem> = emptyList(),
    val uid: Long = 200L,
    val theme: String = "light",
    val accent: Int = 0,
    val pinCode: String = "",
    val customCategories: List<CategoryDef> = emptyList()
)
