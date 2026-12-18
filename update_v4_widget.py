import os

res_dir = os.path.expanduser("~/SahadToolAPK/app/src/main")
java_dir = os.path.join(res_dir, "java/com/sahad/toolpro")

manifest_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="Sahad Tool Pro"
        android:largeHeap="true"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|screenLayout|keyboard|keyboardHidden|uiMode"
            android:exported="true"
            android:launchMode="singleTask"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <service
            android:name=".FloatingToolService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="specialUse">
            <property
                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
                android:value="Floating browser automation overlay widget" />
        </service>
    </application>
</manifest>
'''

overlay_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">

    <FrameLayout
        android:id="@+id/ballLayout"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/ball_bg"
        android:padding="4dp">
        <FrameLayout android:id="@+id/bgWebHost" android:layout_width="1dp" android:layout_height="1dp" android:layout_gravity="center" />
        <ImageView android:id="@+id/ivFloatingBall" android:layout_width="match_parent" android:layout_height="match_parent" android:contentDescription="Ball" android:src="@mipmap/ic_launcher" />
    </FrameLayout>

    <LinearLayout
        android:id="@+id/panelLayout"
        android:layout_width="296dp"
        android:layout_height="wrap_content"
        android:background="@drawable/card_bg"
        android:orientation="vertical"
        android:padding="10dp"
        android:visibility="gone">

        <!-- Draggable Header -->
        <LinearLayout
            android:id="@+id/widgetHeader"
            android:layout_width="match_parent"
            android:layout_height="34dp"
            android:layout_marginBottom="6dp"
            android:background="#0B1120"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="8dp">
            <TextView android:id="@+id/tvWidgetStatus" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="Sahad ● READY" android:textColor="#38BDF8" android:textSize="12sp" android:textStyle="bold" />
            <Button android:id="@+id/btnMinimizeWidget" android:layout_width="32dp" android:layout_height="26dp" android:layout_marginEnd="4dp" android:background="@drawable/btn_dark" android:padding="0dp" android:text="➖" android:textColor="#F9FAFB" android:textSize="11sp" />
            <Button android:id="@+id/btnCloseWidget" android:layout_width="32dp" android:layout_height="26dp" android:background="@drawable/btn_gold" android:padding="0dp" android:text="✖" android:textColor="#FFFFFF" android:textSize="11sp" />
        </LinearLayout>

        <!-- Widget Top 2 Main Tabs: Left = Log & Web | Right = Control (Default) -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="34dp" android:layout_marginBottom="8dp" android:orientation="horizontal">
            <Button android:id="@+id/btnWMainMonitor" android:layout_width="0dp" android:layout_height="34dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="📊 Log &amp; Web" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="12sp" android:textStyle="bold" />
            <Button android:id="@+id/btnWMainControl" android:layout_width="0dp" android:layout_height="34dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:padding="0dp" android:text="🛠️ Control" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="12sp" android:textStyle="bold" />
        </LinearLayout>

        <!-- Content Frame -->
        <FrameLayout android:layout_width="match_parent" android:layout_height="310dp">

            <!-- Left Main Tab: Monitor (2 Sub-Tabs: Live Log [First] | WebView [Second]) -->
            <LinearLayout
                android:id="@+id/wMonitorContainer"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:background="#0B1120"
                android:clickable="true"
                android:focusable="true"
                android:orientation="vertical"
                android:padding="6dp">

                <LinearLayout android:layout_width="match_parent" android:layout_height="32dp" android:layout_marginBottom="6dp" android:orientation="horizontal">
                    <Button android:id="@+id/btnWSubLog" android:layout_width="0dp" android:layout_height="30dp" android:layout_marginEnd="4dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:padding="0dp" android:text="📜 Live Log" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="11sp" android:textStyle="bold" />
                    <Button android:id="@+id/btnWSubWeb" android:layout_width="0dp" android:layout_height="30dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🌐 WebView" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="11sp" android:textStyle="bold" />
                </LinearLayout>

                <FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
                    <FrameLayout android:id="@+id/wWebContainer" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#000000" android:clickable="true" android:focusable="true" />
                    <com.sahad.toolpro.NoJumpScrollView android:id="@+id/wLogScrollView" android:layout_width="match_parent" android:layout_height="match_parent" android:background="@drawable/input_bg" android:clickable="true" android:focusable="true" android:nestedScrollingEnabled="true" android:padding="8dp">
                        <TextView android:id="@+id/wTvLog" android:layout_width="match_parent" android:layout_height="wrap_content" android:focusable="false" android:focusableInTouchMode="false" android:fontFamily="monospace" android:text="Ready." android:textColor="#A7F3D0" android:textSize="10.5sp" />
                    </com.sahad.toolpro.NoJumpScrollView>
                </FrameLayout>
            </LinearLayout>

            <!-- Right Main Tab: Control (Default Opening Screen) -->
            <LinearLayout
                android:id="@+id/wControlContainer"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:background="#0B1120"
                android:clickable="true"
                android:focusable="true"
                android:orientation="vertical"
                android:padding="8dp">

                <EditText android:id="@+id/wEtEmail" android:layout_width="match_parent" android:layout_height="38dp" android:layout_marginBottom="6dp" android:background="@drawable/input_bg" android:hint="Email (অথবা নিচে Username)" android:inputType="textEmailAddress" android:paddingHorizontal="10dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="12sp" />
                <EditText android:id="@+id/wEtUsername" android:layout_width="match_parent" android:layout_height="38dp" android:layout_marginBottom="6dp" android:background="@drawable/input_bg" android:hint="Username" android:inputType="text" android:paddingHorizontal="10dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="12sp" />
                <EditText android:id="@+id/wEtPassword" android:layout_width="match_parent" android:layout_height="38dp" android:layout_marginBottom="8dp" android:background="@drawable/input_bg" android:hint="Password" android:inputType="textPassword" android:paddingHorizontal="10dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="12sp" />

                <LinearLayout android:layout_width="match_parent" android:layout_height="36dp" android:layout_marginBottom="10dp" android:orientation="horizontal">
                    <Button android:id="@+id/wBtnStart" android:layout_width="0dp" android:layout_height="36dp" android:layout_marginEnd="6dp" android:layout_weight="1.8" android:background="@drawable/btn_primary" android:padding="0dp" android:text="🚀 Start Login" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="12sp" android:textStyle="bold" />
                    <Button android:id="@+id/wBtnStop" android:layout_width="0dp" android:layout_height="36dp" android:layout_marginEnd="6dp" android:layout_weight="0.8" android:background="@drawable/btn_gold" android:padding="0dp" android:text="🛑" android:textColor="#FFFFFF" android:textSize="12sp" />
                    <Button android:id="@+id/wBtnReset" android:layout_width="0dp" android:layout_height="36dp" android:layout_weight="0.8" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🧹" android:textColor="#D1D5DB" android:textSize="12sp" />
                </LinearLayout>

                <EditText android:id="@+id/wEtCode" android:layout_width="match_parent" android:layout_height="38dp" android:layout_marginBottom="6dp" android:background="@drawable/input_bg" android:hint="OTP Code (ফাঁকা রাখলে অটো পেস্ট)" android:inputType="text" android:paddingHorizontal="10dp" android:singleLine="true" android:textColor="#F9FAFB" android:textColorHint="#6B7280" android:textSize="12sp" />
                <Button android:id="@+id/wBtnPasteSubmit" android:layout_width="match_parent" android:layout_height="38dp" android:layout_marginBottom="10dp" android:background="@drawable/btn_green" android:padding="0dp" android:text="📋 Paste &amp; Submit" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="12sp" android:textStyle="bold" />

                <LinearLayout android:layout_width="match_parent" android:layout_height="36dp" android:orientation="horizontal">
                    <Button android:id="@+id/wBtnCopyKey" android:layout_width="0dp" android:layout_height="36dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🔑 Copy Key" android:textAllCaps="false" android:textColor="#FDE68A" android:textSize="11sp" />
                    <Button android:id="@+id/wBtnCopyCookies" android:layout_width="0dp" android:layout_height="36dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="🍪 Copy Cookie" android:textAllCaps="false" android:textColor="#A7F3D0" android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>
        </FrameLayout>
    </LinearLayout>
</FrameLayout>
'''

