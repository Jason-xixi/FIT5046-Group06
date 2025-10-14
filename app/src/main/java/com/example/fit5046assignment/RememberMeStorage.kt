package com.example.fit5046assignment

import android.content.Context
import org.json.JSONObject

object RememberMeStorage {
    private const val PREF_NAME = "remember_me"
    private const val KEY_CREDENTIALS = "credentials"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun loadAll(context: Context): Map<String, String> {
        val raw = prefs(context).getString(KEY_CREDENTIALS, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.getString(key) }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveCredential(context: Context, email: String, password: String) {
        val updated = loadAll(context).toMutableMap().apply {
            put(email, password)
        }
        persist(context, updated)
    }

    fun removeCredential(context: Context, email: String) {
        val updated = loadAll(context).toMutableMap().apply {
            remove(email)
        }
        persist(context, updated)
    }

    private fun persist(context: Context, map: Map<String, String>) {
        val json = JSONObject(map)
        prefs(context).edit().putString(KEY_CREDENTIALS, json.toString()).apply()
    }
}
