package com.sahad.toolpro

import android.annotation.SuppressLint
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
import androidx.core.app.NotificationCompat

class FloatingToolService : Service() {
    companion object {
        var isServiceRunning = false
        private var instance: FloatingToolService? = null
        private const val CH_ID = "sahad_tool_floating_v2"
        const val ACTION_STOP = "com.sahad.toolpro.STOP_FLOATING"

        fun rehostWebView() {
            instance?.let { s ->
                ToolEngine.attachWebViewTo(s, if (s.isPanelOpen && s.isMonitorTab && s.isSubWebTab) s.wWebContainer else s.bgWebHost)
            }
        }
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var wm: WindowManager
    private lateinit var overlayView: View
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var ballLayout: FrameLayout
    private lateinit var bgWebHost: FrameLayout
    private lateinit var panelLayout: LinearLayout
    private lateinit var widgetHeader: LinearLayout
    private lateinit var tvWidgetStatus: TextView
    private lateinit var btnMin: Button
    private lateinit var btnClose: Button
    private lateinit var btnWMainMonitor: Button
    private lateinit var btnWMainControl: Button
    private lateinit var wMonitorContainer: LinearLayout
    private lateinit var wControlContainer: LinearLayout
    private lateinit var btnWSubLog: Button
    private lateinit var btnWSubWeb: Button
    private lateinit var wWebContainer: FrameLayout
    private lateinit var wLogScrollView: NoJumpScrollView
    private lateinit var wTvLog: TextView
    private lateinit var wEtEmail: EditText
    private lateinit var wEtUsername: EditText
    private lateinit var wEtPassword: EditText
    private lateinit var wBtnStart: Button
    private lateinit var wBtnStop: Button
    private lateinit var wBtnReset: Button
    private lateinit var wEtCode: EditText
    private lateinit var wBtnPasteSubmit: Button
    private lateinit var wBtnCopyKey: Button
    private lateinit var wBtnCopyCookies: Button
    private lateinit var wBtnTgLogin: Button
    private lateinit var wBtnTgAutoBot: Button

    private var isPanelOpen = false
    private var isMonitorTab = false
    private var isSubWebTab = false
    private var lastLogLen = -1
    private val engineListener: () -> Unit = { syncFromEngine() }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("InflateParams", "ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        instance = this
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SahadTool::BgLock").apply {
            try { acquire(30 * 60 * 1000L) } catch (_: Exception) {}
        }
        startFg()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlayView = LayoutInflater.from(this).inflate(R.layout.floating_overlay, null)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else { @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE }
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 260 }

