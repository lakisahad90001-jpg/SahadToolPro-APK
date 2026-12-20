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
import android.view.View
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
    private lateinit var mainWebHost2: FrameLayout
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

    private var btnModeDual: Button? = null
    private var btnMainTgConnect: Button? = null
    private var btnMainBotCmds: Button? = null
    private var btnMainS1Tg: Button? = null
    private var btnMainS1AutoTg: Button? = null
    private var slot2Panel: LinearLayout? = null
    private var etEmail2: EditText? = null
    private var etUsername2: EditText? = null
    private var etPassword2: EditText? = null
    private var etCode2: EditText? = null
    private var btnMainS2Tg: Button? = null
    private var btnMainS2AutoTg: Button? = null

    private var isWebViewTabActive = false
    private var passVisible = false
    private var lastLogLen = -1
    private var lastSyncedEmail1 = ""
    private var lastSyncedEmail2 = ""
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
        TgManager.init(this)
        bindViews(); buildWebTabUi(); injectDualAndTgUi(); applyHeaderGradient(); setupListeners()
        ToolEngine.onLaunchFileChooser = { i -> try { fileChooserLauncher.launch(i) } catch (_: Exception) { ToolEngine.pendingFileCallback?.onReceiveValue(null); ToolEngine.pendingFileCallback = null } }
        ToolEngine.ensureWebView(this)
        if (!FloatingToolService.isServiceRunning) attachMainWebViews()
        showToolTab(); ToolEngine.addListener(engineListener)
        TgManager.tg1.addListener(engineListener); TgManager.tg2.addListener(engineListener)
        syncFromEngine(); requestCameraPermissionOnStart()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isWebViewTabActive) showToolTab() else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
            }
        })
    }

    override fun onResume() {
        super.onResume(); updateFloatingBtn(); syncFromEngine(); totpHandler.post(totpTicker)
        if (isWebViewTabActive || !FloatingToolService.isServiceRunning) attachMainWebViews()
    }

    override fun onPause() {
        super.onPause(); totpHandler.removeCallbacks(totpTicker)
        if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
    }

    private fun attachMainWebViews() {
        ToolEngine.slot0.attachWebViewTo(this, mainWebHost)
        if (ToolEngine.dualMode) ToolEngine.slot1.attachWebViewTo(this, mainWebHost2)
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

    private fun findVerticalToolContainer(): LinearLayout? {
        var v: View? = etEmail
        var best: LinearLayout? = null
        while (v != null && v !== toolTabContainer) {
            val p = v.parent
            if (p is LinearLayout && p.orientation == LinearLayout.VERTICAL) best = p
            if (p is ScrollView && v is LinearLayout) return v
            v = p as? View
        }
        return best
    }

    private fun injectDualAndTgUi() {
        val container = findVerticalToolContainer() ?: return
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        fun mkBtn(lbl: String, w: Float, bg: Int, clr: String): Button = Button(this).apply {
            text = lbl; isAllCaps = false; textSize = 10.5f; setTextColor(Color.parseColor(clr))
            setBackgroundResource(bg); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(34), w).apply { marginEnd = d(4) }
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, d(6))
        }
        btnModeDual = mkBtn("1x", 0.65f, R.drawable.btn_dark, "#FDE68A").apply {
            setOnClickListener {
                ToolEngine.dualMode = !ToolEngine.dualMode
                if (ToolEngine.dualMode) {
                    ToolEngine.slot1.ensureWebView(this@MainActivity)
                    if (!FloatingToolService.isServiceRunning) ToolEngine.slot1.attachWebViewTo(this@MainActivity, mainWebHost2)
                }
                if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
                syncFromEngine()
            }
        }
        btnMainTgConnect = mkBtn("✈️ TG", 0.85f, R.drawable.btn_primary, "#FFFFFF").apply {
            setOnClickListener { startActivity(Intent(this@MainActivity, TelegramConnectActivity::class.java)) }
        }
        btnMainBotCmds = mkBtn("⚙️ Cmds", 0.95f, R.drawable.btn_dark, "#A7F3D0").apply {
            setOnClickListener {
                startActivity(Intent(this@MainActivity, BotFlowActivity::class.java).apply {
                    putExtra("tg_index", TgManager.slot1TgIndex)
                })
            }
        }
        btnMainS1Tg = mkBtn("TG1", 0.65f, R.drawable.btn_dark, "#38BDF8").apply {
            setOnClickListener {
                TgManager.slot1TgIndex = if (TgManager.slot1TgIndex == 1) 2 else 1
                syncFromEngine()
            }
        }
        btnMainS1AutoTg = mkBtn("🤖 Off", 0.9f, R.drawable.btn_dark, "#D1D5DB").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener {
                TgManager.setAutoForSlot(0, !TgManager.isAutoEnabledForSlot(0))
                syncFromEngine()
            }
        }
        topBar.addView(btnModeDual); topBar.addView(btnMainTgConnect); topBar.addView(btnMainBotCmds); topBar.addView(btnMainS1Tg); topBar.addView(btnMainS1AutoTg)

        val s1BotRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, d(8))
        }
        val bS1Email = mkBtn("📧 Get Email (S1)", 1f, R.drawable.btn_green, "#FFFFFF").apply {
            setOnClickListener {
                TgManager.runGetEmail(0) { creds ->
                    ToolEngine.slot0.savedEmail = creds.email
                    ToolEngine.slot0.savedUsername = creds.login
                    ToolEngine.slot0.savedPassword = creds.password
                    etEmail.setText(creds.email); etUsername.setText(creds.login); etPassword.setText(creds.password)
                }
            }
        }
        val bS1Code = mkBtn("🔢 Get Code (S1)", 1f, R.drawable.btn_primary, "#FFFFFF").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener {
                TgManager.runGetCode(0) { code -> etVerifCode.setText(code) }
            }
        }
        s1BotRow.addView(bS1Email); s1BotRow.addView(bS1Code)

        container.addView(topBar, 0)
        container.addView(s1BotRow, 1)

        fun mkInput(hint: String, type: Int = InputType.TYPE_CLASS_TEXT) = EditText(this).apply {
            this.hint = hint; inputType = type; textSize = 12f
            setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#6B7280"))
            setBackgroundResource(R.drawable.input_bg); setPadding(d(10), 0, d(10), 0); isSingleLine = true
        }
        val s2 = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(d(10), d(10), d(10), d(10))
            visibility = View.GONE
        }
        val s2Head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, d(6)) }
        s2Head.addView(TextView(this).apply { text = "SLOT 2 (WebView 2)"; textSize = 12f; setTextColor(Color.parseColor("#38BDF8")); setTypeface(null, Typeface.BOLD) }, LinearLayout.LayoutParams(0, -2, 1f))
        btnMainS2Tg = mkBtn("TG2", 0.7f, R.drawable.btn_dark, "#38BDF8").apply {
            layoutParams = LinearLayout.LayoutParams(d(62), d(30)).apply { marginEnd = d(5) }
            setOnClickListener { TgManager.slot2TgIndex = if (TgManager.slot2TgIndex == 1) 2 else 1; syncFromEngine() }
        }
        btnMainS2AutoTg = mkBtn("🤖 Off", 1f, R.drawable.btn_dark, "#D1D5DB").apply {
            layoutParams = LinearLayout.LayoutParams(d(84), d(30))
            setOnClickListener { TgManager.setAutoForSlot(1, !TgManager.isAutoEnabledForSlot(1)); syncFromEngine() }
        }
        s2Head.addView(btnMainS2Tg); s2Head.addView(btnMainS2AutoTg)
        s2.addView(s2Head)

        etEmail2 = mkInput("Slot 2 Email", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        etUsername2 = mkInput("Slot 2 Username / Login")
        etPassword2 = mkInput("Slot 2 Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        s2.addView(etEmail2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(5) })
        s2.addView(etUsername2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(5) })
        s2.addView(etPassword2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(6) })

        val s2BotRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(5)) }
        s2BotRow.addView(mkBtn("📧 Get Email", 1f, R.drawable.btn_green, "#FFFFFF").apply {
            setOnClickListener {
                TgManager.runGetEmail(1) { creds ->
                    ToolEngine.slot1.savedEmail = creds.email; ToolEngine.slot1.savedUsername = creds.login; ToolEngine.slot1.savedPassword = creds.password
                    etEmail2?.setText(creds.email); etUsername2?.setText(creds.login); etPassword2?.setText(creds.password)
                }
            }
        })
        s2BotRow.addView(mkBtn("🔢 Get Code", 1f, R.drawable.btn_primary, "#FFFFFF").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener { TgManager.runGetCode(1) { code -> etCode2?.setText(code) } }
        })
        s2.addView(s2BotRow)

        val s2ActRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(5)) }
        s2ActRow.addView(mkBtn("🚀 Start S2", 1.5f, R.drawable.btn_primary, "#FFFFFF").apply {
            setOnClickListener { ToolEngine.slot1.startLogin(this@MainActivity, etEmail2?.text.toString(), etUsername2?.text.toString(), etPassword2?.text.toString()) }
        })
        s2ActRow.addView(mkBtn("🛑", 0.6f, R.drawable.btn_gold, "#FFFFFF").apply { setOnClickListener { ToolEngine.slot1.stopByUser() } })
        s2ActRow.addView(mkBtn("🧹", 0.6f, R.drawable.btn_dark, "#D1D5DB").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener { ToolEngine.slot1.clearAllData(this@MainActivity, false); etCode2?.setText("") }
        })
        s2.addView(s2ActRow)

        val s2OtpRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(5)) }
        etCode2 = mkInput("S2 OTP Code")
        s2OtpRow.addView(etCode2, LinearLayout.LayoutParams(0, d(36), 1.3f).apply { marginEnd = d(5) })
        s2OtpRow.addView(mkBtn("📋 Submit", 1f, R.drawable.btn_green, "#FFFFFF").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener { ToolEngine.slot1.submitCode(this@MainActivity, etCode2?.text.toString()) { etCode2?.setText("") } }
        })
        s2.addView(s2OtpRow)

        val s2CopyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        s2CopyRow.addView(mkBtn("🔑 S2 Key", 1f, R.drawable.btn_dark, "#FDE68A").apply {
            setOnClickListener { if (ToolEngine.slot1.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("S2 2FA Key", ToolEngine.slot1.extractedKey) else Toast.makeText(this@MainActivity, "No S2 Key", Toast.LENGTH_SHORT).show() }
        })
        s2CopyRow.addView(mkBtn("🍪 S2 Cookie", 1f, R.drawable.btn_dark, "#A7F3D0").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener { ToolEngine.slot1.extractCookiesNow(); if (ToolEngine.slot1.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("S2 Cookies", ToolEngine.slot1.extractedCookies) else Toast.makeText(this@MainActivity, "No S2 cookies", Toast.LENGTH_SHORT).show() }
        })
        s2.addView(s2CopyRow)

        slot2Panel = s2
        container.addView(s2, 2, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) })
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
        bSign.setOnClickListener { ToolEngine.openXSignUp(this, true); if (ToolEngine.dualMode) ToolEngine.slot1.openXSignUp(this, true) }
        bLog.setOnClickListener { ToolEngine.openXLoginPage(this); if (ToolEngine.dualMode) ToolEngine.slot1.openXLoginPage(this) }
        bDob.setOnClickListener { ToolEngine.autoPickAdultDob(this); if (ToolEngine.dualMode) ToolEngine.slot1.autoPickAdultDob(this) }
        bBack.setOnClickListener { ToolEngine.goBackX(this) }
        bRel.setOnClickListener { ToolEngine.reloadXPage(this); if (ToolEngine.dualMode) ToolEngine.slot1.reloadXPage(this) }
        bClr.setOnClickListener { ToolEngine.clearAllData(this, true) }
        bar.addView(bSign); bar.addView(bLog); bar.addView(bDob); bar.addView(bBack); bar.addView(bRel); bar.addView(bClr)

        val hostsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.BLACK); layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f) }
        mainWebHost = FrameLayout(this).apply { setBackgroundColor(Color.BLACK); layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f) }
        mainWebHost2 = FrameLayout(this).apply { setBackgroundColor(Color.BLACK); visibility = View.GONE; layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply { leftMargin = (2 * dp).toInt() } }
        hostsRow.addView(mainWebHost); hostsRow.addView(mainWebHost2)

        wrap.addView(bar); wrap.addView(hostsRow)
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
        isWebViewTabActive = true; attachMainWebViews(); webViewTabContainer.bringToFront()
        btnTabWebView.setBackgroundResource(R.drawable.btn_primary); btnTabWebView.setTextColor(Color.WHITE)
        btnTabTool.setBackgroundResource(R.drawable.btn_dark); btnTabTool.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabSignUp.setBackgroundResource(R.drawable.btn_dark); btnTabSignUp.setTextColor(Color.parseColor("#D1D5DB"))
    }

    private fun showSignUpTab() {
        isWebViewTabActive = true; attachMainWebViews(); webViewTabContainer.bringToFront()
        ToolEngine.openXSignUp(this, false)
        if (ToolEngine.dualMode) ToolEngine.slot1.openXSignUp(this, false)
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
                if (!isWebViewTabActive) attachMainWebViews()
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
        btnClearSession.setOnClickListener { ToolEngine.clearAllData(this, false); etVerifCode.setText(""); etSecretKey.setText(""); etCode2?.setText("") }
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

        btnModeDual?.text = if (ToolEngine.dualMode) "2x" else "1x"
        btnModeDual?.setBackgroundResource(if (ToolEngine.dualMode) R.drawable.btn_primary else R.drawable.btn_dark)
        slot2Panel?.visibility = if (ToolEngine.dualMode) View.VISIBLE else View.GONE
        mainWebHost2.visibility = if (ToolEngine.dualMode) View.VISIBLE else View.GONE

        val tg1 = TgManager.slot1TgIndex
        btnMainS1Tg?.text = if (TgManager.isReady(tg1)) "✓TG$tg1" else "TG$tg1"
        val a1 = TgManager.isAutoEnabledForSlot(0)
        btnMainS1AutoTg?.text = if (a1) "🤖 On" else "🤖 Off"
        btnMainS1AutoTg?.setBackgroundResource(if (a1) R.drawable.btn_green else R.drawable.btn_dark)

        val tg2 = TgManager.slot2TgIndex
        btnMainS2Tg?.text = if (TgManager.isReady(tg2)) "✓TG$tg2" else "TG$tg2"
        val a2 = TgManager.isAutoEnabledForSlot(1)
        btnMainS2AutoTg?.text = if (a2) "🤖 On" else "🤖 Off"
        btnMainS2AutoTg?.setBackgroundResource(if (a2) R.drawable.btn_green else R.drawable.btn_dark)

        if (ToolEngine.slot0.savedEmail.isNotEmpty() && ToolEngine.slot0.savedEmail != lastSyncedEmail1) {
            lastSyncedEmail1 = ToolEngine.slot0.savedEmail
            etEmail.setText(ToolEngine.slot0.savedEmail); etUsername.setText(ToolEngine.slot0.savedUsername); etPassword.setText(ToolEngine.slot0.savedPassword)
        }
        if (ToolEngine.slot1.savedEmail.isNotEmpty() && ToolEngine.slot1.savedEmail != lastSyncedEmail2) {
            lastSyncedEmail2 = ToolEngine.slot1.savedEmail
            etEmail2?.setText(ToolEngine.slot1.savedEmail); etUsername2?.setText(ToolEngine.slot1.savedUsername); etPassword2?.setText(ToolEngine.slot1.savedPassword)
        }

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

    override fun onDestroy() {
        ToolEngine.onLaunchFileChooser = null
        ToolEngine.removeListener(engineListener); TgManager.tg1.removeListener(engineListener); TgManager.tg2.removeListener(engineListener)
        super.onDestroy()
    }
}
