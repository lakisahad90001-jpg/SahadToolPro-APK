package com.sahad.toolpro

import android.Manifest
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.GradientDrawable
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

    private var btnSettingsTop: Button? = null
    private var s1CustomBox: LinearLayout? = null
    private var s2CustomBox: LinearLayout? = null
    private var slot2Panel: LinearLayout? = null
    private var etEmail2: EditText? = null
    private var etUsername2: EditText? = null
    private var etPassword2: EditText? = null
    private var etCode2: EditText? = null
    private var statusPulseAnim: ObjectAnimator? = null

    private var isWebViewTabActive = false
    private var passVisible = false
    private var lastLogLen = -1
    private var lastSyncedEmail1 = ""
    private var lastSyncedEmail2 = ""
    private val totpHandler = Handler(Looper.getMainLooper())
    private val totpTicker = object : Runnable { override fun run() { updateLiveTotpBadge(); totpHandler.postDelayed(this, 1000) } }
    private val engineListener: () -> Unit = { syncFromEngine() }
    private val flowListener: () -> Unit = { runOnUiThread { renderCustomButtons() } }

    private val fileChooserLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val cb = ToolEngine.pendingFileCallback
        ToolEngine.pendingFileCallback = null
        if (cb == null) return@registerForActivityResult
        val uris = WebChromeClient.FileChooserParams.parseResult(res.resultCode, res.data)
            ?: if (res.resultCode == Activity.RESULT_OK && res.data?.data != null) arrayOf(res.data!!.data!!) else null
        cb.onReceiveValue(uris)
    }

    private fun boxBg(fill: String, stroke: String, r: Float = 9f): GradientDrawable {
        val dp = resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.parseColor(fill))
            setStroke((1 * dp).toInt(), Color.parseColor(stroke))
            cornerRadius = r * dp
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)
        TgManager.init(this)
        SheetManager.init(this)
        BotFlowStore.init(this)
        bindViews(); buildWebTabUi(); injectHackerHeaderAndCleanButtons(); applyHeaderGradient(); setupListeners()
        ToolEngine.onLaunchFileChooser = { i -> try { fileChooserLauncher.launch(i) } catch (_: Exception) { ToolEngine.pendingFileCallback?.onReceiveValue(null); ToolEngine.pendingFileCallback = null } }
        ToolEngine.ensureWebView(this)
        if (!FloatingToolService.isServiceRunning) attachMainWebViews()
        showToolTab(); ToolEngine.addListener(engineListener)
        TgManager.tg1.addListener(engineListener); TgManager.tg2.addListener(engineListener)
        BotFlowStore.addListener(flowListener)
        renderCustomButtons()
        syncFromEngine(); requestCameraPermissionOnStart()
        HackerFx.applyPressAnimToButtons(window.decorView)
        findVerticalToolContainer()?.let { vc ->
            val children = (0 until vc.childCount).map { vc.getChildAt(it) }.toTypedArray()
            if (children.isNotEmpty()) HackerFx.entranceCascade(*children, startDelayMs = 35L)
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isWebViewTabActive) showToolTab() else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
            }
        })
    }

    override fun onResume() {
        super.onResume(); updateFloatingBtn(); renderCustomButtons(); syncFromEngine(); totpHandler.post(totpTicker)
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

    private fun injectHackerHeaderAndCleanButtons() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        fun mkBtn(lbl: String, w: Float, bg: Int, clr: String): Button = Button(this).apply {
            text = lbl; isAllCaps = false; textSize = 10.5f; setTextColor(Color.parseColor(clr))
            setBackgroundResource(bg); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(36), w).apply { marginEnd = d(4) }
        }

        val hParent = tvHeader.parent as? ViewGroup
        if (hParent is LinearLayout) {
            val ivMask = ImageView(this).apply { setImageResource(R.drawable.ic_hacker_mask) }
            val idx = hParent.indexOfChild(tvHeader).coerceAtLeast(0)
            hParent.addView(ivMask, idx, LinearLayout.LayoutParams(d(26), d(26)).apply { marginEnd = d(6) })
            HackerFx.pulseGlow(ivMask, 0.78f, 1.09f, 1500L)
        }

        val btnSet = Button(this).apply {
            text = "⚙️"; isAllCaps = false; textSize = 14f; setTextColor(Color.parseColor("#00FF9C"))
            background = boxBg("#0B1324", "#00FF9C", 8f); setPadding(0, 0, 0, 0)
            setOnClickListener { openSettingsDialog() }
        }
        btnSettingsTop = btnSet
        val flParent = btnToggleFloating.parent as? ViewGroup
        if (flParent is LinearLayout) {
            val idx = flParent.indexOfChild(btnToggleFloating).coerceAtLeast(0)
            flParent.addView(btnSet, idx, LinearLayout.LayoutParams(d(36), d(34)).apply { marginEnd = d(6) })
        }

        val container = findVerticalToolContainer() ?: return
        val s1BotRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, d(6))
        }
        if (flParent !is LinearLayout) {
            s1BotRow.addView(btnSet.apply { layoutParams = LinearLayout.LayoutParams(d(36), d(36)).apply { marginEnd = d(4) } })
        }
        val bS1Email = mkBtn("📧 Email", 1f, R.drawable.btn_green, "#FFFFFF").apply {
            setOnClickListener {
                TgManager.runGetEmail(0) { creds ->
                    ToolEngine.slot0.savedEmail = creds.email
                    ToolEngine.slot0.savedUsername = creds.login
                    ToolEngine.slot0.savedPassword = creds.password
                    etEmail.setText(creds.email); etUsername.setText(creds.login); etPassword.setText(creds.password)
                }
            }
        }
        val bS1Code = mkBtn("🔢 Code", 1f, R.drawable.btn_primary, "#FFFFFF").apply {
            setOnClickListener { TgManager.runGetCode(0) { code -> etVerifCode.setText(code) } }
        }
        val bS1Sheet = Button(this).apply {
            text = "📊 Sheet"; isAllCaps = false; textSize = 10.5f; setTextColor(Color.WHITE)
            background = boxBg("#047857", "#10B981", 8f); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(36), 0.95f).apply { marginEnd = d(4) }
            setOnClickListener { ToolEngine.slot0.sendToSheetManual(this@MainActivity) }
        }
        val bAddQuick = Button(this).apply {
            text = "➕"; isAllCaps = false; textSize = 13f; setTextColor(Color.parseColor("#00FF9C"))
            background = boxBg("#0B1324", "#334155", 8f); setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(d(36), d(36))
            setOnClickListener { openQuickAddButtonDialog() }
        }
        s1BotRow.addView(bS1Email); s1BotRow.addView(bS1Code); s1BotRow.addView(bS1Sheet); s1BotRow.addView(bAddQuick)

        val custom1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 0, 0, d(6)) }
        s1CustomBox = custom1

        container.addView(s1BotRow, 0)
        container.addView(custom1, 1)

        // Slot 2 Card (2x Mode)
        fun mkInput(hint: String, type: Int = InputType.TYPE_CLASS_TEXT) = EditText(this).apply {
            this.hint = hint; inputType = type; textSize = 12f
            setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#6B7280"))
            setBackgroundResource(R.drawable.input_bg); setPadding(d(10), 0, d(10), 0); isSingleLine = true
        }
        val s2 = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = boxBg("#0B1221", "#38BDF8", 12f)
            setPadding(d(10), d(10), d(10), d(10))
            visibility = View.GONE
        }
        s2.addView(TextView(this).apply {
            text = "⚡ SLOT 2 (WebView 2)"
            textSize = 12f; setTextColor(Color.parseColor("#38BDF8")); setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, d(6))
        })

        etEmail2 = mkInput("Slot 2 Email", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        etUsername2 = mkInput("Slot 2 Username / Login")
        etPassword2 = mkInput("Slot 2 Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        s2.addView(etEmail2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(5) })
        s2.addView(etUsername2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(5) })
        s2.addView(etPassword2, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(6) })

        val s2BotRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(5)) }
        s2BotRow.addView(mkBtn("📧 Get Email (S2)", 1f, R.drawable.btn_green, "#FFFFFF").apply {
            setOnClickListener {
                TgManager.runGetEmail(1) { creds ->
                    ToolEngine.slot1.savedEmail = creds.email; ToolEngine.slot1.savedUsername = creds.login; ToolEngine.slot1.savedPassword = creds.password
                    etEmail2?.setText(creds.email); etUsername2?.setText(creds.login); etPassword2?.setText(creds.password)
                }
            }
        })
        s2BotRow.addView(mkBtn("🔢 Get Code (S2)", 1f, R.drawable.btn_primary, "#FFFFFF").apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
            setOnClickListener { TgManager.runGetCode(1) { code -> etCode2?.setText(code) } }
        })
        s2.addView(s2BotRow)

        val custom2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        s2CustomBox = custom2
        s2.addView(custom2)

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
        s2CopyRow.addView(mkBtn("🔑 Key", 1f, R.drawable.btn_dark, "#FDE68A").apply {
            setOnClickListener { if (ToolEngine.slot1.extractedKey.isNotEmpty()) ToolEngine.copyToClipboard("S2 2FA Key", ToolEngine.slot1.extractedKey) else Toast.makeText(this@MainActivity, "No S2 Key", Toast.LENGTH_SHORT).show() }
        })
        s2CopyRow.addView(mkBtn("🍪 Cookie", 1f, R.drawable.btn_dark, "#A7F3D0").apply {
            setOnClickListener { ToolEngine.slot1.extractCookiesNow(); if (ToolEngine.slot1.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("S2 Cookies", ToolEngine.slot1.extractedCookies) else Toast.makeText(this@MainActivity, "No S2 cookies", Toast.LENGTH_SHORT).show() }
        })
        s2CopyRow.addView(Button(this).apply {
            text = "📊 Sheet"; isAllCaps = false; textSize = 10.5f; setTextColor(Color.WHITE)
            background = boxBg("#047857", "#10B981", 8f); setPadding(0, 0, 0, 0); isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, d(36), 1f)
            setOnClickListener { ToolEngine.slot1.sendToSheetManual(this@MainActivity) }
        })
        s2.addView(s2CopyRow)

        slot2Panel = s2
        container.addView(s2, 2, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) })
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
                    row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(5)) }
                    box.addView(row)
                }
                val b = Button(this).apply {
                    text = cb.label; isAllCaps = false; textSize = 11f; setTextColor(Color.parseColor("#00FF9C"))
                    background = boxBg("#0B1324", "#10B981", 8f); setPadding(d(6), 0, d(6), 0); isSingleLine = true
                    layoutParams = LinearLayout.LayoutParams(0, d(34), 1f).apply { if (idx % 2 == 0) marginEnd = d(5) }
                    HackerFx.attachPressAnim(this)
                    setOnClickListener { TgManager.runCustomButton(slotIdx, cb) { code -> otpTarget.setText(code) } }
                }
                row?.addView(b)
            }
            if (list.size % 2 == 1) row?.addView(View(this), LinearLayout.LayoutParams(0, d(34), 1f))
        }

        populate(s1CustomBox, 0, etVerifCode)
        populate(s2CustomBox, 1, etCode2 ?: etVerifCode)
    }

    private fun openQuickAddButtonDialog() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = boxBg("#0B1221", "#00FF9C", 12f)
            setPadding(d(14), d(14), d(14), d(14))
        }
        box.addView(TextView(this).apply {
            text = "➕ Add Custom Button"; textSize = 15f; setTextColor(Color.parseColor("#00FF9C"))
            setTypeface(null, Typeface.BOLD); setPadding(0, 0, 0, d(8))
        })
        fun mkIn(h: String) = EditText(this).apply {
            hint = h; textSize = 12.5f; setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
            background = boxBg("#050811", "#334155", 8f); setPadding(d(10), d(8), d(10), d(8)); isSingleLine = true
        }
        val etName = mkIn("বাটনের নাম (যেমন: 💰 Balance)")
        val etSteps = mkIn("বটের বাটনগুলো (যেমন: Balance বা Tasks, 0.0350)")
        val cbCode = CheckBox(this).apply {
            text = "৬-ডিজিট কোড আনবে ও অটো কপি হবে"
            textSize = 11.5f; setTextColor(Color.parseColor("#CBD5E1"))
        }
        box.addView(etName, LinearLayout.LayoutParams(-1, d(40)).apply { bottomMargin = d(8) })
        box.addView(etSteps, LinearLayout.LayoutParams(-1, d(40)).apply { bottomMargin = d(6) })
        box.addView(cbCode, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) })

        val dlg = AlertDialog.Builder(this).setView(box).create()
        dlg.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        btnRow.addView(Button(this).apply {
            text = "Cancel"; isAllCaps = false; setTextColor(Color.WHITE)
            background = boxBg("#1E293B", "#334155", 8f)
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f).apply { marginEnd = d(6) }
            setOnClickListener { dlg.dismiss() }
        })
        btnRow.addView(Button(this).apply {
            text = "Add Button"; isAllCaps = false; setTextColor(Color.parseColor("#020617")); setTypeface(null, Typeface.BOLD)
            background = boxBg("#00FF9C", "#34D399", 8f)
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1.3f)
            setOnClickListener {
                val nm = etName.text.toString().trim()
                val st = etSteps.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
                if (nm.isEmpty() || st.isEmpty()) {
                    Toast.makeText(this@MainActivity, "নাম এবং বট বাটন লিখুন!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                BotFlowStore.addCustomButton(nm, st, cbCode.isChecked)
                dlg.dismiss()
                Toast.makeText(this@MainActivity, "✅ '$nm' যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
            }
        })
        box.addView(btnRow)
        HackerFx.applyPressAnimToButtons(box)
        dlg.show()
        HackerFx.popShow(box)
    }

    private fun openSettingsDialog() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = boxBg("#090F1D", "#00FF9C", 14f)
            setPadding(d(14), d(14), d(14), d(14))
        }

        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, d(10)) }
        head.addView(ImageView(this).apply { setImageResource(R.drawable.ic_hacker_mask) }, LinearLayout.LayoutParams(d(28), d(28)).apply { marginEnd = d(8) })
        head.addView(TextView(this).apply {
            text = "SYSTEM, TG & GOOGLE SHEET"; textSize = 13.5f; setTextColor(Color.parseColor("#00FF9C")); setTypeface(null, Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        box.addView(head)

        val scroll = ScrollView(this).apply { addView(box) }
        val dlg = AlertDialog.Builder(this).setView(scroll).create()
        dlg.window?.setBackgroundDrawableResource(android.R.color.transparent)

        fun optBtn(lbl: String, fill: String, stroke: String, txtClr: String = "#FFFFFF", onClick: (Button) -> Unit): Button =
            Button(this).apply {
                text = lbl; isAllCaps = false; textSize = 11.5f; setTextColor(Color.parseColor(txtClr))
                setTypeface(null, Typeface.BOLD); background = boxBg(fill, stroke, 9f); setPadding(0, 0, 0, 0)
                setOnClickListener { onClick(this) }
            }

        val btnMode = optBtn(if (ToolEngine.dualMode) "⚡ Mode: 2x (Dual WebView)" else "⚡ Mode: 1x (Single WebView)",
            if (ToolEngine.dualMode) "#1D4ED8" else "#1E293B", "#38BDF8") { b ->
            ToolEngine.dualMode = !ToolEngine.dualMode
            TgManager.saveDualMode(ToolEngine.dualMode)
            if (ToolEngine.dualMode) {
                ToolEngine.slot1.ensureWebView(this)
                if (!FloatingToolService.isServiceRunning) ToolEngine.slot1.attachWebViewTo(this, mainWebHost2)
            }
            if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
            b.text = if (ToolEngine.dualMode) "⚡ Mode: 2x (Dual WebView)" else "⚡ Mode: 1x (Single WebView)"
            b.background = boxBg(if (ToolEngine.dualMode) "#1D4ED8" else "#1E293B", "#38BDF8", 9f)
            syncFromEngine()
        }
        box.addView(btnMode, LinearLayout.LayoutParams(-1, d(40)).apply { bottomMargin = d(8) })

        val rowTg = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(8)) }
        rowTg.addView(optBtn("✈️ TG Connect", "#2563EB", "#38BDF8") {
            dlg.dismiss(); startActivity(Intent(this, TelegramConnectActivity::class.java))
        }, LinearLayout.LayoutParams(0, d(40), 1f).apply { marginEnd = d(6) })
        rowTg.addView(optBtn("⚙️ Bot Scanner", "#059669", "#10B981") {
            dlg.dismiss()
            startActivity(Intent(this, BotFlowActivity::class.java).apply { putExtra("tg_index", TgManager.slot1TgIndex) })
        }, LinearLayout.LayoutParams(0, d(40), 1f))
        box.addView(rowTg)

        box.addView(optBtn("➕ Add Custom Button", "#0F172A", "#00FF9C", "#00FF9C") {
            dlg.dismiss(); openQuickAddButtonDialog()
        }, LinearLayout.LayoutParams(-1, d(36)).apply { bottomMargin = d(8) })

        // Auto OTP toggles (Email Code from TG)
        val s1Row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(6)) }
        s1Row.addView(optBtn("S1 TG: ${if (TgManager.isReady(TgManager.slot1TgIndex)) "✓" else ""}TG${TgManager.slot1TgIndex}", "#1E293B", "#38BDF8", "#38BDF8") { b ->
            TgManager.slot1TgIndex = if (TgManager.slot1TgIndex == 1) 2 else 1
            b.text = "S1 TG: ${if (TgManager.isReady(TgManager.slot1TgIndex)) "✓" else ""}TG${TgManager.slot1TgIndex}"
            syncFromEngine()
        }, LinearLayout.LayoutParams(0, d(36), 1f).apply { marginEnd = d(6) })
        val a1 = TgManager.isAutoEnabledForSlot(0)
        s1Row.addView(optBtn(if (a1) "🤖 S1 Auto: ON" else "🤖 S1 Auto: OFF", if (a1) "#059669" else "#1E293B", "#10B981") { b ->
            val nv = !TgManager.isAutoEnabledForSlot(0)
            TgManager.setAutoForSlot(0, nv)
            b.text = if (nv) "🤖 S1 Auto: ON" else "🤖 S1 Auto: OFF"
            b.background = boxBg(if (nv) "#059669" else "#1E293B", "#10B981", 9f)
            syncFromEngine()
        }, LinearLayout.LayoutParams(0, d(36), 1.3f))
        box.addView(s1Row)

        val s2Row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(10)) }
        s2Row.addView(optBtn("S2 TG: ${if (TgManager.isReady(TgManager.slot2TgIndex)) "✓" else ""}TG${TgManager.slot2TgIndex}", "#1E293B", "#38BDF8", "#38BDF8") { b ->
            TgManager.slot2TgIndex = if (TgManager.slot2TgIndex == 1) 2 else 1
            b.text = "S2 TG: ${if (TgManager.isReady(TgManager.slot2TgIndex)) "✓" else ""}TG${TgManager.slot2TgIndex}"
            syncFromEngine()
        }, LinearLayout.LayoutParams(0, d(36), 1f).apply { marginEnd = d(6) })
        val a2 = TgManager.isAutoEnabledForSlot(1)
        s2Row.addView(optBtn(if (a2) "🤖 S2 Auto: ON" else "🤖 S2 Auto: OFF", if (a2) "#059669" else "#1E293B", "#10B981") { b ->
            val nv = !TgManager.isAutoEnabledForSlot(1)
            TgManager.setAutoForSlot(1, nv)
            b.text = if (nv) "🤖 S2 Auto: ON" else "🤖 S2 Auto: OFF"
            b.background = boxBg(if (nv) "#059669" else "#1E293B", "#10B981", 9f)
            syncFromEngine()
        }, LinearLayout.LayoutParams(0, d(36), 1.3f))
        box.addView(s2Row)

        // End Destination Switches (Send -> Bot / Send -> Sheet)
        box.addView(TextView(this).apply {
            text = "কাজ শেষে ডেটা কোথায় পাঠাবে (2FA + Token + Cookie):"; textSize = 11f
            setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, 0, 0, d(5))
        })
        val destRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, d(8)) }
        destRow.addView(optBtn(if (SheetManager.autoSendBotEnd) "📤 End→Bot: ON" else "📤 End→Bot: OFF",
            if (SheetManager.autoSendBotEnd) "#2563EB" else "#1E293B", "#38BDF8") { b ->
            val nv = !SheetManager.autoSendBotEnd
            SheetManager.setAutoBotEnd(nv)
            b.text = if (nv) "📤 End→Bot: ON" else "📤 End→Bot: OFF"
            b.background = boxBg(if (nv) "#2563EB" else "#1E293B", "#38BDF8", 9f)
            ToolEngine.notifyListenersPublic()
        }, LinearLayout.LayoutParams(0, d(38), 1f).apply { marginEnd = d(6) })
        destRow.addView(optBtn(if (SheetManager.autoSendSheet) "📊 End→Sheet: ON" else "📊 End→Sheet: OFF",
            if (SheetManager.autoSendSheet) "#059669" else "#1E293B", "#10B981") { b ->
            val nv = !SheetManager.autoSendSheet
            SheetManager.setAutoSheet(nv)
            b.text = if (nv) "📊 End→Sheet: ON" else "📊 End→Sheet: OFF"
            b.background = boxBg(if (nv) "#059669" else "#1E293B", "#10B981", 9f)
            ToolEngine.notifyListenersPublic()
        }, LinearLayout.LayoutParams(0, d(38), 1f))
        box.addView(destRow)

        val etSheetUrl = EditText(this).apply {
            setText(SheetManager.sheetUrl)
            hint = "https://script.google.com/macros/s/.../exec"
            textSize = 11.5f; setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
            background = boxBg("#050811", "#334155", 8f); setPadding(d(10), d(8), d(10), d(8)); isSingleLine = true
        }
        box.addView(etSheetUrl, LinearLayout.LayoutParams(-1, d(40)).apply { bottomMargin = d(6) })

        val saveSheetRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        saveSheetRow.addView(optBtn("💾 Save Sheet Link", "#059669", "#10B981") {
            SheetManager.saveSettings(etSheetUrl.text.toString(), SheetManager.autoSendSheet, SheetManager.autoSendBotEnd)
            Toast.makeText(this@MainActivity, "✅ Google Sheet Link Saved!", Toast.LENGTH_SHORT).show()
            ToolEngine.notifyListenersPublic()
        }, LinearLayout.LayoutParams(0, d(38), 1.4f).apply { marginEnd = d(6) })
        saveSheetRow.addView(optBtn("Close", "#991B1B", "#DC2626") { dlg.dismiss() }, LinearLayout.LayoutParams(0, d(38), 0.9f))
        box.addView(saveSheetRow)

        HackerFx.applyPressAnimToButtons(box)
        dlg.show()
        HackerFx.popShow(box)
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
            tvHeader.paint.shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(Color.parseColor("#00FF9C"), Color.parseColor("#38BDF8"), Color.parseColor("#A855F7")), null, Shader.TileMode.CLAMP)
            tvHeader.invalidate()
        }
    }

    private fun showToolTab() {
        isWebViewTabActive = false; toolTabContainer.bringToFront()
        HackerFx.popShow(toolTabContainer)
        btnTabTool.setBackgroundResource(R.drawable.btn_primary); btnTabTool.setTextColor(Color.WHITE)
        btnTabWebView.setBackgroundResource(R.drawable.btn_dark); btnTabWebView.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabSignUp.setBackgroundResource(R.drawable.btn_dark); btnTabSignUp.setTextColor(Color.parseColor("#D1D5DB"))
        if (FloatingToolService.isServiceRunning) FloatingToolService.rehostWebView()
    }

    private fun showWebViewTab() {
        isWebViewTabActive = true; attachMainWebViews(); webViewTabContainer.bringToFront()
        HackerFx.popShow(webViewTabContainer)
        btnTabWebView.setBackgroundResource(R.drawable.btn_primary); btnTabWebView.setTextColor(Color.WHITE)
        btnTabTool.setBackgroundResource(R.drawable.btn_dark); btnTabTool.setTextColor(Color.parseColor("#D1D5DB"))
        btnTabSignUp.setBackgroundResource(R.drawable.btn_dark); btnTabSignUp.setTextColor(Color.parseColor("#D1D5DB"))
    }

    private fun showSignUpTab() {
        isWebViewTabActive = true; attachMainWebViews(); webViewTabContainer.bringToFront()
        HackerFx.popShow(webViewTabContainer)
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
        val clr = when { ToolEngine.statusText.contains("COMPLETED") -> "#00FF9C"; ToolEngine.statusText.contains("RUNNING") || ToolEngine.statusText.contains("2FA") -> "#38BDF8"; ToolEngine.statusText.contains("WAIT") || ToolEngine.statusText.contains("RESENDING") -> "#FBBF24"; ToolEngine.statusText.contains("ERROR") || ToolEngine.statusText.contains("BAD") -> "#F87171"; else -> "#9CA3AF" }
        tvStatusBadge.setTextColor(Color.parseColor(clr)); tvDoneCount.text = "Done: ${ToolEngine.completedCount}"

        if (ToolEngine.isRunning) {
            if (statusPulseAnim == null) statusPulseAnim = HackerFx.pulseGlow(tvStatusBadge, 0.65f, 1.04f, 900L)
        } else {
            statusPulseAnim?.cancel(); statusPulseAnim = null
            tvStatusBadge.alpha = 1f; tvStatusBadge.scaleX = 1f; tvStatusBadge.scaleY = 1f
        }

        val wasDualVisible = slot2Panel?.visibility == View.VISIBLE
        if (ToolEngine.dualMode && !wasDualVisible) {
            slot2Panel?.visibility = View.VISIBLE
            slot2Panel?.let { HackerFx.popShow(it) }
        } else if (!ToolEngine.dualMode) {
            slot2Panel?.visibility = View.GONE
        }
        mainWebHost2.visibility = if (ToolEngine.dualMode) View.VISIBLE else View.GONE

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
        statusPulseAnim?.cancel()
        ToolEngine.onLaunchFileChooser = null
        ToolEngine.removeListener(engineListener); TgManager.tg1.removeListener(engineListener); TgManager.tg2.removeListener(engineListener)
        BotFlowStore.removeListener(flowListener)
        super.onDestroy()
    }
}
