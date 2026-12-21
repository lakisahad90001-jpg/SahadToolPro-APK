package com.sahad.toolpro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.*

object TgManager {
    val tg1 = TgSession(1)
    val tg2 = TgSession(2)

    private lateinit var appCtx: Context
    private var initialized = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val slotJobs = HashMap<Int, Job>()

    var slot1TgIndex = 1
        set(value) {
            field = value
            savePref("tg_s1", value)
        }
    var slot2TgIndex = 2
        set(value) {
            field = value
            savePref("tg_s2", value)
        }
    var autoTgSlot1 = false
        private set
    var autoTgSlot2 = false
        private set
    var lastGeneratedName = ""
        private set

    fun init(ctx: Context) {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        if (!initialized) {
            initialized = true
            val p = appCtx.getSharedPreferences("tg_manager_prefs", Context.MODE_PRIVATE)
            slot1TgIndex = p.getInt("tg_s1", 1).coerceIn(1, 2)
            slot2TgIndex = p.getInt("tg_s2", 2).coerceIn(1, 2)
            autoTgSlot1 = p.getBoolean("auto_0", false)
            autoTgSlot2 = p.getBoolean("auto_1", false)
            ToolEngine.dualMode = p.getBoolean("dual_mode", false)
        }
        tg1.init(appCtx)
        tg2.init(appCtx)
    }

    private fun savePref(key: String, value: Int) {
        if (!::appCtx.isInitialized) return
        appCtx.getSharedPreferences("tg_manager_prefs", Context.MODE_PRIVATE)
            .edit().putInt(key, value).apply()
    }

    fun saveDualMode(enabled: Boolean) {
        if (!::appCtx.isInitialized) return
        appCtx.getSharedPreferences("tg_manager_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("dual_mode", enabled).apply()
    }

    fun session(tgIdx: Int): TgSession = if (tgIdx == 2) tg2 else tg1
    fun tgIndexForSlot(slot: Int): Int = if (slot == 1) slot2TgIndex else slot1TgIndex
    fun isReady(tgIdx: Int): Boolean = session(tgIdx).stage == TgSession.AuthStage.READY
    fun isAutoEnabledForSlot(slot: Int): Boolean = if (slot == 1) autoTgSlot2 else autoTgSlot1

    fun setAutoForSlot(slot: Int, enabled: Boolean) {
        if (slot == 1) autoTgSlot2 = enabled else autoTgSlot1 = enabled
        if (::appCtx.isInitialized) {
            appCtx.getSharedPreferences("tg_manager_prefs", Context.MODE_PRIVATE)
                .edit().putBoolean("auto_$slot", enabled).apply()
        }
    }

    private fun copyClip(label: String, text: String) {
        if (!::appCtx.isInitialized || text.isEmpty()) return
        val cb = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun runGetEmail(slot: Int, onCreds: (ParsedBotCreds) -> Unit) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) {
            ToolEngine.toast("TG $tgIdx কানেক্ট করা নেই! আগে TG Connect থেকে লগইন করুন।")
            return
        }
        slotJobs[slot]?.cancel()
        slotJobs[slot] = scope.launch {
            try {
                s.resetTaskGuards()
                val creds = s.runGetEmailFlow { ToolEngine.appendLog(it) }
                lastGeneratedName = creds.name
                copyClip("Email", creds.email)
                delay(120)
                copyClip("Password", creds.password)
                delay(120)
                copyClip("Login", creds.login)
                delay(120)
                copyClip("Name", creds.name)
                ToolEngine.appendLog("🇺🇸 [S${slot + 1}] Name: ${creds.name}")
                ToolEngine.appendLog("📋 [S${slot + 1}] Copied Email/Pass/Login/Name & filled boxes!")
                onCreds(creds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Get Email: ${e.message}")
                ToolEngine.toast("Get Email failed: ${e.message}")
            }
        }
    }

    fun runGetCode(slot: Int, onCode: (String) -> Unit) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) {
            ToolEngine.toast("TG $tgIdx কানেক্ট করা নেই!")
            return
        }
        slotJobs[slot]?.cancel()
        slotJobs[slot] = scope.launch {
            try {
                val code = s.runGetCodeFlow { ToolEngine.appendLog(it) }
                copyClip("OTP Code", code)
                ToolEngine.appendLog("📋 [S${slot + 1}] Copied 6-digit Code: $code")
                onCode(code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Get Code: ${e.message}")
                ToolEngine.toast("Get Code failed: ${e.message}")
            }
        }
    }

    fun runCustomButton(slot: Int, btn: CustomBotButton, onCode: ((String) -> Unit)? = null) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) {
            ToolEngine.toast("TG $tgIdx কানেক্ট করা নেই!")
            return
        }
        slotJobs[slot]?.cancel()
        slotJobs[slot] = scope.launch {
            try {
                val code = s.runCustomFlow(btn.steps, btn.readsCode) { ToolEngine.appendLog(it) }
                if (!code.isNullOrBlank()) {
                    copyClip(btn.label, code)
                    ToolEngine.appendLog("📋 [${btn.label}] Copied Code: $code")
                    onCode?.invoke(code)
                } else {
                    ToolEngine.toast("${btn.label} Done!")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] ${btn.label}: ${e.message}")
                ToolEngine.toast("${btn.label} failed: ${e.message}")
            }
        }
    }

    fun runGetExtraEmailCode(slot: Int, onCode: (String) -> Unit) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) return
        scope.launch {
            try {
                val code = s.runGetExtraEmailCodeFlow { ToolEngine.appendLog(it) }
                copyClip("Extra Email Code", code)
                ToolEngine.appendLog("📩 [S${slot + 1}] Extra 2FA Email Code: $code")
                onCode(code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Extra Email Code: ${e.message}")
            }
        }
    }

    fun send2faKey(slot: Int, key: String) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) return
        scope.launch {
            try {
                s.send2faKeyOnce(key) { ToolEngine.appendLog(it) }
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Send Key: ${e.message}")
            }
        }
    }

    fun sendCookiesAndRegister(slot: Int, cookies: String) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) return
        scope.launch {
            try {
                s.waitCookiePromptSendAndRegister(cookies) { ToolEngine.appendLog(it) }
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Cookie/Reg: ${e.message}")
            }
        }
    }

    fun sendKeyThenCookiesAndRegister(slot: Int, key: String, cookies: String) {
        val tgIdx = tgIndexForSlot(slot)
        val s = session(tgIdx)
        if (s.stage != TgSession.AuthStage.READY) return
        scope.launch {
            try {
                if (key.isNotBlank()) {
                    s.send2faKeyOnce(key) { ToolEngine.appendLog(it) }
                    delay(800)
                }
                if (cookies.isNotBlank()) {
                    s.waitCookiePromptSendAndRegister(cookies) { ToolEngine.appendLog(it) }
                }
            } catch (e: Exception) {
                ToolEngine.appendLog("❌ [TG$tgIdx] Key/Cookie/Reg: ${e.message}")
            }
        }
    }
}
