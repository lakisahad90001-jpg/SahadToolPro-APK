package com.sahad.toolpro

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var tvHeader: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvDoneCount: TextView
    private lateinit var btnToggleFloating: Button
    private lateinit var btnTabTool: Button
    private lateinit var btnTabWebView: Button
    private lateinit var btnTabSignUp: Button
    private lateinit var toolTabContainer: FrameLayout
    private lateinit var webViewTabContainer: FrameLayout
    private lateinit var mainWebHost: FrameLayout
    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnTogglePass: Button
    private lateinit var btnStartLogin: Button
    private lateinit var btnStop: Button
    private lateinit var btnClearSession: Button
    private lateinit var logScrollView: NoJumpScrollView
    private lateinit var tvLog: TextView
    private lateinit var etVerifCode: EditText
    private lateinit var btnSubmitCode: Button
    private lateinit var et2faPassword: EditText
    private lateinit var btnStart2fa: Button
    private lateinit var etSecretKey: EditText
    private lateinit var btnGenTotp: Button
    private lateinit var tvTotpKeyDisplay: TextView
    private lateinit var tvLiveTotp: TextView
    private lateinit var btnCopyKey: Button
    private lateinit var tvCookiesDisplay: TextView
    private lateinit var btnCopyCookies: Button
    private lateinit var btnSaveFile: Button

    private var isWebViewTabActive = false
    private var passVisible = false
    private var lastLogLen = -1
    private val totpHandler = Handler(Looper.getMainLooper())
    private val totpTicker = object : Runnable { override fun run() { updateLiveTotpBadge(); totpHandler.postDelayed(this, 1000) } }
    private val engineListener: () -> Unit = { syncFromEngine() }

    private val fileChooserLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val cb = ToolEngine.pendingFileCallback
        ToolEngine.pendingFileCallback = null
        if (cb == null) return@registerForActivityResult
        val uris = WebChromeClient.FileChooserParams.parseResult(res.resultCode, res.data)
            ?: if (res.resultCode == Activity.RESULT_OK && res.data?.data != null) arrayOf(res.data!!.data!!) else null
        cb.onReceiveValue(uris)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)
        bindViews(); buildWebTabUi(); applyHeaderGradient(); setupListeners()
        ToolEngine.onLaunchFileChooser = { i -> try { fileChooserLauncher.launch(i) } catch (_: Exception) { ToolEngine.pendingFileCallback?.onReceiveValue(null); ToolEngine.pendingFileCallback = null } }
        ToolEngine.ensureWebView(this)
        if (!FloatingToolService.isServiceRunning) ToolEngine.attachWebViewTo(this, mainWebHost)
        showToolTab(); ToolEngine.addListener(engineListener); syncFromEngine(); requestCameraPermissionOnStart()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isWebViewTabActive) showToolTab() else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
            }
        })
    }

    override fun onResume() {
        super.onResume(); updateFloatingBtn(); syncFromEngine(); totpHandler.post(totpTicker)
        if (isWebViewTabActive || !FloatingToolService.isServiceRunning) ToolEngine.attachWebViewTo(this, mainWebHost)
    }

    override fun onPause() {
        super.onPause(); totpHandler.removeCallbacks(totpTicker)
        if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
    }

    private fun bindViews() {
        tvHeader = findViewById(R.id.tvHeader); tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvDoneCount = findViewById(R.id.tvDoneCount); btnToggleFloating = findViewById(R.id.btnToggleFloating)
        btnTabTool = findViewById(R.id.btnTabTool); btnTabWebView = findViewById(R.id.btnTabWebView)
        btnTabSignUp = findViewById(R.id.btnTabSignUp)
        toolTabContainer = findViewById(R.id.toolTabContainer); webViewTabContainer = findViewById(R.id.webViewTabContainer)
        etEmail = findViewById(R.id.etEmail); etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword); btnTogglePass = findViewById(R.id.btnTogglePass)
        btnStartLogin = findViewById(R.id.btnStartLogin); btnStop = findViewById(R.id.btnStop)
        btnClearSession = findViewById(R.id.btnClearSession); logScrollView = findViewById(R.id.logScrollView)
        tvLog = findViewById(R.id.tvLog); etVerifCode = findViewById(R.id.etVerifCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode); et2faPassword = findViewById(R.id.et2faPassword)
        btnStart2fa = findViewById(R.id.btnStart2fa); etSecretKey = findViewById(R.id.etSecretKey)
        btnGenTotp = findViewById(R.id.btnGenTotp); tvTotpKeyDisplay = findViewById(R.id.tvTotpKeyDisplay)
        tvLiveTotp = findViewById(R.id.tvLiveTotp); btnCopyKey = findViewById(R.id.btnCopyKey)
        tvCookiesDisplay = findViewById(R.id.tvCookiesDisplay); btnCopyCookies = findViewById(R.id.btnCopyCookies)
        btnSaveFile = findViewById(R.id.btnSaveFile)
    }

    private fun buildWebTabUi() {
        val dp = resources.displayMetrics.density
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT) }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(Color.parseColor("#0F172A")); setPadding((6 * dp).toInt(), (5 * dp).toInt(), (6 * dp).toInt(), (5 * dp).toInt()); layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (46 * dp).toInt()) }
        fun mkBtn(lbl: String, w: Float, bg: Int, clr: String): Button = Button(this).apply {
            text = lbl; isAllCaps = false; textSize = 11f; setTextColor(Color.parseColor(clr)); setBackgroundResource(bg); setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, (34 * dp).toInt(), w).apply { marginEnd = (4 * dp).toInt() }
        }
        val bSign = mkBtn("📝 SignUp", 0.95f, R.drawable.btn_primary, "#FFFFFF")
        val bLog = mkBtn("🔑 Login", 0.8f, R.drawable.btn_dark, "#38BDF8")
        val bDob = mkBtn("🎂 DOB", 0.72f, R.drawable.btn_dark, "#FDE68A")
        val bBack = mkBtn("⬅️", 0.45f, R.drawable.btn_dark, "#F9FAFB")
        val bRel = mkBtn("🔄", 0.45f, R.drawable.btn_dark, "#F9FAFB")
        val bClr = mkBtn("🧹 Clear", 0.85f, R.drawable.btn_gold, "#FFFFFF").apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = 0 }
        bSign.setOnClickListener { ToolEngine.openXSignUp(this, true) }
        bLog.setOnClickListener { ToolEngine.openXLoginPage(this) }
        bDob.setOnClickListener { ToolEngine.autoPickAdultDob(this) }
        bBack.setOnClickListener { ToolEngine.goBackX(this) }
        bRel.setOnClickListener { ToolEngine.reloadXPage(this) }
        bClr.setOnClickListener { ToolEngine.clearAllData(this, true) }
        bar.addView(bSign); bar.addView(bLog); bar.addView(bDob); bar.addView(bBack); bar.addView(bRel); bar.addView(bClr)
        mainWebHost = FrameLayout(this).apply { setBackgroundColor(Color.BLACK); layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f) }
        wrap.addView(bar); wrap.addView(mainWebHost)
        webViewTabContainer.removeAllViews(); webViewTabContainer.addView(wrap)
    }

    private fun applyHeaderGradient() {
        tvHeader.post {
            val w = tvHeader.paint.measureText(tvHeader.text.toString())
            tvHeader.paint.shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#34D399"), Color.parseColor("#FBBF24")), null, Shader.TileMode.CLAMP)
            tvHeader.invalidate()
        }
    }

    private fun showToolTab() {
        isWebViewTabActive = false; toolTabContainer.bringToFront()
        btnTabTool.setBackgroundResource(R.drawable.btn_primary); btnTabTool.setTextColor(Color.WHITE)
        btnTabWebView.setBackgroundResource(R.drawable.btn_dark); btnTabWebView.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabSignUp.setBackgroundResource(R.drawable.btn_dark); btnTabSignUp.setTextColor(Color.parseColor("#D1D5DB"))
        if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
    }

    private fun showWebViewTab() {
        isWebViewTabActive = true; ToolEngine.attachWebViewTo(this, mainWebHost); webViewTabContainer.bringToFront()
        btnTabWebView.setBackgroundResource(R.drawable.btn_primary); btnTabWebView.setTextColor(Color.WHITE)
        btnTabTool.setBackgroundResource(R.drawable.btn_dark); btnTabTool.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabSignUp.setBackgroundResource(R.drawable.btn_dark); btnTabSignUp.setTextColor(Color.parseColor("#D1D5DB"))
    }

    private fun showSignUpTab() {
        isWebViewTabActive = true; ToolEngine.attachWebViewTo(this, mainWebHost); webViewTabContainer.bringToFront()
        ToolEngine.openXSignUp(this, false)
        btnTabSignUp.setBackgroundResource(R.drawable.btn_primary); btnTabSignUp.setTextColor(Color.WHITE)
        btnTabTool.setBackgroundResource(R.drawable.btn_dark); btnTabTool.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabWebView.setBackgroundResource(R.drawable.btn_dark); btnTabWebView.setTextColor(Color.parseColor("#D1D5DB"))
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupListeners() {
        btnTabTool.setOnClickListener { showToolTab() }; btnTabWebView.setOnClickListener { showWebViewTab() }; btnTabSignUp.setOnClickListener { showSignUpTab() }
        logScrollView.setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
        btnTogglePass.setOnClickListener {
            passVisible = !passVisible; val s = etPassword.selectionEnd
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or (if (passVisible) InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD else InputType.TYPE_TEXT_VARIATION_PASSWORD)
            btnTogglePass.text = if (passVisible) "🙈" else "👁️"
            if (s >= 0) etPassword.setSelection(s.coerceAtMost(etPassword.text.length))
        }
        btnToggleFloating.setOnClickListener {
            if (FloatingToolService.isServiceRunning) {
                stopService(Intent(this, FloatingToolService::class.java)); btnToggleFloating.postDelayed({ updateFloatingBtn() }, 200)
                if (!isWebViewTabActive) ToolEngine.attachWebViewTo(this, mainWebHost)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                    Toast.makeText(this, "অনুগ্রহ করে 'Display over other apps' পারমিশন দিন!", Toast.LENGTH_LONG).show()
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); return@setOnClickListener
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
                }
                val i = Intent(this, FloatingToolService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                btnToggleFloating.postDelayed({ updateFloatingBtn() }, 300)
            }
        }
        btnStartLogin.setOnClickListener { ToolEngine.startLogin(this, etEmail.text.toString(), etUsername.text.toString(), etPassword.text.toString()) }
        btnStop.setOnClickListener { ToolEngine.stopByUser() }
        btnClearSession.setOnClickListener { ToolEngine.clearAllData(this, false); etVerifCode.setText(""); etSecretKey.setText("") }
        btnSubmitCode.setOnClickListener { ToolEngine.submitCode(this, etVerifCode.text.toString()) { etVerifCode.setText("") } }
        btnStart2fa.setOnClickListener { ToolEngine.start2faFlow(this, et2faPassword.text.toString()) }
        btnGenTotp.setOnClickListener { ToolEngine.generateAndSubmitTotp(this, etSecretKey.text.toString()) }
        btnCopyKey.setOnClickListener { val k = ToolEngine.extractedKey.ifEmpty { etSecretKey.text.toString().trim() }; if (k.isNotEmpty()) ToolEngine.copyToClipboard("2FA Key", k) else Toast.makeText(this, "No Key", Toast.LENGTH_SHORT).show() }
        btnCopyCookies.setOnClickListener { ToolEngine.extractCookiesNow(); if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else Toast.makeText(this, "No cookies", Toast.LENGTH_SHORT).show() }
        btnSaveFile.setOnClickListener { ToolEngine.saveFilesToDownloads(this, etSecretKey.text.toString()) }
    }

    private fun updateFloatingBtn() {
        btnToggleFloating.text = if (FloatingToolService.isServiceRunning) "🎈 Bubble: ON" else "🎈 Bubble: OFF"
        btnToggleFloating.setBackgroundResource(if (FloatingToolService.isServiceRunning) R.drawable.btn_green else R.drawable.btn_dark)
    }

    private fun updateLiveTotpBadge() {
        val k = etSecretKey.text.toString().trim().ifEmpty { ToolEngine.extractedKey }
        if (k.isNotEmpty()) { val c = TotpHelper.generateTotp(k); val s = 30 - ((System.currentTimeMillis() / 1000L) % 30); if (c.isNotEmpty()) { tvLiveTotp.text = "⚡ ${c.substring(0, 3)} ${c.substring(3)} (${s}s)"; return } }
        tvLiveTotp.text = "⚡ --"
    }

    private fun syncFromEngine() {
        tvStatusBadge.text = ToolEngine.statusText
        val clr = when { ToolEngine.statusText.contains("COMPLETED") -> "#34D399"; ToolEngine.statusText.contains("RUNNING") || ToolEngine.statusText.contains("2FA") -> "#38BDF8"; ToolEngine.statusText.contains("WAIT") -> "#FBBF24"; ToolEngine.statusText.contains("ERROR") || ToolEngine.statusText.contains("BAD") -> "#F87171"; else -> "#9CA3AF" }
        tvStatusBadge.setTextColor(Color.parseColor(clr)); tvDoneCount.text = "Done: ${ToolEngine.completedCount}"
        val fl = ToolEngine.logBuffer.toString()
        if (fl.length != lastLogLen) {
            lastLogLen = fl.length
            val child = logScrollView.getChildAt(0); val atBottom = child == null || (child.bottom <= logScrollView.height + logScrollView.scrollY + 80)
            tvLog.text = fl.ifEmpty { "Ready." }
            if (atBottom) logScrollView.post { val c = logScrollView.getChildAt(0); if (c != null) logScrollView.scrollTo(0, (c.bottom - logScrollView.height).coerceAtLeast(0)) }
        }
        if (ToolEngine.extractedKey.isNotEmpty()) { tvTotpKeyDisplay.text = ToolEngine.extractedKey; if (etSecretKey.text.toString().trim() != ToolEngine.extractedKey) etSecretKey.setText(ToolEngine.extractedKey) }
        else tvTotpKeyDisplay.text = "Not extracted yet"
        tvCookiesDisplay.text = ToolEngine.extractedCookies.ifEmpty { "No cookies extracted yet" }; updateLiveTotpBadge()
    }

    private fun requestCameraPermissionOnStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 102)
    }

    override fun onDestroy() { ToolEngine.onLaunchFileChooser = null; ToolEngine.removeListener(engineListener); super.onDestroy() }
}
