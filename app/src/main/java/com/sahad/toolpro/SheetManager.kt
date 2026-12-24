package com.sahad.toolpro

import android.content.Context
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object SheetManager {
    private lateinit var appCtx: Context
    private var initialized = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    var sheetUrl: String = ""
        private set
    var autoSendSheet: Boolean = false
        private set
    var autoSendBotEnd: Boolean = true
        private set

    fun init(ctx: Context) {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        if (initialized) return
        initialized = true
        val p = appCtx.getSharedPreferences("sheet_prefs", Context.MODE_PRIVATE)
        sheetUrl = p.getString("sheet_url", "") ?: ""
        autoSendSheet = p.getBoolean("auto_sheet", false)
        autoSendBotEnd = p.getBoolean("auto_bot_end", true)
    }

    fun saveSettings(url: String, sheetOn: Boolean, botEndOn: Boolean) {
        sheetUrl = url.trim()
        autoSendSheet = sheetOn
        autoSendBotEnd = botEndOn
        if (!::appCtx.isInitialized) return
        appCtx.getSharedPreferences("sheet_prefs", Context.MODE_PRIVATE).edit()
            .putString("sheet_url", sheetUrl)
            .putBoolean("auto_sheet", autoSendSheet)
            .putBoolean("auto_bot_end", autoSendBotEnd)
            .apply()
    }

    fun setAutoSheet(enabled: Boolean) = saveSettings(sheetUrl, enabled, autoSendBotEnd)
    fun setAutoBotEnd(enabled: Boolean) = saveSettings(sheetUrl, autoSendSheet, enabled)

    fun extractAuthToken(fullCookies: String): String {
        for (part in fullCookies.split(";")) {
            val t = part.trim()
            if (t.startsWith("auth_token=")) {
                return t.substringAfter("auth_token=").trim()
            }
        }
        return ""
    }

    fun sendRow(
        slotIndex: Int,
        username: String,
        password: String,
        twoFaKey: String,
        fullCookies: String,
        isManual: Boolean = false
    ) {
        val urlStr = sheetUrl.trim()
        if (urlStr.isEmpty()) {
            if (isManual) ToolEngine.toast("আগে ⚙️ Settings থেকে Google Sheet URL দিন!")
            else ToolEngine.appendLog("⚠️ [S${slotIndex + 1}] Sheet URL empty, skipped.")
            return
        }
        val tokenOnly = extractAuthToken(fullCookies)
        val payload = JSONObject().apply {
            put("username", username)
            put("password", password)
            put("twofa_key", twoFaKey)
            put("token", tokenOnly)
            put("cookie", fullCookies)
        }.toString()

        scope.launch {
            try {
                val respText = postToAppsScript(urlStr, payload)
                ToolEngine.appendLog("📊 [S${slotIndex + 1}] Sent to Google Sheet! ($username)")
                if (isManual) ToolEngine.toast("Sent to Google Sheet!")
                if (respText.contains("\"ok\":false")) {
                    ToolEngine.appendLog("⚠️ Sheet response: ${respText.take(80)}")
                }
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [S${slotIndex + 1}] Sheet error: ${e.message}")
                if (isManual) ToolEngine.toast("Sheet Error: ${e.message}")
            }
        }
    }

    private fun postToAppsScript(urlStr: String, jsonBody: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            doOutput = true
            instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code in 300..399) {
            val loc = conn.getHeaderField("Location")
            conn.disconnect()
            if (!loc.isNullOrBlank()) {
                val conn2 = (URL(loc).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15000
                    readTimeout = 15000
                }
                val c2 = conn2.responseCode
                val body2 = (if (c2 < 400) conn2.inputStream else conn2.errorStream)
                    ?.bufferedReader()?.readText() ?: ""
                conn2.disconnect()
                if (c2 !in 200..299) error("HTTP $c2")
                return body2
            }
        }
        val body = (if (code < 400) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.readText() ?: ""
        conn.disconnect()
        if (code !in 200..299) error("HTTP $code ${body.take(50)}")
        return body
    }
}
