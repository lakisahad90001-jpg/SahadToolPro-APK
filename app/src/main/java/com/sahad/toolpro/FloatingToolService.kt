package com.sahad.toolpro

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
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
                val showW1 = s.isPanelOpen && s.isMonitorTab && s.activeWebSlot == 0
                val showW2 = s.isPanelOpen && s.isMonitorTab && s.activeWebSlot == 1 && ToolEngine.dualMode
                ToolEngine.slot0.attachWebViewTo(s, if (showW1) s.wWebContainer else s.bgWebHost)
                if (ToolEngine.dualMode) {
                    ToolEngine.slot1.attachWebViewTo(s, if (showW2) s.wWebContainer else s.bgWebHost2)
                }
            }
        }
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var wm: WindowManager
    private lateinit var overlayView: View
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var ballLayout: FrameLayout
    private lateinit var ivFloatingBall: ImageView
    private lateinit var bgWebHost: FrameLayout
    private lateinit var bgWebHost2: FrameLayout
    private lateinit var panelLayout: LinearLayout
    private lateinit var widgetHeader: LinearLayout
    private lateinit var tvWidgetStatus: TextView
    private lateinit var btnWMode: Button
    private lateinit var btnMin: Button
    private lateinit var btnClose: Button
    private lateinit var btnWMainMonitor: Button
    private lateinit var btnWMainControl: Button
    private lateinit var wMonitorContainer: LinearLayout
    private lateinit var wControlContainer: ScrollView
    private lateinit var btnWSubLog: Button
    private lateinit var btnWSubWeb: Button
    private lateinit var btnWSubWeb2: Button
    private lateinit var wWebContainer: FrameLayout
    private lateinit var wLogScrollView: NoJumpScrollView
    private lateinit var wTvLog: TextView

    private lateinit var wBtnTgConnect: Button
    private lateinit var wBtnTgSwitch: Button
    private lateinit var wBtnAutoTg: Button
    private lateinit var wEtEmail: EditText
    private lateinit var wEtUsername: EditText
    private lateinit var wEtPassword: EditText
    private lateinit var wBtnGetEmail: Button
    private lateinit var wBtnGetCode: Button
    private lateinit var wBtnStart: Button
    private lateinit var wBtnStop: Button
    private lateinit var wBtnReset: Button
    private lateinit var wEtCode: EditText
    private lateinit var wBtnPasteSubmit: Button
    private lateinit var wBtnCopyKey: Button
    private lateinit var wBtnCopyCookies: Button

    private lateinit var wSlot2Card: LinearLayout
    private lateinit var wBtnS2Tg: Button
    private lateinit var wBtnS2AutoTg: Button
    private lateinit var wEtEmail2: EditText
    private lateinit var wEtUsername2: EditText
    private lateinit var wEtPassword2: EditText
    private lateinit var wBtnGetEmail2: Button
    private lateinit var wBtnGetCode2: Button
    private lateinit var wBtnStart2: Button
    private lateinit var wBtnStop2: Button
    private lateinit var wBtnReset2: Button
    private lateinit var wEtCode2: EditText
    private lateinit var wBtnPasteSubmit2: Button
    private lateinit var wBtnCopyKey2: Button
    private lateinit var wBtnCopyCookies2: Button

    private var wBtnEndBot: Button? = null
    private var wBtnEndSheet: Button? = null
    private var wCustomBox1: LinearLayout? = null
    private var wCustomBox2: LinearLayout? = null
    private var ballPulseAnim: ObjectAnimator? = null

    private var isPanelOpen = false
    private var isMonitorTab = false
    private var activeWebSlot = -1
    private var lastLogLen = -1
    private val engineListener: () -> Unit = { syncFromEngine() }
    private val flowListener: () -> Unit = { Handler(Looper.getMainLooper()).post { renderCustomButtons() } }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("InflateParams", "ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        instance = this
        TgManager.init(this)
        SheetManager.init(this)
        BotFlowStore.init(this)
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

        bindViews(); injectSheetControls(); setupDrag(); setupActions()
        ivFloatingBall.setImageResource(R.drawable.ic_hacker_mask)
        ballPulseAnim = HackerFx.pulseGlow(ivFloatingBall, 0.85f, 1.06f, 1800L)
        HackerFx.applyPressAnimToButtons(panelLayout)
        wm.addView(overlayView, params)
        ToolEngine.slot0.attachWebViewTo(this, bgWebHost)
        if (ToolEngine.dualMode) ToolEngine.slot1.attachWebViewTo(this, bgWebHost2)
        ToolEngine.addListener(engineListener)
        TgManager.tg1.addListener(engineListener)
        TgManager.tg2.addListener(engineListener)
        BotFlowStore.addListener(flowListener)
        renderCustomButtons()
        syncFromEngine()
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
        ballLayout = overlayView.findViewById(R.id.ballLayout)
        ivFloatingBall = overlayView.findViewById(R.id.ivFloatingBall)
        bgWebHost = overlayView.findViewById(R.id.bgWebHost); bgWebHost2 = overlayView.findViewById(R.id.bgWebHost2)
        panelLayout = overlayView.findViewById(R.id.panelLayout); widgetHeader = overlayView.findViewById(R.id.widgetHeader)
        tvWidgetStatus = overlayView.findViewById(R.id.tvWidgetStatus); btnWMode = overlayView.findViewById(R.id.btnWMode)
        btnMin = overlayView.findViewById(R.id.btnMinimizeWidget); btnClose = overlayView.findViewById(R.id.btnCloseWidget)
        btnWMainMonitor = overlayView.findViewById(R.id.btnWMainMonitor); btnWMainControl = overlayView.findViewById(R.id.btnWMainControl)
        wMonitorContainer = overlayView.findViewById(R.id.wMonitorContainer); wControlContainer = overlayView.findViewById(R.id.wControlContainer)
        btnWSubLog = overlayView.findViewById(R.id.btnWSubLog); btnWSubWeb = overlayView.findViewById(R.id.btnWSubWeb)
        btnWSubWeb2 = overlayView.findViewById(R.id.btnWSubWeb2); wWebContainer = overlayView.findViewById(R.id.wWebContainer)
        wLogScrollView = overlayView.findViewById(R.id.wLogScrollView); wTvLog = overlayView.findViewById(R.id.wTvLog)

        wBtnTgConnect = overlayView.findViewById(R.id.wBtnTgConnect); wBtnTgSwitch = overlayView.findViewById(R.id.wBtnTgSwitch)
        wBtnAutoTg = overlayView.findViewById(R.id.wBtnAutoTg)
        wEtEmail = overlayView.findViewById(R.id.wEtEmail); wEtUsername = overlayView.findViewById(R.id.wEtUsername)
        wEtPassword = overlayView.findViewById(R.id.wEtPassword); wBtnGetEmail = overlayView.findViewById(R.id.wBtnGetEmail)
        wBtnGetCode = overlayView.findViewById(R.id.wBtnGetCode); wBtnStart = overlayView.findViewById(R.id.wBtnStart)
        wBtnStop = overlayView.findViewById(R.id.wBtnStop); wBtnReset = overlayView.findViewById(R.id.wBtnReset)
        wEtCode = overlayView.findViewById(R.id.wEtCode); wBtnPasteSubmit = overlayView.findViewById(R.id.wBtnPasteSubmit)
        wBtnCopyKey = overlayView.findViewById(R.id.wBtnCopyKey); wBtnCopyCookies = overlayView.findViewById(R.id.wBtnCopyCookies)

        wSlot2Card = overlayView.findViewById(R.id.wSlot2Card)
        wBtnS2Tg = overlayView.findViewById(R.id.wBtnS2Tg); wBtnS2AutoTg = overlayView.findViewById(R.id.wBtnS2AutoTg)
        wEtEmail2 = overlayView.findViewById(R.id.wEtEmail2); wEtUsername2 = overlayView.findViewById(R.id.wEtUsername2)
        wEtPassword2 = overlayView.findViewById(R.id.wEtPassword2); wBtnGetEmail2 = overlayView.findViewById(R.id.wBtnGetEmail2)
        wBtnGetCode2 = overlayView.findViewById(R.id.wBtnGetCode2); wBtnStart2 = overlayView.findViewById(R.id.wBtnStart2)
        wBtnStop2 = overlayView.findViewById(R.id.wBtnStop2); wBtnReset2 = overlayView.findViewById(R.id.wBtnReset2)
        wEtCode2 = overlayView.findViewById(R.id.wEtCode2); wBtnPasteSubmit2 = overlayView.findViewById(R.id.wBtnPasteSubmit2)
        wBtnCopyKey2 = overlayView.findViewById(R.id.wBtnCopyKey2); wBtnCopyCookies2 = overlayView.findViewById(R.id.wBtnCopyCookies2)

        val inner = wControlContainer.getChildAt(0) as? LinearLayout
        if (inner != null) {
            val s2Idx = inner.indexOfChild(wSlot2Card).coerceAtLeast(0)
            wCustomBox1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            inner.addView(wCustomBox1, s2Idx)
        }
        wCustomBox2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wSlot2Card.addView(wCustomBox2)
    }

    private fun injectSheetControls() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        fun mkSheetBtn(lbl: String, slot: Int) = Button(this).apply {
            text = lbl; isAllCaps = false; textSize = 10f; setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_green); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(32), 0.9f).apply { leftMargin = d(5) }
            setOnClickListener { ToolEngine.slot(slot).sendToSheetManual(this@FloatingToolService) }
        }

        (wBtnCopyCookies.parent as? LinearLayout)?.addView(mkSheetBtn("📊 Sheet", 0))
        (wBtnCopyCookies2.parent as? LinearLayout)?.addView(mkSheetBtn("📊 Sheet", 1))

        val inner = wControlContainer.getChildAt(0) as? LinearLayout ?: return
        val destRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, d(5))
        }
        wBtnEndBot = Button(this).apply {
            text = "📤 End:Bot"; isAllCaps = false; textSize = 10f; setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(30), 1f).apply { marginEnd = d(4) }
            setOnClickListener {
                SheetManager.setAutoBotEnd(!SheetManager.autoSendBotEnd)
                syncFromEngine()
            }
        }
        wBtnEndSheet = Button(this).apply {
            text = "📊 End:Sheet"; isAllCaps = false; textSize = 10f; setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_dark); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(30), 1f)
            setOnClickListener {
                SheetManager.setAutoSheet(!SheetManager.autoSendSheet)
                syncFromEngine()
            }
        }
        destRow.addView(wBtnEndBot); destRow.addView(wBtnEndSheet)
        inner.addView(destRow, 1)
    }

    private fun renderCustomButtons() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        val list = BotFlowStore.snapshotCustomButtons()

        fun populate(box: LinearLayout?, slotIdx: Int, otpTarget: EditText) {
            box ?: return
            box.removeAllViews()
            if (list.isEmpty()) { box.visibility = View.GONE; return }
            box.visibility = View.VISIBLE
            var row: LinearLayout? = null
            list.forEachIndexed { idx, cb ->
                if (idx % 2 == 0) {
                    row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, d(3), 0, d(3)) }
                    box.addView(row)
                }
                val b = Button(this).apply {
                    text = cb.label; isAllCaps = false; textSize = 10f; setTextColor(Color.parseColor("#00FF9C"))
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#0B1324"))
                        setStroke((1 * dp).toInt(), Color.parseColor("#10B981"))
                        cornerRadius = 7f * dp
                    }
                    setPadding(d(4), 0, d(4), 0); isSingleLine = true
                    layoutParams = LinearLayout.LayoutParams(0, d(30), 1f).apply { if (idx % 2 == 0) marginEnd = d(4) }
                    HackerFx.attachPressAnim(this)
                    setOnClickListener { TgManager.runCustomButton(slotIdx, cb) { code -> otpTarget.setText(code) } }
                }
                row?.addView(b)
            }
            if (list.size % 2 == 1) row?.addView(View(this), LinearLayout.LayoutParams(0, d(30), 1f))
        }

        populate(wCustomBox1, 0, wEtCode)
        populate(wCustomBox2, 1, wEtCode2)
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
        HackerFx.popShow(panelLayout)
        params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        showControlMainTab()
        if (wEtEmail.text.isNullOrEmpty() && ToolEngine.slot0.savedEmail.isNotEmpty()) wEtEmail.setText(ToolEngine.slot0.savedEmail)
        if (wEtUsername.text.isNullOrEmpty() && ToolEngine.slot0.savedUsername.isNotEmpty()) wEtUsername.setText(ToolEngine.slot0.savedUsername)
        if (wEtPassword.text.isNullOrEmpty() && ToolEngine.slot0.savedPassword.isNotEmpty()) wEtPassword.setText(ToolEngine.slot0.savedPassword)
        if (wEtEmail2.text.isNullOrEmpty() && ToolEngine.slot1.savedEmail.isNotEmpty()) wEtEmail2.setText(ToolEngine.slot1.savedEmail)
        if (wEtUsername2.text.isNullOrEmpty() && ToolEngine.slot1.savedUsername.isNotEmpty()) wEtUsername2.setText(ToolEngine.slot1.savedUsername)
        if (wEtPassword2.text.isNullOrEmpty() && ToolEngine.slot1.savedPassword.isNotEmpty()) wEtPassword2.setText(ToolEngine.slot1.savedPassword)
        renderCustomButtons()
        syncFromEngine()
    }

    private fun minimizeToBall() {
        isPanelOpen = false; panelLayout.visibility = View.GONE; ballLayout.visibility = View.VISIBLE
        HackerFx.popShow(ballLayout)
        params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        wm.updateViewLayout(overlayView, params)
        rehostWebView()
    }

    private fun showControlMainTab() {
        isMonitorTab = false; wControlContainer.bringToFront()
        btnWMainControl.setBackgroundResource(R.drawable.btn_primary); btnWMainControl.setTextColor(Color.WHITE)
        btnWMainMonitor.setBackgroundResource(R.drawable.btn_dark); btnWMainMonitor.setTextColor(Color.parseColor("#D1D5DB"))
        rehostWebView()
    }

    private fun showMonitorMainTab() {
        isMonitorTab = true; wMonitorContainer.bringToFront()
        btnWMainMonitor.setBackgroundResource(R.drawable.btn_primary); btnWMainMonitor.setTextColor(Color.WHITE)
        btnWMainControl.setBackgroundResource(R.drawable.btn_dark); btnWMainControl.setTextColor(Color.parseColor("#D1D5DB"))
        showSubLogTab()
    }

    private fun showSubLogTab() {
        activeWebSlot = -1; wLogScrollView.bringToFront()
        btnWSubLog.setBackgroundResource(R.drawable.btn_primary); btnWSubLog.setTextColor(Color.WHITE)
        btnWSubWeb.setBackgroundResource(R.drawable.btn_dark); btnWSubWeb.setTextColor(Color.parseColor("#D1D5DB"))
        btnWSubWeb2.setBackgroundResource(R.drawable.btn_dark); btnWSubWeb2.setTextColor(Color.parseColor("#D1D5DB"))
        rehostWebView()
    }

    private fun showSubWebTab(slot: Int) {
        activeWebSlot = slot; rehostWebView(); wWebContainer.bringToFront()
        btnWSubLog.setBackgroundResource(R.drawable.btn_dark); btnWSubLog.setTextColor(Color.parseColor("#D1D5DB"))
        btnWSubWeb.setBackgroundResource(if (slot == 0) R.drawable.btn_primary else R.drawable.btn_dark)
        btnWSubWeb.setTextColor(if (slot == 0) Color.WHITE else Color.parseColor("#D1D5DB"))
        btnWSubWeb2.setBackgroundResource(if (slot == 1) R.drawable.btn_primary else R.drawable.btn_dark)
        btnWSubWeb2.setTextColor(if (slot == 1) Color.WHITE else Color.parseColor("#D1D5DB"))
    }

    private fun setupActions() {
        btnMin.setOnClickListener { minimizeToBall() }
        btnClose.setOnClickListener { stopSelf() }
        btnWMode.setOnClickListener {
            ToolEngine.dualMode = !ToolEngine.dualMode
            TgManager.saveDualMode(ToolEngine.dualMode)
            if (ToolEngine.dualMode) ToolEngine.slot1.ensureWebView(this)
            else if (activeWebSlot == 1) showSubLogTab()
            rehostWebView(); ToolEngine.notifyListenersPublic()
        }
        btnWMainMonitor.setOnClickListener { showMonitorMainTab() }
        btnWMainControl.setOnClickListener { showControlMainTab() }
        btnWSubLog.setOnClickListener { showSubLogTab() }
        btnWSubWeb.setOnClickListener { showSubWebTab(0) }
        btnWSubWeb2.setOnClickListener { showSubWebTab(1) }

        wBtnTgConnect.setOnClickListener {
            startActivity(Intent(this, TelegramConnectActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); putExtra("tg_index", TgManager.slot1TgIndex)
            })
        }
        wBtnTgSwitch.setOnClickListener { TgManager.slot1TgIndex = if (TgManager.slot1TgIndex == 1) 2 else 1; syncFromEngine() }
        wBtnAutoTg.setOnClickListener { TgManager.setAutoForSlot(0, !TgManager.isAutoEnabledForSlot(0)); syncFromEngine() }
        wBtnS2Tg.setOnClickListener { TgManager.slot2TgIndex = if (TgManager.slot2TgIndex == 1) 2 else 1; syncFromEngine() }
        wBtnS2AutoTg.setOnClickListener { TgManager.setAutoForSlot(1, !TgManager.isAutoEnabledForSlot(1)); syncFromEngine() }

        wBtnGetEmail.setOnClickListener {
            TgManager.runGetEmail(0) { creds ->
                ToolEngine.slot0.savedEmail = creds.email; ToolEngine.slot0.savedUsername = creds.login; ToolEngine.slot0.savedPassword = creds.password
                wEtEmail.setText(creds.email); wEtUsername.setText(creds.login); wEtPassword.setText(creds.password)
                ToolEngine.notifyListenersPublic()
            }
        }
        wBtnGetCode.setOnClickListener { TgManager.runGetCode(0) { code -> wEtCode.setText(code) } }
        wBtnStart.setOnClickListener { ToolEngine.slot0.startLogin(this, wEtEmail.text.toString(), wEtUsername.text.toString(), wEtPassword.text.toString()) }
        wBtnStop.setOnClickListener { ToolEngine.slot0.stopByUser() }
        wBtnReset.setOnClickListener { ToolEngine.slot0.resetSession(this); wEtCode.setText("") }
        wBtnPasteSubmit.setOnClickListener { ToolEngine.slot0.submitCode(this, wEtCode.text.toString()) { wEtCode.setText("") } }
        wBtnCopyKey.setOnClickListener { if (ToolEngine.slot0.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("S1 2FA Key", ToolEngine.slot0.extractedKey) else ToolEngine.toast("No Key yet") }
        wBtnCopyCookies.setOnClickListener { ToolEngine.slot0.extractCookiesNow(); if (ToolEngine.slot0.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("S1 Cookies", ToolEngine.slot0.extractedCookies) else ToolEngine.toast("No cookies yet") }

        wBtnGetEmail2.setOnClickListener {
            TgManager.runGetEmail(1) { creds ->
                ToolEngine.slot1.savedEmail = creds.email; ToolEngine.slot1.savedUsername = creds.login; ToolEngine.slot1.savedPassword = creds.password
                wEtEmail2.setText(creds.email); wEtUsername2.setText(creds.login); wEtPassword2.setText(creds.password)
                ToolEngine.notifyListenersPublic()
            }
        }
        wBtnGetCode2.setOnClickListener { TgManager.runGetCode(1) { code -> wEtCode2.setText(code) } }
        wBtnStart2.setOnClickListener { ToolEngine.slot1.startLogin(this, wEtEmail2.text.toString(), wEtUsername2.text.toString(), wEtPassword2.text.toString()) }
        wBtnStop2.setOnClickListener { ToolEngine.slot1.stopByUser() }
        wBtnReset2.setOnClickListener { ToolEngine.slot1.resetSession(this); wEtCode2.setText("") }
        wBtnPasteSubmit2.setOnClickListener { ToolEngine.slot1.submitCode(this, wEtCode2.text.toString()) { wEtCode2.setText("") } }
        wBtnCopyKey2.setOnClickListener { if (ToolEngine.slot1.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("S2 2FA Key", ToolEngine.slot1.extractedKey) else ToolEngine.toast("No S2 Key yet") }
        wBtnCopyCookies2.setOnClickListener { ToolEngine.slot1.extractCookiesNow(); if (ToolEngine.slot1.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("S2 Cookies", ToolEngine.slot1.extractedCookies) else ToolEngine.toast("No S2 cookies yet") }
    }

    private fun syncFromEngine() {
        tvWidgetStatus.text = if (ToolEngine.dualMode) "S1:${ToolEngine.slot0.statusText} | S2:${ToolEngine.slot1.statusText}" else "Sahad ${ToolEngine.slot0.statusText}"
        btnWMode.text = if (ToolEngine.dualMode) "2x" else "1x"
        btnWMode.setBackgroundResource(if (ToolEngine.dualMode) R.drawable.btn_primary else R.drawable.btn_dark)
        wSlot2Card.visibility = if (ToolEngine.dualMode) View.VISIBLE else View.GONE
        btnWSubWeb2.visibility = if (ToolEngine.dualMode) View.VISIBLE else View.GONE

        val tg1Idx = TgManager.slot1TgIndex
        wBtnTgSwitch.text = if (TgManager.isReady(tg1Idx)) "✓TG$tg1Idx" else "TG $tg1Idx"
        val a1 = TgManager.isAutoEnabledForSlot(0)
        wBtnAutoTg.text = if (a1) "🤖 Auto: ON" else "🤖 Auto: OFF"
        wBtnAutoTg.setBackgroundResource(if (a1) R.drawable.btn_green else R.drawable.btn_dark)

        val tg2Idx = TgManager.slot2TgIndex
        wBtnS2Tg.text = if (TgManager.isReady(tg2Idx)) "✓TG$tg2Idx" else "TG $tg2Idx"
        val a2 = TgManager.isAutoEnabledForSlot(1)
        wBtnS2AutoTg.text = if (a2) "🤖 Auto: ON" else "🤖 Auto: OFF"
        wBtnS2AutoTg.setBackgroundResource(if (a2) R.drawable.btn_green else R.drawable.btn_dark)

        wBtnEndBot?.text = if (SheetManager.autoSendBotEnd) "📤 End:Bot ON" else "📤 End:Bot OFF"
        wBtnEndBot?.setBackgroundResource(if (SheetManager.autoSendBotEnd) R.drawable.btn_primary else R.drawable.btn_dark)
        wBtnEndSheet?.text = if (SheetManager.autoSendSheet) "📊 End:Sheet ON" else "📊 End:Sheet OFF"
        wBtnEndSheet?.setBackgroundResource(if (SheetManager.autoSendSheet) R.drawable.btn_green else R.drawable.btn_dark)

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
        ballPulseAnim?.cancel()
        isServiceRunning = false
        if (instance === this) instance = null
        try { if (wakeLock?.isHeld == true) wakeLock?.release() } catch (_: Exception) {}
        ToolEngine.removeListener(engineListener)
        TgManager.tg1.removeListener(engineListener)
        TgManager.tg2.removeListener(engineListener)
        BotFlowStore.removeListener(flowListener)
        try { wm.removeView(overlayView) } catch (_: Exception) {}
        super.onDestroy()
    }
}