with open(os.path.join(res_dir, "AndroidManifest.xml"), "w", encoding="utf-8") as f:
    f.write(manifest_xml)
with open(os.path.join(res_dir, "res/layout/floating_overlay.xml"), "w", encoding="utf-8") as f:
    f.write(overlay_xml)

# Patch ToolEngine.kt for WebView low-RAM renderer protection (RENDERER_PRIORITY_IMPORTANT + onRenderProcessGone)
te_path = os.path.join(java_dir, "ToolEngine.kt")
with open(te_path, "r", encoding="utf-8") as f:
    te = f.read()

old_wv_init = '''        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(wv, true)
        wv.webChromeClient = WebChromeClient()
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (!url.isNullOrEmpty() && isRunning) appendLog("🌐 Loaded: ${url.take(45)}")
            }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) appendLog("⚠️ Load error: ${error?.description}")
            }
        }'''

new_wv_init = '''        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            wv.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
        }
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(wv, true)
        wv.webChromeClient = WebChromeClient()
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (!url.isNullOrEmpty() && isRunning) appendLog("🌐 Loaded: ${url.take(45)}")
            }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) appendLog("⚠️ Load error: ${error?.description}")
            }
            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                appendLog("⚠️ Low RAM renderer reset, recovering...")
                val p = webView?.parent as? ViewGroup
                p?.removeView(webView)
                try { webView?.destroy() } catch (_: Exception) {}
                webView = null
                if (p != null) attachWebViewTo(appCtx, p)
                return true
            }
        }'''

