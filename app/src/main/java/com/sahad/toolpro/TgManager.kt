package com.sahad.toolpro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.*

object TgManager {
    val tg1 = TgSession(1)
    val tg2 = TgSession(2)

    private lateinit var appCtx: Context
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val slotJobs = HashMap<Int, Job>()

    // কোন X Slot কোন TG ব্যবহার করবে (ডিফল্ট: Slot 0 -> TG 1, Slot 1 -> TG 2)
    var slot1TgIndex = 1
    var slot2TgIndex = 2
    var autoTgSlot1 = false
    var autoTgSlot2 = false

    fun init(ctx: Context) {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        tg1.init(appCtx)
        tg2.init(appCtx)
    }

    fun session(tgIdx: Int): TgSession = if (tgIdx == 2) tg2 else tg1

    fun tgIndexForSlot(slot: Int): Int = if (slot == 1) slot2TgIndex else slot1TgIndex

    fun isReady(tgIdx: Int): Boolean = session(tgIdx).stage == TgSession.AuthStage.READY

    fun isAutoEnabledForSlot(slot: Int): Boolean = if (slot == 1) autoTgSlot2 else autoTgSlot1

    fun setAutoForSlot(slot: Int, enabled: Boolean) {
        if (slot == 1) autoTgSlot2 = enabled else autoTgSlot1 = enabled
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
                // Login, Password, Email আলাদাভাবে ক্লিপবোর্ড হিস্ট্রিতে কপি করা
                copyClip("Login", creds.login)
                delay(120)
                copyClip("Password", creds.password)
                delay(120)
                copyClip("Email", creds.email)
                ToolEngine.appendLog("📋 [S${slot + 1}] Auto-filled & copied Login/Pass/Email!")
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
}
