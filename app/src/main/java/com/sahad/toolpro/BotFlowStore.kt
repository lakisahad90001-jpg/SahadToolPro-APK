package com.sahad.toolpro

import android.content.Context
import org.json.JSONArray

object BotFlowStore {
    private val DEFAULT_EMAIL = listOf("Tasks", "0.0350", "Create Twitter", "Start")
    private val DEFAULT_CODE = listOf("Get Code")
    private val DEFAULT_EXTRA = listOf("Get extra 2FA code from email")
    private const val DEFAULT_REG = "Account Registered"
    private const val DEFAULT_COOKIE_PROMPT = "send the account"

    private var initialized = false
    private lateinit var appCtx: Context

    val emailSteps = mutableListOf<String>()
    val codeSteps = mutableListOf<String>()
    val extraEmailSteps = mutableListOf<String>()
    var registeredStep: String = DEFAULT_REG
    var cookiePromptKeyword: String = DEFAULT_COOKIE_PROMPT

    @Synchronized
    fun init(ctx: Context) {
        if (initialized) return
        appCtx = ctx.applicationContext
        initialized = true
        val p = appCtx.getSharedPreferences("bot_flow_prefs", Context.MODE_PRIVATE)
        loadList(p.getString("email_steps", null), emailSteps, DEFAULT_EMAIL)
        loadList(p.getString("code_steps", null), codeSteps, DEFAULT_CODE)
        loadList(p.getString("extra_steps", null), extraEmailSteps, DEFAULT_EXTRA)
        registeredStep = p.getString("reg_step", null)?.takeIf { it.isNotBlank() } ?: DEFAULT_REG
        cookiePromptKeyword = p.getString("cookie_prompt", null)?.takeIf { it.isNotBlank() } ?: DEFAULT_COOKIE_PROMPT
    }

    private fun loadList(json: String?, target: MutableList<String>, fallback: List<String>) {
        target.clear()
        if (!json.isNullOrBlank()) {
            try {
                val arr = JSONArray(json)
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i).trim()
                    if (s.isNotEmpty()) target.add(s)
                }
            } catch (_: Exception) {}
        }
        if (target.isEmpty()) target.addAll(fallback)
    }

    @Synchronized
    fun save() {
        if (!initialized) return
        val p = appCtx.getSharedPreferences("bot_flow_prefs", Context.MODE_PRIVATE)
        p.edit()
            .putString("email_steps", JSONArray(emailSteps).toString())
            .putString("code_steps", JSONArray(codeSteps).toString())
            .putString("extra_steps", JSONArray(extraEmailSteps).toString())
            .putString("reg_step", registeredStep.trim().ifBlank { DEFAULT_REG })
            .putString("cookie_prompt", cookiePromptKeyword.trim().ifBlank { DEFAULT_COOKIE_PROMPT })
            .apply()
    }

    @Synchronized
    fun resetDefaults() {
        emailSteps.clear(); emailSteps.addAll(DEFAULT_EMAIL)
        codeSteps.clear(); codeSteps.addAll(DEFAULT_CODE)
        extraEmailSteps.clear(); extraEmailSteps.addAll(DEFAULT_EXTRA)
        registeredStep = DEFAULT_REG
        cookiePromptKeyword = DEFAULT_COOKIE_PROMPT
        save()
    }

    @Synchronized fun snapshotEmailSteps(): List<String> = emailSteps.toList()
    @Synchronized fun snapshotCodeSteps(): List<String> = codeSteps.toList()
    @Synchronized fun snapshotExtraSteps(): List<String> = extraEmailSteps.toList()
}
