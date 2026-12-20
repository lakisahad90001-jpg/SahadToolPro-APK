package com.sahad.toolpro

import android.content.*
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

object ToolEngine {
    val slot0 = XSlotEngine(0)
    val slot1 = XSlotEngine(1)

    var dualMode = false
    private lateinit var appCtx: Context
    private val handler = Handler(Looper.getMainLooper())
    private val listeners = LinkedHashSet<() -> Unit>()

    var pendingFileCallback: ValueCallback<Array<Uri>>? = null
    var onLaunchFileChooser: ((Intent) -> Unit)? = null
    val logBuffer = StringBuilder("Ready. Use Start Login or 📝 Sign Up tab.\n")

    fun slot(idx: Int): XSlotEngine = if (idx == 1) slot1 else slot0

    val isRunning: Boolean get() = slot0.isRunning || (dualMode && slot1.isRunning)
    val statusText: String get() = slot0.statusText
    val completedCount: Int get() = slot0.completedCount + slot1.completedCount
    val savedEmail: String get() = slot0.savedEmail
    val savedUsername: String get() = slot0.savedUsername
    val savedPassword: String get() = slot0.savedPassword
    val extractedKey: String get() = slot0.extractedKey
    val extractedCookies: String get() = slot0.extractedCookies

    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }
    fun notifyListenersPublic() { handler.post { for (l in listeners.toList()) l.invoke() } }

    fun ensureWebView(ctx: Context): WebView {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        TgManager.init(appCtx)
        return slot0.ensureWebView(ctx)
    }

    fun attachWebViewTo(ctx: Context, container: ViewGroup) = slot0.attachWebViewTo(ctx, container)
    fun openXSignUp(ctx: Context, forceReload: Boolean = false) = slot0.openXSignUp(ctx, forceReload)
    fun openXLoginPage(ctx: Context) = slot0.openXLoginPage(ctx)
    fun goBackX(ctx: Context) = slot0.goBackX(ctx)
    fun reloadXPage(ctx: Context) = slot0.reloadXPage(ctx)
    fun autoPickAdultDob(ctx: Context) = slot0.autoPickAdultDob(ctx)
    fun startLogin(ctx: Context, email: String, username: String, password: String) = slot0.startLogin(ctx, email, username, password)
    fun start2faFlow(ctx: Context, tfaPass: String) = slot0.start2faFlow(ctx, tfaPass)
    fun submitCode(ctx: Context, rawCode: String, onClear: () -> Unit) = slot0.submitCode(ctx, rawCode, onClear)
    fun generateAndSubmitTotp(ctx: Context, manualKey: String) = slot0.generateAndSubmitTotp(ctx, manualKey)
    fun extractCookiesNow(): String = slot0.extractCookiesNow()
    fun saveFilesToDownloads(ctx: Context, manualKey: String) = slot0.saveFilesToDownloads(ctx, manualKey)
    fun resetSession(ctx: Context) = slot0.resetSession(ctx)
    fun stopByUser() { slot0.stopByUser(); if (dualMode) slot1.stopByUser() }

    fun clearAllData(ctx: Context, openSignUpAfter: Boolean = false) {
        logBuffer.clear()
        slot0.clearAllData(ctx, openSignUpAfter)
        if (dualMode) slot1.clearAllData(ctx, openSignUpAfter)
    }

    fun copyToClipboard(label: String, text: String) {
        if (!::appCtx.isInitialized) return
        val cb = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
        toast("$label copied!")
    }

    fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        logBuffer.append("[$time] $msg\n")
        if (logBuffer.length > 16000) logBuffer.delete(0, logBuffer.length - 12000)
        notifyListenersPublic()
    }

    fun toast(msg: String) {
        if (::appCtx.isInitialized) handler.post { Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show() }
    }
}
