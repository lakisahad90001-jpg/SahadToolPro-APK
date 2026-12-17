import os

base = os.path.expanduser("~/SahadToolAPK")

layout_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#050811"
    android:orientation="vertical">

    <!-- Header -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="#0B1120"
        android:orientation="vertical"
        android:paddingHorizontal="14dp"
        android:paddingVertical="12dp">

        <TextView
            android:id="@+id/tvHeader"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Sahad Tool Pro"
            android:textColor="#FFFFFF"
            android:textSize="20sp"
            android:textStyle="bold" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="X Login + 2FA + Cookie Extractor"
            android:textColor="#9CA3AF"
            android:textSize="11sp" />
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="12dp">

            <!-- 1. Login Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="10dp"
                    android:text="1. X (Twitter) Login"
                    android:textColor="#60A5FA"
                    android:textSize="15sp"
                    android:textStyle="bold" />

                <EditText
                    android:id="@+id/etEmail"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:hint="Email (অথবা নিচে Username দিন)"
                    android:inputType="textEmailAddress"
                    android:paddingHorizontal="12dp"
                    android:textColor="#F9FAFB"
                    android:textColorHint="#6B7280"
                    android:textSize="13sp" />

                <EditText
                    android:id="@+id/etUsername"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:hint="Username (Email দিলে খালি রাখুন)"
                    android:inputType="text"
                    android:paddingHorizontal="12dp"
                    android:textColor="#F9FAFB"
                    android:textColorHint="#6B7280"
                    android:textSize="13sp" />

                <EditText
                    android:id="@+id/etPassword"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="10dp"
                    android:background="@drawable/input_bg"
                    android:hint="Password"
                    android:inputType="textPassword"
                    android:paddingHorizontal="12dp"
                    android:textColor="#F9FAFB"
                    android:textColorHint="#6B7280"
                    android:textSize="13sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <Button
                        android:id="@+id/btnStartLogin"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="1.8"
                        android:background="@drawable/btn_primary"
                        android:text="🚀 Start Login"
                        android:textAllCaps="false"
                        android:textColor="#FFFFFF"
                        android:textSize="13sp"
                        android:textStyle="bold" />

                    <Button
                        android:id="@+id/btnStop"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="0.9"
                        android:background="@drawable/btn_gold"
                        android:text="🛑 Stop"
                        android:textAllCaps="false"
                        android:textColor="#FFFFFF"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <Button
                        android:id="@+id/btnClearSession"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_weight="0.9"
                        android:background="@drawable/btn_dark"
                        android:text="🧹 Reset"
                        android:textAllCaps="false"
                        android:textColor="#D1D5DB"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

            <!-- Live Log Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:text="Live Log"
                    android:textColor="#34D399"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <ScrollView
                    android:id="@+id/logScrollView"
                    android:layout_width="match_parent"
                    android:layout_height="140dp"
                    android:background="@drawable/input_bg"
                    android:nestedScrollingEnabled="true"
                    android:padding="10dp">

                    <TextView
                        android:id="@+id/tvLog"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:fontFamily="monospace"
                        android:text="Ready. Enter credentials and press Start Login."
                        android:textColor="#A7F3D0"
                        android:textIsSelectable="true"
                        android:textSize="11sp" />
                </ScrollView>
            </LinearLayout>

            <!-- Live WebView Card (Right below Live Log, slightly larger) -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="🌐 Live WebView"
                        android:textColor="#38BDF8"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <Button
                        android:id="@+id/btnToggleBrowser"
                        android:layout_width="wrap_content"
                        android:layout_height="30dp"
                        android:background="@drawable/btn_dark"
                        android:paddingHorizontal="10dp"
                        android:text="🙈 Hide"
                        android:textAllCaps="false"
                        android:textColor="#E5E7EB"
                        android:textSize="11sp" />
                </LinearLayout>

                <FrameLayout
                    android:id="@+id/webViewContainer"
                    android:layout_width="match_parent"
                    android:layout_height="240dp"
                    android:background="@drawable/input_bg"
                    android:padding="2dp">

                    <WebView
                        android:id="@+id/webView"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent" />
                </FrameLayout>
            </LinearLayout>

            <!-- 2. Verification Code Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:text="2. Verification Code"
                    android:textColor="#FBBF24"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <EditText
                        android:id="@+id/etVerifCode"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginEnd="8dp"
                        android:layout_weight="1.3"
                        android:background="@drawable/input_bg"
                        android:hint="Email / Verification Code"
                        android:inputType="text"
                        android:paddingHorizontal="12dp"
                        android:textColor="#F9FAFB"
                        android:textColorHint="#6B7280"
                        android:textSize="13sp" />

                    <Button
                        android:id="@+id/btnSubmitCode"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_green"
                        android:text="✅ Submit Code"
                        android:textAllCaps="false"
                        android:textColor="#FFFFFF"
                        android:textSize="13sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>

            <!-- 3. 2FA Setup Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:text="3. 2FA Setup &amp; TOTP"
                    android:textColor="#A78BFA"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <EditText
                    android:id="@+id/et2faPassword"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:hint="2FA Password (ফাঁকা রাখলে Login Password নিবে)"
                    android:inputType="textPassword"
                    android:paddingHorizontal="12dp"
                    android:textColor="#F9FAFB"
                    android:textColorHint="#6B7280"
                    android:textSize="13sp" />

                <Button
                    android:id="@+id/btnStart2fa"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="10dp"
                    android:background="@drawable/btn_primary"
                    android:text="🔐 Start 2FA Setup"
                    android:textAllCaps="false"
                    android:textColor="#FFFFFF"
                    android:textStyle="bold" />

                <EditText
                    android:id="@+id/etSecretKey"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:hint="2FA Secret Key (অটো বা ম্যানুয়াল)"
                    android:inputType="textCapCharacters"
                    android:paddingHorizontal="12dp"
                    android:textColor="#F9FAFB"
                    android:textColorHint="#6B7280"
                    android:textSize="13sp" />

                <Button
                    android:id="@+id/btnGenTotp"
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:background="@drawable/btn_gold"
                    android:text="⚡ Generate &amp; Submit TOTP"
                    android:textAllCaps="false"
                    android:textColor="#FFFFFF"
                    android:textStyle="bold" />
            </LinearLayout>

            <!-- 2FA Key Result Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="6dp"
                    android:text="2FA Secret Key"
                    android:textColor="#FBBF24"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvTotpKeyDisplay"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:fontFamily="monospace"
                    android:padding="10dp"
                    android:text="Not extracted yet"
                    android:textColor="#FDE68A"
                    android:textIsSelectable="true"
                    android:textSize="13sp" />

                <Button
                    android:id="@+id/btnCopyKey"
                    android:layout_width="match_parent"
                    android:layout_height="42dp"
                    android:background="@drawable/btn_dark"
                    android:text="📋 Copy 2FA Key"
                    android:textAllCaps="false"
                    android:textColor="#F9FAFB" />
            </LinearLayout>

            <!-- Cookies Result Card -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="20dp"
                android:background="@drawable/card_bg"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="6dp"
                    android:text="Cookies"
                    android:textColor="#34D399"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvCookiesDisplay"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="8dp"
                    android:background="@drawable/input_bg"
                    android:fontFamily="monospace"
                    android:maxLines="6"
                    android:padding="10dp"
                    android:text="No cookies extracted yet"
                    android:textColor="#D1FAE5"
                    android:textIsSelectable="true"
                    android:textSize="11sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <Button
                        android:id="@+id/btnCopyCookies"
                        android:layout_width="0dp"
                        android:layout_height="42dp"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_green"
                        android:text="📋 Copy Cookies"
                        android:textAllCaps="false"
                        android:textColor="#FFFFFF"
                        android:textSize="13sp" />

                    <Button
                        android:id="@+id/btnSaveFile"
                        android:layout_width="0dp"
                        android:layout_height="42dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_dark"
                        android:text="💾 Save File"
                        android:textAllCaps="false"
                        android:textColor="#F9FAFB"
                        android:textSize="13sp" />
                </LinearLayout>
            </LinearLayout>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
