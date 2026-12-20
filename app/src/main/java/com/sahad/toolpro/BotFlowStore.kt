package com.sahad.toolpro

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CustomBotButton(
    val id: String,
    val label: String,
    val steps: List<String>,
    val readsCode: Boolean
)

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
    val customButtons = mutableListOf<CustomBotButton>()
    var registeredStep: String = DEFAULT_REG
    var cookiePromptKeyword: String = DEFAULT_COOKIE_PROMPT

    private val listeners = LinkedHashSet<() -> Unit>()
    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }
    private fun notifyChanged() { for (l in listeners.toList()) l.invoke() }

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
        loadCustomButtons(p.getString("custom_buttons", null))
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

    private fun loadCustomButtons(json: String?) {
        customButtons.clear()
        if (json.isNullOrBlank()) return
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id").ifBlank { UUID.randomUUID().toString() }
                val label = o.optString("label").trim()
                val readsCode = o.optBoolean("readsCode", false)
                val stepsArr = o.optJSONArray("steps") ?: JSONArray()
                val steps = mutableListOf<String>()
                for (j in 0 until stepsArr.length()) {
                    val s = stepsArr.optString(j).trim()
                    if (s.isNotEmpty()) steps.add(s)
                }
                if (label.isNotEmpty() && steps.isNotEmpty()) {
                    customButtons.add(CustomBotButton(id, label, steps, readsCode))
                }
            }
        } catch (_: Exception) {}
    }

    @Synchronized
    fun save() {
        if (!initialized) return
        val cArr = JSONArray()
        for (b in customButtons) {
            cArr.put(JSONObject().apply {
                put("id", b.id)
                put("label", b.label)
                put("readsCode", b.readsCode)
                put("steps", JSONArray(b.steps))
            })
        }
        val p = appCtx.getSharedPreferences("bot_flow_prefs", Context.MODE_PRIVATE)
        p.edit()
            .putString("email_steps", JSONArray(emailSteps).toString())
            .putString("code_steps", JSONArray(codeSteps).toString())
            .putString("extra_steps", JSONArray(extraEmailSteps).toString())
            .putString("reg_step", registeredStep.trim().ifBlank { DEFAULT_REG })
            .putString("cookie_prompt", cookiePromptKeyword.trim().ifBlank { DEFAULT_COOKIE_PROMPT })
            .putString("custom_buttons", cArr.toString())
            .apply()
        notifyChanged()
    }

    @Synchronized
    fun addCustomButton(label: String, steps: List<String>, readsCode: Boolean) {
        val cleanSteps = steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (label.isBlank() || cleanSteps.isEmpty()) return
        customButtons.add(CustomBotButton(UUID.randomUUID().toString(), label.trim(), cleanSteps, readsCode))
        save()
    }

    @Synchronized
    fun removeCustomButton(index: Int) {
        if (index in customButtons.indices) {
            customButtons.removeAt(index)
            save()
        }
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
    @Synchronized fun snapshotCustomButtons(): List<CustomBotButton> = customButtons.toList()
}
