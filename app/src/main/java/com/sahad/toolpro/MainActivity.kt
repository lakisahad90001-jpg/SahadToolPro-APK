package com.sahad.toolpro

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvHeader: TextView
    private lateinit var btnToggleBrowser: Button
    private lateinit var webViewContainer: FrameLayout
    private lateinit var webView: WebView

    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnStartLogin: Button
    private lateinit var btnClearSession: Button

    private lateinit var logScrollView: ScrollView
    private lateinit var tvLog: TextView

    private lateinit var etVerifCode: EditText
    private lateinit var btnSubmitCode: Button

    private lateinit var et2faPassword: EditText
    private lateinit var btnStart2fa: Button
    private lateinit var etSecretKey: EditText
    private lateinit var btnGenTotp: Button

    private lateinit var tvTotpKeyDisplay: TextView
    private lateinit var btnCopyKey: Button

    private lateinit var tvCookiesDisplay: TextView
    private lateinit var btnCopyCookies: Button
    private lateinit var btnSaveFile: Button

    private val handler = Handler(Looper.getMainLooper())
    private var browserVisible = false
    private var isRunning = false
    private var stepRunnable: Runnable? = null

    private enum class FlowState {
        IDLE,
        LOGIN_WAIT_USER_INPUT,
        LOGIN_WAIT_PASSWORD_OR_CHALLENGE,
        LOGIN_WAIT_HOME,
        TFA_CLICK_AUTH_APP,
        TFA_WAIT_PASSWORD_OR_STARTED,
        TFA_WAIT_CANT_SCAN,
        TFA_EXTRACT_KEY_AND_NEXT,
        TFA_SUBMIT_TOTP,
        TFA_WAIT_DONE
    }

    private var currentState = FlowState.IDLE
    private var retryCount = 0
    private var extractedKey = ""
    private var extractedCookies = ""

    private val blockedCookies = setOf("IDE", "__cuid", "NID", "__cf_bm")

    private val reactHelpersJs = """
        function setReactVal(el, val) {
            if (!el) return false;
            el.focus();
            var desc = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
            if (desc && desc.set) {
                desc.set.call(el, val);
            } else {
                el.value = val;
            }
            el.dispatchEvent(new Event('input', { bubbles: true }));
            el.dispatchEvent(new Event('change', { bubbles: true }));
            return true;
        }
        function pressEnter(el) {
            if (!el) return;
            ['keydown', 'keypress', 'keyup'].forEach(function(type) {
                el.dispatchEvent(new KeyboardEvent(type, {
                    key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true
                }));
            });
        }
        function clickByText(texts, selectors) {
            var els = document.querySelectorAll(selectors || 'button, [role="button"], a, span, div');
            for (var i = 0; i < els.length; i++) {
                var t = (els[i].innerText || els[i].textContent || '').trim().toLowerCase();
                for (var j = 0; j < texts.length; j++) {
                    if (t === texts[j] || t.indexOf(texts[j]) !== -1) {
                        els[i].click();
                        return true;
                    }
                }
            }
            return false;
        }
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)

        bindViews()
        applyHeaderGradient()
        setupWebView()
        setupListeners()
    }

    private fun bindViews() {
        tvHeader = findViewById(R.id.tvHeader)
        btnToggleBrowser = findViewById(R.id.btnToggleBrowser)
        webViewContainer = findViewById(R.id.webViewContainer)
        webView = findViewById(R.id.webView)

        etEmail = findViewById(R.id.etEmail)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnStartLogin = findViewById(R.id.btnStartLogin)
        btnClearSession = findViewById(R.id.btnClearSession)

        logScrollView = findViewById(R.id.logScrollView)
        tvLog = findViewById(R.id.tvLog)

        etVerifCode = findViewById(R.id.etVerifCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode)

        et2faPassword = findViewById(R.id.et2faPassword)
        btnStart2fa = findViewById(R.id.btnStart2fa)
        etSecretKey = findViewById(R.id.etSecretKey)
        btnGenTotp = findViewById(R.id.btnGenTotp)

        tvTotpKeyDisplay = findViewById(R.id.tvTotpKeyDisplay)
        btnCopyKey = findViewById(R.id.btnCopyKey)

        tvCookiesDisplay = findViewById(R.id.tvCookiesDisplay)
        btnCopyCookies = findViewById(R.id.btnCopyCookies)
        btnSaveFile = findViewById(R.id.btnSaveFile)
    }

    private fun applyHeaderGradient() {
        tvHeader.post {
            val width = tvHeader.paint.measureText(tvHeader.text.toString())
            val shader = LinearGradient(
                0f, 0f, width, 0f,
                intArrayOf(
                    Color.parseColor("#38BDF8"),
                    Color.parseColor("#34D399"),
                    Color.parseColor("#FBBF24")
                ),
                null,
                Shader.TileMode.CLAMP
            )
            tvHeader.paint.shader = shader
            tvHeader.invalidate()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            userAgentString =
                "Mozilla/5.0 (Linux; Android 10; OPPO A33) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        }
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(webView, true)

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (!url.isNullOrEmpty() && isRunning) {
                    appendLog("🌐 Loaded: ${url.take(55)}")
                }
            }
        }
    }

    private fun setupListeners() {
        btnToggleBrowser.setOnClickListener {
            browserVisible = !browserVisible
            val lp = webViewContainer.layoutParams
            if (browserVisible) {
                lp.height = (320 * resources.displayMetrics.density).toInt()
                btnToggleBrowser.text = "🙈 Hide Browser"
            } else {
                lp.height = 1
                btnToggleBrowser.text = "👁️ Show Browser"
            }
            webViewContainer.layoutParams = lp
        }

        btnClearSession.setOnClickListener {
            stopAutomation()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            webView.clearCache(true)
            webView.loadUrl("about:blank")
            extractedKey = ""
            extractedCookies = ""
            tvTotpKeyDisplay.text = "Not extracted yet"
            tvCookiesDisplay.text = "No cookies extracted yet"
            etSecretKey.setText("")
            tvLog.text = ""
            appendLog("🧹 Session & cookies cleared.")
        }

        btnStartLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val user = etUsername.text.toString().trim()
            val pass = etPassword.text.toString()

            if (email.isEmpty() && user.isEmpty()) {
                toast("Email অথবা Username দিন!")
                return@setOnClickListener
            }
            if (pass.isEmpty()) {
                toast("Password দিন!")
                return@setOnClickListener
            }

            stopAutomation()
            tvLog.text = ""
            extractedKey = ""
            extractedCookies = ""
            tvTotpKeyDisplay.text = "Not extracted yet"
            tvCookiesDisplay.text = "Waiting..."

            CookieManager.getInstance().removeAllCookies {
                CookieManager.getInstance().flush()
                appendLog("🚀 Starting X Login...")
                isRunning = true
                currentState = FlowState.LOGIN_WAIT_USER_INPUT
                retryCount = 0
                webView.loadUrl("https://x.com/i/flow/login")
                scheduleNextStep(2500)
            }
        }

        btnSubmitCode.setOnClickListener {
            val code = etVerifCode.text.toString().trim()
            if (code.isEmpty()) {
                toast("Verification Code লিখুন!")
                return@setOnClickListener
            }
            appendLog("📩 Submitting Verification Code...")
            val safeCode = JSONObject.quote(code)
            val js = """
                (function() {
                    $reactHelpersJs
                    var inp = document.querySelector('input[data-testid="ocfEnterTextTextInput"], input[name="text"], input[name="verfication_code"], input[type="text"], input[type="tel"], input[type="number"]');
                    if (!inp) return { ok: false };
                    setReactVal(inp, $safeCode);
                    if (!clickByText(['next', 'verify', 'submit', 'confirm'], 'button, [role="button"]')) {
                        pressEnter(inp);
                    }
                    return { ok: true };
                })();
            """.trimIndent()
            evalJs(js) { obj ->
                if (obj?.optBoolean("ok") == true) {
                    appendLog("✅ Verification code submitted.")
                    etVerifCode.setText("")
                    if (currentState == FlowState.LOGIN_WAIT_PASSWORD_OR_CHALLENGE || currentState == FlowState.IDLE) {
                        isRunning = true
                        currentState = FlowState.LOGIN_WAIT_PASSWORD_OR_CHALLENGE
                        retryCount = 0
                        scheduleNextStep(2000)
                    } else if (currentState == FlowState.TFA_WAIT_PASSWORD_OR_STARTED) {
                        scheduleNextStep(2000)
                    }
                } else {
                    appendLog("⚠️ Code input box not found on page.")
                }
            }
        }

        btnStart2fa.setOnClickListener {
            start2faFlow()
        }

        btnGenTotp.setOnClickListener {
            val key = etSecretKey.text.toString().trim()
            if (key.isEmpty()) {
                toast("2FA Secret Key দিন!")
                return@setOnClickListener
            }
            val totp = TotpHelper.generateTotp(key)
            if (totp.isEmpty()) {
                toast("Invalid Secret Key!")
                return@setOnClickListener
            }
            appendLog("⚡ Generated TOTP: $totp")
            submitTotpCode(totp)
        }

        btnCopyKey.setOnClickListener {
            val key = tvTotpKeyDisplay.text.toString()
            if (key.isNotEmpty() && key != "Not extracted yet") {
                copyToClipboard("2FA Key", key)
            } else {
                toast("No 2FA Key to copy")
            }
        }

        btnCopyCookies.setOnClickListener {
            extractCookiesNow()
            if (extractedCookies.isNotEmpty()) {
                copyToClipboard("X Cookies", extractedCookies)
            } else {
                toast("No cookies found yet")
            }
        }

        btnSaveFile.setOnClickListener {
            extractCookiesNow()
            saveFilesToDownloads()
        }
    }

    private fun start2faFlow() {
        stopAutomation()
        appendLog("🔐 Navigating to 2FA Setup...")
        isRunning = true
        currentState = FlowState.TFA_CLICK_AUTH_APP
        retryCount = 0
        webView.loadUrl("https://x.com/settings/account/login_verification")
        scheduleNextStep(3000)
    }

    private fun stopAutomation() {
        isRunning = false
        currentState = FlowState.IDLE
        stepRunnable?.let { handler.removeCallbacks(it) }
        stepRunnable = null
    }

    private fun scheduleNextStep(delayMs: Long) {
        stepRunnable?.let { handler.removeCallbacks(it) }
        if (!isRunning) return
        val r = Runnable { runAutomationStep() }
        stepRunnable = r
        handler.postDelayed(r, delayMs)
    }

    private fun runAutomationStep() {
        if (!isRunning) return

        when (currentState) {
            FlowState.LOGIN_WAIT_USER_INPUT -> {
                val loginId = etEmail.text.toString().trim().ifEmpty { etUsername.text.toString().trim() }
                val safeId = JSONObject.quote(loginId)
                val js = """
                    (function() {
                        $reactHelpersJs
                        var inp = document.querySelector('#jf-input-username_or_email, input[autocomplete="username"], input[name="text"]');
                        if (!inp) return { status: 'waiting' };
                        setReactVal(inp, $safeId);
                        if (!clickByText(['next'], 'button, [role="button"]')) {
                            pressEnter(inp);
                        }
                        return { status: 'entered' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "entered") {
                        appendLog("✅ Email/Username entered.")
                        currentState = FlowState.LOGIN_WAIT_PASSWORD_OR_CHALLENGE
                        retryCount = 0
                        scheduleNextStep(2500)
                    } else {
                        retryOrFail(10, 2000, "Timeout waiting for Email/Username input")
                    }
                }
            }

            FlowState.LOGIN_WAIT_PASSWORD_OR_CHALLENGE -> {
                val pass = etPassword.text.toString()
                val userFallback = etUsername.text.toString().trim()
                val safePass = JSONObject.quote(pass)
                val safeUser = JSONObject.quote(userFallback)
                val js = """
                    (function() {
                        $reactHelpersJs
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp) {
                            setReactVal(passInp, $safePass);
                            var btn = document.querySelector('[data-testid="LoginForm_Login_Button"]');
                            if (btn) btn.click();
                            else if (!clickByText(['log in', 'sign in'], 'button, [role="button"]')) pressEnter(passInp);
                            return { status: 'password_entered' };
                        }
                        var challengeInp = document.querySelector('input[data-testid="ocfEnterTextTextInput"], input[name="text"]');
                        if (challengeInp) {
                            var bodyText = (document.body.innerText || '').toLowerCase();
                            if ((bodyText.indexOf('phone') !== -1 || bodyText.indexOf('username') !== -1) && $safeUser.length > 0) {
                                setReactVal(challengeInp, $safeUser);
                                if (!clickByText(['next'], 'button, [role="button"]')) pressEnter(challengeInp);
                                return { status: 'username_challenge_auto' };
                            }
                            return { status: 'code_requested', hint: bodyText.slice(0, 120) };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "password_entered" -> {
                            appendLog("🔑 Password entered. Logging in...")
                            currentState = FlowState.LOGIN_WAIT_HOME
                            retryCount = 0
                            scheduleNextStep(3000)
                        }
                        "username_challenge_auto" -> {
                            appendLog("🛡️ Username challenge auto-filled.")
                            retryCount = 0
                            scheduleNextStep(2500)
                        }
                        "code_requested" -> {
                            appendLog("⏳ Verification code requested! Enter code below & press Submit Code.")
                            // Pause polling until user submits code
                            isRunning = false
                        }
                        else -> {
                            retryOrFail(10, 2000, "Timeout waiting for Password/Challenge screen")
                        }
                    }
                }
            }

            FlowState.LOGIN_WAIT_HOME -> {
                val cookies = getRawCookies()
                val url = webView.url ?: ""
                if (cookies.contains("auth_token=") || url.contains("/home")) {
                    appendLog("🎉 Login successful!")
                    extractCookiesNow()
                    start2faFlow()
                } else {
                    // Check if verification code requested after password
                    val js = """
                        (function() {
                            var inp = document.querySelector('input[data-testid="ocfEnterTextTextInput"], input[name="verfication_code"], input[name="text"]');
                            var txt = (document.body.innerText || '').toLowerCase();
                            if (inp && (txt.indexOf('code') !== -1 || txt.indexOf('verify') !== -1 || txt.indexOf('confirm') !== -1)) {
                                return { status: 'code_requested' };
                            }
                            return { status: 'waiting' };
                        })();
                    """.trimIndent()
                    evalJs(js) { obj ->
                        if (obj?.optString("status") == "code_requested") {
                            appendLog("⏳ Post-login verification code requested!")
                            isRunning = false
                        } else {
                            retryOrFail(10, 2000, "Login did not reach home (check Show Browser)")
                        }
                    }
                }
            }

            FlowState.TFA_CLICK_AUTH_APP -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        var cb = document.querySelector('input[type="checkbox"]');
                        if (cb && cb.checked) return { status: 'already_or_clicked' };
                        if (clickByText(['authentication app'], 'span, label, div, button, [role="checkbox"], [role="switch"]')) {
                            return { status: 'clicked' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    val st = obj?.optString("status")
                    if (st == "clicked" || st == "already_or_clicked") {
                        appendLog("✅ Clicked Authentication app.")
                        currentState = FlowState.TFA_WAIT_PASSWORD_OR_STARTED
                        retryCount = 0
                        scheduleNextStep(2500)
                    } else {
                        retryOrFail(8, 2500, "Authentication app option not found")
                    }
                }
            }

            FlowState.TFA_WAIT_PASSWORD_OR_STARTED -> {
                val pass = et2faPassword.text.toString().ifEmpty { etPassword.text.toString() }
                val safePass = JSONObject.quote(pass)
                val js = """
                    (function() {
                        $reactHelpersJs
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');
                        if (passInp) {
                            setReactVal(passInp, $safePass);
                            if (!clickByText(['confirm', 'next', 'verify', 'submit'], 'button, [role="button"]')) {
                                pressEnter(passInp);
                            }
                            return { status: 'password_submitted' };
                        }
                        if (clickByText(['get started'], 'button, [role="button"], a')) {
                            return { status: 'get_started_clicked' };
                        }
                        var codeInp = document.querySelector('input[data-testid="ocfEnterTextTextInput"], input[name="verfication_code"]');
                        if (codeInp) return { status: 'code_requested' };
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "password_submitted" -> {
                            appendLog("🔑 2FA password submitted.")
                            retryCount = 0
                            scheduleNextStep(2500)
                        }
                        "get_started_clicked" -> {
                            appendLog("🚀 Clicked Get Started. Waiting for QR page...")
                            currentState = FlowState.TFA_WAIT_CANT_SCAN
                            retryCount = 0
                            scheduleNextStep(4000)
                        }
                        "code_requested" -> {
                            appendLog("⏳ Verification code requested for 2FA!")
                            isRunning = false
                        }
                        else -> {
                            retryOrFail(8, 2500, "Waiting for Password or Get Started button")
                        }
                    }
                }
            }

            FlowState.TFA_WAIT_CANT_SCAN -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickByText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "enter key", "trouble scanning"], 'a, button, span, [role="button"], div')) {
                            return { status: 'clicked' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "clicked") {
                        appendLog("✅ Clicked 'Can't scan the QR code?'.")
                        currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                        retryCount = 0
                        scheduleNextStep(2500)
                    } else {
                        retryOrFail(8, 2500, "'Can't scan the QR code?' link not found")
                    }
                }
            }

            FlowState.TFA_EXTRACT_KEY_AND_NEXT -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        var text = document.body.innerText || '';
                        var key = '';
                        var otpLink = document.querySelector('a[href*="otpauth://"]');
                        if (otpLink) {
                            var mOtp = otpLink.href.match(/secret=([A-Z2-7]{12,32})/i);
                            if (mOtp) key = mOtp[1].toUpperCase();
                        }
                        if (!key) {
                            var candidates = document.querySelectorAll('span, div, code, p, strong, b');
                            for (var i = 0; i < candidates.length; i++) {
                                var t = (candidates[i].innerText || '').trim();
                                var clean = t.replace(/\s+/g, '');
                                if (/^[A-Z2-7]{12,32}$/.test(clean) && candidates[i].children.length === 0) {
                                    key = clean;
                                    break;
                                }
                            }
                        }
                        if (!key) {
                            var m = text.match(/\b([A-Z2-7]{12,32})\b/);
                            if (m) key = m[1];
                        }
                        if (key) {
                            clickByText(['next'], 'button, [role="button"]');
                            return { status: 'found', key: key };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "found") {
                        val key = obj.optString("key")
                        extractedKey = key
                        tvTotpKeyDisplay.text = key
                        etSecretKey.setText(key)
                        appendLog("🔐 Secret Key Extracted: $key")
                        currentState = FlowState.TFA_SUBMIT_TOTP
                        retryCount = 0
                        scheduleNextStep(2500)
                    } else {
                        retryOrFail(6, 2000, "Could not extract 2FA Secret Key")
                    }
                }
            }

            FlowState.TFA_SUBMIT_TOTP -> {
                val key = extractedKey.ifEmpty { etSecretKey.text.toString().trim() }
                val totp = TotpHelper.generateTotp(key)
                if (totp.isEmpty()) {
                    appendLog("❌ Invalid Secret Key for TOTP.")
                    stopAutomation()
                    return
                }
                appendLog("⚡ Auto-submitting TOTP: $totp")
                submitTotpCode(totp)
                currentState = FlowState.TFA_WAIT_DONE
                retryCount = 0
                scheduleNextStep(3000)
            }

            FlowState.TFA_WAIT_DONE -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickByText(['done', 'got it', 'close'], 'button, [role="button"]')) {
                            return { status: 'done' };
                        }
                        var txt = (document.body.innerText || '').toLowerCase();
                        if (txt.indexOf("you're all set") !== -1 || txt.indexOf("backup code") !== -1) {
                            return { status: 'done' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "done") {
                        appendLog("🎉 2FA Setup Completed!")
                        extractCookiesNow()
                        stopAutomation()
                    } else {
                        extractCookiesNow()
                        retryOrFail(5, 2000, "Waiting for Done screen (check Cookies above)")
                    }
                }
            }

            FlowState.IDLE -> stopAutomation()
        }
    }

    private fun submitTotpCode(totp: String) {
        val safeTotp = JSONObject.quote(totp)
        val js = """
            (function() {
                $reactHelpersJs
                var inp = document.querySelector('input[type="text"], input[type="tel"], input[type="number"], input[autocomplete="one-time-code"]');
                if (!inp) return { ok: false };
                setReactVal(inp, $safeTotp);
                if (!clickByText(['confirm', 'verify', 'next', 'done', 'submit'], 'button, [role="button"]')) {
                    pressEnter(inp);
                }
                return { ok: true };
            })();
        """.trimIndent()
        evalJs(js) { obj ->
            if (obj?.optBoolean("ok") == true) {
                appendLog("✅ TOTP code submitted.")
            } else {
                appendLog("⚠️ TOTP input box not found yet.")
            }
        }
    }

    private fun retryOrFail(maxRetries: Int, delayMs: Long, errMsg: String) {
        retryCount++
        if (retryCount <= maxRetries) {
            appendLog("⏳ Retrying ($retryCount/$maxRetries)...")
            scheduleNextStep(delayMs)
        } else {
            appendLog("❌ $errMsg (Tap 'Show Browser' to inspect)")
            stopAutomation()
        }
    }

    private fun evalJs(script: String, callback: (JSONObject?) -> Unit) {
        webView.evaluateJavascript(script) { raw ->
            if (raw == null || raw == "null") {
                callback(null)
                return@evaluateJavascript
            }
            try {
                val obj = if (raw.startsWith("\"")) {
                    val unescaped = JSONTokener(raw).nextValue().toString()
                    JSONObject(unescaped)
                } else {
                    JSONObject(raw)
                }
                callback(obj)
            } catch (_: Exception) {
                callback(null)
            }
        }
    }

    private fun getRawCookies(): String {
        val cm = CookieManager.getInstance()
        cm.flush()
        return cm.getCookie("https://x.com") ?: ""
    }

    private fun extractCookiesNow() {
        val raw = getRawCookies()
        if (raw.isEmpty()) return

        val map = LinkedHashMap<String, String>()
        for (part in raw.split(";")) {
            val trimmed = part.trim()
            val eqIdx = trimmed.indexOf('=')
            if (eqIdx > 0) {
                val name = trimmed.substring(0, eqIdx).trim()
                val value = trimmed.substring(eqIdx + 1).trim()
                if (!blockedCookies.contains(name) && value.isNotEmpty()) {
                    map[name] = value
                }
            }
        }
        val formatted = map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        if (formatted.isNotEmpty()) {
            extractedCookies = formatted
            tvCookiesDisplay.text = formatted
            appendLog("🍪 Extracted ${map.size} unique cookies.")
        }
    }

    private fun saveFilesToDownloads() {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var savedCount = 0
        if (extractedCookies.isNotEmpty()) {
            if (writeDownloadFile("cookies_$ts.txt", extractedCookies)) savedCount++
        }
        val keyToSave = extractedKey.ifEmpty { etSecretKey.text.toString().trim() }
        if (keyToSave.isNotEmpty()) {
            if (writeDownloadFile("totp_key_$ts.txt", keyToSave)) savedCount++
        }
        if (savedCount > 0) {
            appendLog("💾 Saved $savedCount file(s) to Download/SahadTool/")
            toast("Saved to Download/SahadTool/")
        } else {
            toast("Nothing to save yet!")
        }
    }

    private fun writeDownloadFile(fileName: String, content: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SahadTool")
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
                    true
                } else false
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "SahadTool"
                )
                if (!dir.exists()) dir.mkdirs()
                FileOutputStream(File(dir, fileName)).use { it.write(content.toByteArray()) }
                true
            }
        } catch (e: Exception) {
            appendLog("❌ Save error: ${e.message}")
            false
        }
    }

    private fun copyToClipboard(label: String, text: String) {
        val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
        toast("$label copied!")
    }

    private fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$time] $msg\n"
        val child = logScrollView.getChildAt(0)
        val atBottom = child == null ||
            (child.bottom <= logScrollView.height + logScrollView.scrollY + 60)

        tvLog.append(line)
        if (atBottom) {
            logScrollView.post { logScrollView.fullScroll(View.FOCUS_DOWN) }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        stopAutomation()
        super.onDestroy()
    }
}