'''

main_kt = r'''package com.sahad.toolpro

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
    private lateinit var btnStop: Button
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
    private var browserVisible = true
    private var isRunning = false
    private var stepRunnable: Runnable? = null

    private enum class FlowState {
        IDLE,
        LOGIN_WAIT_USER_INPUT,
        LOGIN_CLICK_NEXT,
        LOGIN_WAIT_NEXT_SCREEN,
        LOGIN_CLICK_SIGN_IN,
        LOGIN_WAIT_HOME,
        TFA_CLICK_AUTH_APP,
        TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED,
        TFA_WAIT_CANT_SCAN,
        TFA_EXTRACT_KEY_AND_NEXT,
        TFA_SUBMIT_TOTP,
        TFA_WAIT_DONE
    }

    private var currentState = FlowState.IDLE
    private var isEmailLoginMode = false
    private var waitingFor2faCode = false
    private var loopTicks = 0
    private var extractedKey = ""
    private var extractedCookies = ""

    private val blockedCookies = setOf("IDE", "__cuid", "NID", "__cf_bm")

    private val reactHelpersJs = """
        function isVisible(el) {
            if (!el) return false;
            var r = el.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        }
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
        function clickAction(el) {
            if (!el) return false;
            try { el.scrollIntoView({ block: 'center' }); } catch(e) {}
            ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(function(ev) {
                try {
                    el.dispatchEvent(new MouseEvent(ev, { bubbles: true, cancelable: true, view: window }));
                } catch(e) {}
            });
            try { el.click(); } catch(e) {}
            return true;
        }
        function clickButtonExactOrMatch(texts) {
            var els = Array.prototype.slice.call(
                document.querySelectorAll('button, [role="button"], input[type="submit"], a')
            ).filter(function(el) {
                return isVisible(el) && !el.disabled && el.getAttribute('aria-disabled') !== 'true';
            });
            for (var j = 0; j < texts.length; j++) {
                for (var i = 0; i < els.length; i++) {
                    var t = (els[i].innerText || els[i].value || els[i].textContent || '').trim().toLowerCase();
                    if (t === texts[j]) return clickAction(els[i]);
                }
            }
            for (var j = 0; j < texts.length; j++) {
                for (var i = 0; i < els.length; i++) {
                    var t = (els[i].innerText || els[i].value || els[i].textContent || '').trim().toLowerCase();
                    if (t.length < 40 && t.indexOf(texts[j]) !== -1) return clickAction(els[i]);
                }
            }
            return false;
        }
        function clickSmallText(texts) {
            var els = Array.prototype.slice.call(
                document.querySelectorAll('a, button, [role="button"], span, label, div')
            ).filter(function(el) {
                return isVisible(el) && el.children.length <= 2;
            });
            for (var j = 0; j < texts.length; j++) {
                for (var i = 0; i < els.length; i++) {
                    var t = (els[i].innerText || els[i].textContent || '').trim().toLowerCase();
                    if (t.length > 0 && t.length < 70 && t.indexOf(texts[j]) !== -1) {
                        return clickAction(els[i]);
                    }
                }
            }
            return false;
        }
        function findCodeInput() {
            var selectors = [
                'input[data-testid="ocfEnterTextTextInput"]',
                'input[name="verfication_code"]',
                'input[name="verification_code"]',
                'input[name="code"]',
                'input[autocomplete="one-time-code"]',
                'input[inputmode="numeric"]'
            ];
            for (var i = 0; i < selectors.length; i++) {
                var el = document.querySelector(selectors[i]);
                if (el && isVisible(el)) return el;
            }
            var bodyTxt = (document.body.innerText || '').toLowerCase();
            if (bodyTxt.indexOf('code') !== -1 || bodyTxt.indexOf('verify') !== -1 ||
                bodyTxt.indexOf('sent') !== -1 || bodyTxt.indexOf('email') !== -1 ||
                bodyTxt.indexOf('confirm') !== -1) {
                var anyInputs = document.querySelectorAll('input[type="text"], input[type="tel"], input[type="number"], input:not([type])');
                for (var k = 0; k < anyInputs.length; k++) {
                    var inp = anyInputs[k];
                    var idStr = ((inp.id || '') + ' ' + (inp.name || '') + ' ' + (inp.autocomplete || '')).toLowerCase();
                    if (isVisible(inp) && idStr.indexOf('username') === -1 && idStr.indexOf('email') === -1 && inp.type !== 'password') {
                        return inp;
                    }
                }
            }
            return null;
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
        btnStop = findViewById(R.id.btnStop)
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

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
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

        webView.setOnTouchListener { v, _ ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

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
                lp.height = (240 * resources.displayMetrics.density).toInt()
                btnToggleBrowser.text = "🙈 Hide"
            } else {
                lp.height = 1
                btnToggleBrowser.text = "👁️ Show"
            }
            webViewContainer.layoutParams = lp
        }

        btnStop.setOnClickListener {
            if (isRunning) {
                stopAutomation()
                appendLog("🛑 Automation stopped by user.")
            } else {
                toast("Already stopped")
            }
        }

        btnClearSession.setOnClickListener {
            stopAutomation()
            waitingFor2faCode = false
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
            waitingFor2faCode = false
            isEmailLoginMode = email.isNotEmpty()
            tvLog.text = ""
            extractedKey = ""
            extractedCookies = ""
            tvTotpKeyDisplay.text = "Not extracted yet"
            tvCookiesDisplay.text = "Waiting..."

            CookieManager.getInstance().removeAllCookies {
                CookieManager.getInstance().flush()
                val modeStr = if (isEmailLoginMode) "Email Mode" else "Username Mode"
                appendLog("🚀 Starting X Login ($modeStr)...")
                isRunning = true
                currentState = FlowState.LOGIN_WAIT_USER_INPUT
                loopTicks = 0
                webView.loadUrl("https://x.com/i/flow/login")
                scheduleNextStep(2000)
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
                    var inp = findCodeInput();
                    if (!inp) {
                        inp = document.querySelector('input[type="text"], input[type="tel"], input[type="number"]');
                    }
                    if (!inp || !isVisible(inp)) return { ok: false };
                    setReactVal(inp, $safeCode);
                    setTimeout(function() {
                        if (!clickButtonExactOrMatch(['next', 'continue', 'verify', 'submit', 'confirm'])) {
                            pressEnter(inp);
                        }
                    }, 500);
                    return { ok: true };
                })();
            """.trimIndent()
            evalJs(js) { obj ->
                if (obj?.optBoolean("ok") == true) {
                    appendLog("✅ Verification code submitted.")
                    etVerifCode.setText("")
                    isRunning = true
                    loopTicks = 0
                    if (waitingFor2faCode) {
                        waitingFor2faCode = false
                        currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                    } else {
                        currentState = FlowState.LOGIN_WAIT_HOME
                    }
                    scheduleNextStep(2000)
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
        waitingFor2faCode = false
        appendLog("🔐 Navigating to 2FA Setup...")
        isRunning = true
        currentState = FlowState.TFA_CLICK_AUTH_APP
        loopTicks = 0
        webView.loadUrl("https://x.com/settings/account/login_verification")
        scheduleNextStep(2500)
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

    private fun heartbeatLog(msg: String) {
        loopTicks++
        if (loopTicks == 1 || loopTicks % 5 == 0) {
            appendLog("$msg (#$loopTicks)")
        }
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
                        if (!inp || !isVisible(inp)) return { status: 'waiting' };
                        setReactVal(inp, $safeId);
                        return { status: 'filled' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "filled") {
                        appendLog("✏️ Input filled. Clicking Continue/Next...")
                        currentState = FlowState.LOGIN_CLICK_NEXT
                        loopTicks = 0
                        scheduleNextStep(700)
                    } else {
                        heartbeatLog("⏳ Waiting for Email/Username box...")
                        scheduleNextStep(1500)
                    }
                }
            }

            FlowState.LOGIN_CLICK_NEXT -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp && isVisible(passInp)) return { status: 'moved_to_password' };
                        var codeInp = findCodeInput();
                        if (codeInp && !document.querySelector('#jf-input-username_or_email')) {
                            return { status: 'moved_to_code' };
                        }
                        var clicked = clickButtonExactOrMatch(['continue', 'next', 'পরবর্তী', 'চালিয়ে যান', 'forward']);
                        if (!clicked) {
                            var sub = document.querySelector('button[type="submit"]:not([disabled])');
                            if (sub && isVisible(sub)) clicked = clickAction(sub);
                        }
                        if (!clicked) {
                            var inp = document.querySelector('#jf-input-username_or_email, input[autocomplete="username"], input[name="text"]');
                            if (inp) pressEnter(inp);
                        }
                        return { status: clicked ? 'clicked' : 'enter_sent' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "moved_to_password", "moved_to_code" -> {
                            currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN
                            loopTicks = 0
                            scheduleNextStep(500)
                        }
                        else -> {
                            heartbeatLog("➡️ Clicking Continue/Next...")
                            currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN
                            scheduleNextStep(1800)
                        }
                    }
                }
            }

            FlowState.LOGIN_WAIT_NEXT_SCREEN -> {
                val cookies = getRawCookies()
                val url = webView.url ?: ""
                if (cookies.contains("auth_token=") || url.contains("/home")) {
                    appendLog("🎉 Login successful!")
                    extractCookiesNow()
                    start2faFlow()
                    return
                }

                val pass = etPassword.text.toString()
                val userFallback = etUsername.text.toString().trim()
                val safePass = JSONObject.quote(pass)
                val safeUser = JSONObject.quote(userFallback)
                val js = """
                    (function() {
                        $reactHelpersJs
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp && isVisible(passInp)) {
                            setReactVal(passInp, $safePass);
                            return { status: 'password_filled' };
                        }
                        var userInp = document.querySelector('#jf-input-username_or_email, input[autocomplete="username"], input[name="text"]');
                        if (userInp && isVisible(userInp)) {
                            return { status: 'still_on_user_screen' };
                        }
                        var codeInp = findCodeInput();
                        if (codeInp) {
                            var bodyText = (document.body.innerText || '').toLowerCase();
                            if (!$isEmailLoginMode && (bodyText.indexOf('phone') !== -1 || bodyText.indexOf('username') !== -1) && $safeUser.length > 0) {
                                setReactVal(codeInp, $safeUser);
                                setTimeout(function() { clickButtonExactOrMatch(['next', 'continue']); }, 500);
                                return { status: 'username_challenge_auto' };
                            }
                            return { status: 'code_requested' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "password_filled" -> {
                            appendLog("🔑 Password filled. Clicking Log in...")
                            currentState = FlowState.LOGIN_CLICK_SIGN_IN
                            loopTicks = 0
                            scheduleNextStep(700)
                        }
                        "username_challenge_auto" -> {
                            appendLog("🛡️ Username challenge auto-filled.")
                            loopTicks = 0
                            scheduleNextStep(2000)
                        }
                        "code_requested" -> {
                            appendLog("⏳ Verification code requested! Enter code below & tap Submit Code.")
                            waitingFor2faCode = false
                            isRunning = false
                        }
                        "still_on_user_screen" -> {
                            // Keep clicking Continue/Next until it advances!
                            currentState = FlowState.LOGIN_CLICK_NEXT
                            scheduleNextStep(900)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for next screen...")
                            scheduleNextStep(1500)
                        }
                    }
                }
            }

            FlowState.LOGIN_CLICK_SIGN_IN -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (!passInp || !isVisible(passInp)) {
                            return { status: 'already_advanced' };
                        }
                        var btn = document.querySelector('[data-testid="LoginForm_Login_Button"]');
                        var clicked = false;
                        if (btn && isVisible(btn) && !btn.disabled) {
                            clicked = clickAction(btn);
                        } else {
                            clicked = clickButtonExactOrMatch(['log in', 'sign in', 'continue', 'next', 'লগ ইন']);
                        }
                        if (!clicked) {
                            var sub = document.querySelector('button[type="submit"]:not([disabled])');
                            if (sub && isVisible(sub)) clicked = clickAction(sub);
                        }
                        if (!clicked) pressEnter(passInp);
                        return { status: clicked ? 'clicked' : 'enter_sent' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "already_advanced") {
                        currentState = FlowState.LOGIN_WAIT_HOME
                        loopTicks = 0
                        scheduleNextStep(500)
                    } else {
                        heartbeatLog("🚀 Clicking Log in...")
                        currentState = FlowState.LOGIN_WAIT_HOME
                        scheduleNextStep(2200)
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
                    val js = """
                        (function() {
                            $reactHelpersJs
                            var passInp = document.querySelector('input[name="password"], input[type="password"]');
                            if (passInp && isVisible(passInp)) return { status: 'still_on_password' };
                            var codeInp = findCodeInput();
                            if (codeInp) return { status: 'code_requested' };
                            return { status: 'waiting' };
                        })();
                    """.trimIndent()
                    evalJs(js) { obj ->
                        when (obj?.optString("status")) {
                            "still_on_password" -> {
                                currentState = FlowState.LOGIN_CLICK_SIGN_IN
                                scheduleNextStep(1000)
                            }
                            "code_requested" -> {
                                appendLog("⏳ Verification code requested! Enter code below & tap Submit Code.")
                                waitingFor2faCode = false
                                isRunning = false
                            }
                            else -> {
                                heartbeatLog("⏳ Waiting for Login to complete...")
                                scheduleNextStep(1800)
                            }
                        }
                    }
                }
            }

            FlowState.TFA_CLICK_AUTH_APP -> {
                val pass = et2faPassword.text.toString().ifEmpty { etPassword.text.toString() }
                val safePass = JSONObject.quote(pass)
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickSmallText(["can't scan the qr code", "can’t scan the qr code"])) {
                            return { status: 'qr_screen' };
                        }
                        if (clickButtonExactOrMatch(['get started'])) {
                            return { status: 'get_started_clicked' };
                        }
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');
                        if (passInp && isVisible(passInp)) {
                            return { status: 'password_screen' };
                        }
                        var codeInp = findCodeInput();
                        if (codeInp) {
                            return { status: 'code_screen' };
                        }
                        var cb = document.querySelector('input[type="checkbox"]');
                        if (cb && cb.checked) return { status: 'already_checked' };
                        if (clickSmallText(['authentication app'])) {
                            return { status: 'clicked' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "clicked", "already_checked" -> {
                            appendLog("✅ Clicked Authentication app.")
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                            loopTicks = 0
                            scheduleNextStep(1800)
                        }
                        "password_screen", "code_screen" -> {
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                            loopTicks = 0
                            scheduleNextStep(500)
                        }
                        "get_started_clicked" -> {
                            appendLog("🚀 Clicked Get Started.")
                            currentState = FlowState.TFA_WAIT_CANT_SCAN
                            loopTicks = 0
                            scheduleNextStep(2500)
                        }
                        "qr_screen" -> {
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(1500)
                        }
                        else -> {
                            heartbeatLog("⏳ Looking for Authentication app...")
                            scheduleNextStep(1800)
                        }
                    }
                }
            }

            FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED -> {
                val pass = et2faPassword.text.toString().ifEmpty { etPassword.text.toString() }
                val safePass = JSONObject.quote(pass)
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr"])) {
                            return { status: 'cant_scan_clicked' };
                        }
                        if (clickButtonExactOrMatch(['get started'])) {
                            return { status: 'get_started_clicked' };
                        }
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');
                        if (passInp && isVisible(passInp)) {
                            setReactVal(passInp, $safePass);
                            setTimeout(function() {
                                if (!clickButtonExactOrMatch(['confirm', 'next', 'continue', 'verify', 'submit'])) {
                                    pressEnter(passInp);
                                }
                            }, 500);
                            return { status: 'password_submitted' };
                        }
                        var codeInp = findCodeInput();
                        if (codeInp) {
                            return { status: 'code_requested' };
                        }
                        // Re-click Authentication app if page didn't react yet
                        clickSmallText(['authentication app']);
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "password_submitted" -> {
                            appendLog("🔑 2FA password submitted. Waiting...")
                            loopTicks = 0
                            scheduleNextStep(2000)
                        }
                        "code_requested" -> {
                            appendLog("⏳ 2FA Verification code requested! Enter code below & tap Submit Code.")
                            waitingFor2faCode = true
                            isRunning = false
                        }
                        "get_started_clicked" -> {
                            appendLog("🚀 Clicked Get Started. Waiting for QR page...")
                            currentState = FlowState.TFA_WAIT_CANT_SCAN
                            loopTicks = 0
                            scheduleNextStep(2500)
                        }
                        "cant_scan_clicked" -> {
                            appendLog("✅ Clicked 'Can't scan the QR code?'.")
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(2000)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for Password / Code / Get Started...")
                            scheduleNextStep(1800)
                        }
                    }
                }
            }

            FlowState.TFA_WAIT_CANT_SCAN -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "enter key", "trouble scanning"])) {
                            return { status: 'clicked' };
                        }
                        clickButtonExactOrMatch(['get started']);
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "clicked") {
                        appendLog("✅ Clicked 'Can't scan the QR code?'.")
                        currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                        loopTicks = 0
                        scheduleNextStep(2000)
                    } else {
                        heartbeatLog("⏳ Looking for 'Can't scan the QR code?'...")
                        scheduleNextStep(1800)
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
                            setTimeout(function() {
                                clickButtonExactOrMatch(['next', 'continue']);
                            }, 500);
                            return { status: 'found', key: key };
                        }
                        clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr"]);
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
                        loopTicks = 0
                        scheduleNextStep(2000)
                    } else {
                        heartbeatLog("⏳ Waiting for 2FA Secret Key...")
                        scheduleNextStep(1800)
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
                val safeTotp = JSONObject.quote(totp)
                val js = """
                    (function() {
                        $reactHelpersJs
                        var inp = document.querySelector('input[type="text"], input[type="tel"], input[type="number"], input[autocomplete="one-time-code"], input[inputmode="numeric"]');
                        if (!inp || !isVisible(inp)) {
                            clickButtonExactOrMatch(['next', 'continue']);
                            return { status: 'waiting' };
                        }
                        setReactVal(inp, $safeTotp);
                        setTimeout(function() {
                            if (!clickButtonExactOrMatch(['confirm', 'verify', 'next', 'continue', 'done', 'submit'])) {
                                pressEnter(inp);
                            }
                        }, 500);
                        return { status: 'submitted' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    if (obj?.optString("status") == "submitted") {
                        appendLog("⚡ Submitted TOTP: $totp")
                        currentState = FlowState.TFA_WAIT_DONE
                        loopTicks = 0
                        scheduleNextStep(2500)
                    } else {
                        heartbeatLog("⏳ Waiting for TOTP input box...")
                        scheduleNextStep(1500)
                    }
                }
            }

            FlowState.TFA_WAIT_DONE -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickButtonExactOrMatch(['done', 'got it', 'close'])) {
                            return { status: 'done' };
                        }
                        var txt = (document.body.innerText || '').toLowerCase();
                        if (txt.indexOf("you're all set") !== -1 || txt.indexOf("backup code") !== -1) {
                            return { status: 'done' };
                        }
                        clickButtonExactOrMatch(['confirm', 'verify', 'submit']);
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
                        heartbeatLog("⏳ Waiting for Done/Confirmation...")
                        scheduleNextStep(2000)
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
                if (!inp || !isVisible(inp)) return { ok: false };
                setReactVal(inp, $safeTotp);
                setTimeout(function() {
                    if (!clickButtonExactOrMatch(['confirm', 'verify', 'next', 'continue', 'done', 'submit'])) {
                        pressEnter(inp);
                    }
                }, 500);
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
'''

with open(os.path.join(base, "app/src/main/res/layout/activity_main.xml"), "w", encoding="utf-8") as f:
    f.write(layout_xml)

with open(os.path.join(base, "app/src/main/java/com/sahad/toolpro/MainActivity.kt"), "w", encoding="utf-8") as f:
    f.write(main_kt)

print("✅ Updated UI & Automation (No Timeout + Email/Username Flows)!")