        bindViews(); setupDrag(); setupActions()
        wm.addView(overlayView, params)
        ToolEngine.attachWebViewTo(this, bgWebHost)
        ToolEngine.addListener(engineListener)
        syncFromEngine()
        val codeReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                val code = i?.getStringExtra(TelegramBridgeActivity.EXTRA_CODE) ?: return
                wEtCode.setText(code)
                ToolEngine.submitCode(this@FloatingToolService, code) { wEtCode.setText("") }
            }
        }
        registerReceiver(codeReceiver, IntentFilter(TelegramBridgeActivity.ACTION_CODE_FOUND))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) stopSelf()
        return START_STICKY
    }

    private fun startFg() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CH_ID, "Sahad Bubble", NotificationManager.IMPORTANCE_DEFAULT).apply {
                setSound(null, null); enableVibration(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val spi = PendingIntent.getService(this, 1, Intent(this, FloatingToolService::class.java).apply { action = ACTION_STOP }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notif = NotificationCompat.Builder(this, CH_ID)
            .setContentTitle("Sahad Tool Pro Active").setContentText("Running in background")
            .setSmallIcon(R.mipmap.ic_launcher).setContentIntent(pi).addAction(0, "Stop Bubble", spi)
            .setSilent(true).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) startForeground(1001, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1001, notif)
    }

    private fun bindViews() {
        ballLayout = overlayView.findViewById(R.id.ballLayout); bgWebHost = overlayView.findViewById(R.id.bgWebHost)
        panelLayout = overlayView.findViewById(R.id.panelLayout); widgetHeader = overlayView.findViewById(R.id.widgetHeader)
        tvWidgetStatus = overlayView.findViewById(R.id.tvWidgetStatus); btnMin = overlayView.findViewById(R.id.btnMinimizeWidget)
        btnClose = overlayView.findViewById(R.id.btnCloseWidget); btnWMainMonitor = overlayView.findViewById(R.id.btnWMainMonitor)
        btnWMainControl = overlayView.findViewById(R.id.btnWMainControl); wMonitorContainer = overlayView.findViewById(R.id.wMonitorContainer)
        wControlContainer = overlayView.findViewById(R.id.wControlContainer); btnWSubLog = overlayView.findViewById(R.id.btnWSubLog)
        btnWSubWeb = overlayView.findViewById(R.id.btnWSubWeb); wWebContainer = overlayView.findViewById(R.id.wWebContainer)
        wLogScrollView = overlayView.findViewById(R.id.wLogScrollView); wTvLog = overlayView.findViewById(R.id.wTvLog)
        wEtEmail = overlayView.findViewById(R.id.wEtEmail); wEtUsername = overlayView.findViewById(R.id.wEtUsername)
        wEtPassword = overlayView.findViewById(R.id.wEtPassword); wBtnStart = overlayView.findViewById(R.id.wBtnStart)
        wBtnStop = overlayView.findViewById(R.id.wBtnStop); wBtnReset = overlayView.findViewById(R.id.wBtnReset)
        wEtCode = overlayView.findViewById(R.id.wEtCode); wBtnPasteSubmit = overlayView.findViewById(R.id.wBtnPasteSubmit)
        wBtnCopyKey = overlayView.findViewById(R.id.wBtnCopyKey); wBtnCopyCookies = overlayView.findViewById(R.id.wBtnCopyCookies)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupDrag() {
        var ix = 0; var iy = 0; var tx = 0f; var ty = 0f; var mv = false
        ballLayout.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix = params.x; iy = params.y; tx = e.rawX; ty = e.rawY; mv = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - tx).toInt(); val dy = (e.rawY - ty).toInt()
                    if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) mv = true
                    params.x = ix + dx; params.y = iy + dy; wm.updateViewLayout(overlayView, params); true
                }
                MotionEvent.ACTION_UP -> { if (!mv) openPanel(); true }
                else -> false
            }
        }
        widgetHeader.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix = params.x; iy = params.y; tx = e.rawX; ty = e.rawY; true }
                MotionEvent.ACTION_MOVE -> { params.x = ix + (e.rawX - tx).toInt(); params.y = iy + (e.rawY - ty).toInt(); wm.updateViewLayout(overlayView, params); true }
                else -> false
            }
        }
        wLogScrollView.setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
    }

    private fun openPanel() {
        isPanelOpen = true; ballLayout.visibility = View.GONE; panelLayout.visibility = View.VISIBLE
        params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        // Open Control tab first (not Live Log!)
        showControlMainTab()
        if (wEtEmail.text.isNullOrEmpty() && ToolEngine.savedEmail.isNotEmpty()) wEtEmail.setText(ToolEngine.savedEmail)
        if (wEtUsername.text.isNullOrEmpty() && ToolEngine.savedUsername.isNotEmpty()) wEtUsername.setText(ToolEngine.savedUsername)
        if (wEtPassword.text.isNullOrEmpty() && ToolEngine.savedPassword.isNotEmpty()) wEtPassword.setText(ToolEngine.savedPassword)
        syncFromEngine()
    }

    private fun minimizeToBall() {
        isPanelOpen = false; panelLayout.visibility = View.GONE; ballLayout.visibility = View.VISIBLE
        params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        ToolEngine.attachWebViewTo(this, bgWebHost)
    }

    private fun showControlMainTab() {
        isMonitorTab = false
        wControlContainer.bringToFront()
        btnWMainControl.setBackgroundResource(R.drawable.btn_primary); btnWMainControl.setTextColor(Color.WHITE)
        btnWMainMonitor.setBackgroundResource(R.drawable.btn_dark); btnWMainMonitor.setTextColor(Color.parseColor("#D1D5DB"))
        ToolEngine.attachWebViewTo(this, bgWebHost)
    }

    private fun showMonitorMainTab() {
        isMonitorTab = true
        wMonitorContainer.bringToFront()
        btnWMainMonitor.setBackgroundResource(R.drawable.btn_primary); btnWMainMonitor.setTextColor(Color.WHITE)
        btnWMainControl.setBackgroundResource(R.drawable.btn_dark); btnWMainControl.setTextColor(Color.parseColor("#D1D5DB"))
        // Always open Live Log first when entering Monitor tab
        showSubLogTab()
    }

    private fun showSubLogTab() {
        isSubWebTab = false
        wLogScrollView.bringToFront()
        btnWSubLog.setBackgroundResource(R.drawable.btn_primary); btnWSubLog.setTextColor(Color.WHITE)
        btnWSubWeb.setBackgroundResource(R.drawable.btn_dark); btnWSubWeb.setTextColor(Color.parseColor("#D1D5DB"))
        ToolEngine.attachWebViewTo(this, bgWebHost)
    }

    private fun showSubWebTab() {
        isSubWebTab = true
        ToolEngine.attachWebViewTo(this, wWebContainer)
        wWebContainer.bringToFront()
        btnWSubWeb.setBackgroundResource(R.drawable.btn_primary); btnWSubWeb.setTextColor(Color.WHITE)
        btnWSubLog.setBackgroundResource(R.drawable.btn_dark); btnWSubLog.setTextColor(Color.parseColor("#D1D5DB"))
    }

    private fun setupActions() {
        btnMin.setOnClickListener { minimizeToBall() }
        btnClose.setOnClickListener { stopSelf() }
        btnWMainMonitor.setOnClickListener { showMonitorMainTab() }
        btnWMainControl.setOnClickListener { showControlMainTab() }
        btnWSubLog.setOnClickListener { showSubLogTab() }
        btnWSubWeb.setOnClickListener { showSubWebTab() }
        wBtnStart.setOnClickListener { ToolEngine.startLogin(this, wEtEmail.text.toString(), wEtUsername.text.toString(), wEtPassword.text.toString()) }
        wBtnStop.setOnClickListener { ToolEngine.stopByUser() }
        wBtnReset.setOnClickListener { ToolEngine.resetSession(this); wEtCode.setText("") }
        wBtnPasteSubmit.setOnClickListener { ToolEngine.submitCode(this, wEtCode.text.toString()) { wEtCode.setText("") } }
        wBtnCopyKey.setOnClickListener { if (ToolEngine.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("2FA Key", ToolEngine.extractedKey) else ToolEngine.toast("No Key yet") }
        wBtnCopyCookies.setOnClickListener { ToolEngine.extractCookiesNow(); if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else ToolEngine.toast("No cookies yet") }
        wBtnTgLogin.setOnClickListener {
            startActivity(Intent(this, TelegramBridgeActivity::class.java).apply {
                putExtra(TelegramBridgeActivity.EXTRA_MODE, TelegramBridgeActivity.MODE_LOGIN)
            })
        }
        wBtnTgAutoBot.setOnClickListener {
            startActivity(Intent(this, TelegramBridgeActivity::class.java).apply {
                putExtra(TelegramBridgeActivity.EXTRA_MODE, TelegramBridgeActivity.MODE_AUTO)
            })
        }
    }

    private fun syncFromEngine() {
        tvWidgetStatus.text = "Sahad ${ToolEngine.statusText}"
        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) {
            lastLogLen = fl.length
            val child = wLogScrollView.getChildAt(0)
            val atBottom = child == null || (child.bottom <= wLogScrollView.height + wLogScrollView.scrollY + 80)
            wTvLog.text = fl.ifEmpty { "Ready." }
            if (atBottom) {
                wLogScrollView.post {
                    val c = wLogScrollView.getChildAt(0)
                    if (c != null) wLogScrollView.scrollTo(0, (c.bottom - wLogScrollView.height).coerceAtLeast(0))
                }
            }
        }
    }

    override fun onDestroy() {
        isServiceRunning = false
        if (instance === this) instance = null
        try { if (wakeLock?.isHeld == true) wakeLock?.release() } catch (_: Exception) {}
        ToolEngine.removeListener(engineListener)
        try { wm.removeView(overlayView) } catch (_: Exception) {}
        super.onDestroy()
    }
}