if old_wv_init in te:
    te = te.replace(old_wv_init, new_wv_init, 1)
    with open(te_path, "w", encoding="utf-8") as f:
        f.write(te)

floating_service_kt = r'''package com.sahad.toolpro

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
'''

with open(os.path.join(java_dir, "FloatingToolService.kt"), "w", encoding="utf-8") as f:
    f.write(floating_service_kt)

# Patch MainActivity.kt for Smart Auto-Scroll on tvLog + safe rehostWebView()
ma_path = os.path.join(java_dir, "MainActivity.kt")
with open(ma_path, "r", encoding="utf-8") as f:
    ma = f.read()

ma = ma.replace(
    'if (FloatingToolService.isServiceRunning) startService(Intent(this, FloatingToolService::class.java).apply { action = FloatingToolService.ACTION_HOST_WEBVIEW })',
    'if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()'
)

old_log_sync = '''        val fl = ToolEngine.logBuffer.toString()
        if (fullLog_dummy) {}'''
old_log_sync2 = '''        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) { lastLogLen = full_dummy }'''
old_log_line = '''        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) { lastLogLen = fl.length; tvLog.text = fl.ifEmpty { "Ready." } }'''
new_log_line = '''        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) {
            lastLogLen = fl.length
            val child = logScrollView.getChildAt(0)
            val atBottom = child == null || (child.bottom <= logScrollView.height + logScrollView.scrollY + 80)
            tvLog.text = fl.ifEmpty { "Ready." }
            if (atBottom) {
                logScrollView.post {
                    val c = logScrollView.getChildAt(0)
                    if (c != null) logScrollView.scrollTo(0, (c.bottom - logScrollView.height).coerceAtLeast(0))
                }
            }
        }'''

assert old_log_line in ma, "old_log_line not found in MainActivity.kt"
ma = ma.replace(old_log_line, new_log_line, 1)

with open(ma_path, "w", encoding="utf-8") as f:
    f.write(ma)

print("✅ v4 Widget (Control Default + Log&Web Tabs + Smart Auto-Scroll + Low-RAM Crash Fix) applied!")
