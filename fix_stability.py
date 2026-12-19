import os

# ============ Paths ============
res_dir = os.path.expanduser("~/SahadToolAPK/app/src/main")
java_dir = os.path.join(res_dir, "java/com/sahad/toolpro")
os.makedirs(java_dir, exist_ok=True)
os.makedirs(os.path.join(res_dir, "res/layout"), exist_ok=True)

# ============ 1. AndroidManifest.xml (আপডেট: CAMERA + TelegramBridgeActivity) ============
manifest_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.CAMERA" />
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
        <activity
            android:name=".TelegramBridgeActivity"
            android:exported="false"
            android:process=":tg_process"
            android:configChanges="orientation|screenSize|keyboardHidden|uiMode" />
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

# ============ 2. floating_overlay.xml (আপডেট: TG বাটন যোগ) ============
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

        <!-- Widget Top 2 Main Tabs -->
        <LinearLayout android:layout_width="match_parent" android:layout_height="34dp" android:layout_marginBottom="8dp" android:orientation="horizontal">
            <Button android:id="@+id/btnWMainMonitor" android:layout_width="0dp" android:layout_height="34dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="📊 Log &amp; Web" android:textAllCaps="false" android:textColor="#D1D5DB" android:textSize="12sp" android:textStyle="bold" />
            <Button android:id="@+id/btnWMainControl" android:layout_width="0dp" android:layout_height="34dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:padding="0dp" android:text="🛠️ Control" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="12sp" android:textStyle="bold" />
        </LinearLayout>

        <FrameLayout android:layout_width="match_parent" android:layout_height="310dp">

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

                <!-- NEW: Telegram Buttons -->
                <LinearLayout android:layout_width="match_parent" android:layout_height="36dp" android:layout_marginTop="8dp" android:orientation="horizontal">
                    <Button android:id="@+id/wBtnTgLogin" android:layout_width="0dp" android:layout_height="36dp" android:layout_marginEnd="6dp" android:layout_weight="1" android:background="@drawable/btn_dark" android:padding="0dp" android:text="✈️ TG Login" android:textAllCaps="false" android:textColor="#38BDF8" android:textSize="11sp" android:textStyle="bold" />
                    <Button android:id="@+id/wBtnTgAutoBot" android:layout_width="0dp" android:layout_height="36dp" android:layout_weight="1" android:background="@drawable/btn_primary" android:padding="0dp" android:text="🤖 TG Auto Bot" android:textAllCaps="false" android:textColor="#FFFFFF" android:textSize="11sp" android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
        </FrameLayout>
    </LinearLayout>
</FrameLayout>
'''

# ============ 3. activity_telegram.xml (নতুন) ============
activity_telegram_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <WebView
        android:id="@+id/webViewTg"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />
</FrameLayout>
'''

# ============ 4. TelegramBridgeActivity.kt (নতুন) ============
telegram_activity_kt = r'''package com.sahad.toolpro

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class TelegramBridgeActivity : AppCompatActivity() {

    companion object {
        const val ACTION_CODE_FOUND = "com.sahad.toolpro.TG_CODE_FOUND"
        const val EXTRA_CODE = "code"
        const val EXTRA_MODE = "mode"
        const val MODE_LOGIN = "login"
        const val MODE_AUTO = "auto"
    }

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_telegram)

        webView = findViewById(R.id.webViewTg)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(TgInterface(), "AndroidTg")

        webView.loadUrl("https://web.telegram.org/k/")

        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_LOGIN
        if (mode == MODE_AUTO) {
            webView.postDelayed({ clickGetCodeButton() }, 5000)
        }
    }

    private fun clickGetCodeButton() {
        val js = """
            (function() {
                var buttons = document.querySelectorAll('button, div[role="button"], .btn, .inline-button, .keyboard-button');
                var matched = [];
                for (var i = 0; i < buttons.length; i++) {
                    var txt = (buttons[i].innerText || '').trim().toLowerCase();
                    if (txt.includes('2fa') || txt.includes('email') || txt.includes('code') || txt.includes('get')) {
                        matched.push(buttons[i]);
                    }
                }
                if (matched.length === 3) {
                    matched[1].click();
                    return 'clicked middle: ' + (matched[1].innerText || '').trim();
                } else if (matched.length > 0) {
                    for (var j = 0; j < matched.length; j++) {
                        var t = (matched[j].innerText || '').toLowerCase();
                        if (t.includes('2fa') || t.includes('email')) {
                            matched[j].click();
                            return 'clicked fallback: ' + (matched[j].innerText || '').trim();
                        }
                    }
                }
                return 'not found';
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) { result ->
            Log.d("TgAuto", "Result: $result")
            webView.postDelayed({ readCodeFromMessages() }, 4000)
        }
    }

    private fun readCodeFromMessages() {
        val js = """
            (function() {
                var msgs = document.querySelectorAll('.message, .Message, div[data-message-id], .bubble');
                for (var i = msgs.length - 1; i >= 0; i--) {
                    var text = msgs[i].innerText || '';
                    var match = text.match(/\\b\\d{6,8}\\b/);
                    if (match) return match[0];
                }
                return 'no code';
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) { code ->
            Log.d("TgCode", "Code: $code")
            val cleanCode = code?.replace("\"", "")?.trim() ?: ""
            if (cleanCode.matches(Regex("\\d{6,8}"))) {
                val intent = Intent(ACTION_CODE_FOUND)
                intent.putExtra(EXTRA_CODE, cleanCode)
                sendBroadcast(intent)
            }
        }
    }

    inner class TgInterface {
        @JavascriptInterface
        fun onGetCodeClicked() {
            runOnUiThread { clickGetCodeButton() }
        }

        @JavascriptInterface
        fun sendMessage(text: String) {
            val js = """
                (function() {
                    var input = document.querySelector('.input-message-input, div[contenteditable="true"], .new-message-wrapper div[contenteditable]');
                    if (input) {
                        input.innerText = '$text';
                        input.dispatchEvent(new Event('input', {bubbles: true}));
                        var enterEvent = new KeyboardEvent('keydown', {key: 'Enter', bubbles: true});
                        input.dispatchEvent(enterEvent);
                        return 'sent';
                    }
                    return 'not found';
                })();
            """.trimIndent()
            webView.evaluateJavascript(js, null)
        }

        @JavascriptInterface
        fun readCodeNow() {
            runOnUiThread { readCodeFromMessages() }
        }
    }
}
'''

# ============ Write 4 files ============
with open(os.path.join(res_dir, "AndroidManifest.xml"), "w", encoding="utf-8") as f:
    f.write(manifest_xml)
with open(os.path.join(res_dir, "res/layout/floating_overlay.xml"), "w", encoding="utf-8") as f:
    f.write(overlay_xml)
with open(os.path.join(res_dir, "res/layout/activity_telegram.xml"), "w", encoding="utf-8") as f:
    f.write(activity_telegram_xml)
with open(os.path.join(java_dir, "TelegramBridgeActivity.kt"), "w", encoding="utf-8") as f:
    f.write(telegram_activity_kt)

# ============ 5. Patch FloatingToolService.kt ============
fs_path = os.path.join(java_dir, "FloatingToolService.kt")
with open(fs_path, "r", encoding="utf-8") as f:
    fs = f.read()

# 5.1 add variables
fs = fs.replace(
    '    private lateinit var wBtnCopyCookies: Button',
    '    private lateinit var wBtnCopyCookies: Button\n    private lateinit var wBtnTgLogin: Button\n    private lateinit var wBtnTgAutoBot: Button'
)

# 5.2 bind views
fs = fs.replace(
    '        wBtnCopyCookies = overlayView.findViewById(R.id.wBtnCopyCookies)',
    '        wBtnCopyCookies = overlayView.findViewById(R.id.wBtnCopyCookies)\n        wBtnTgLogin = overlayView.findViewById(R.id.wBtnTgLogin)\n        wBtnTgAutoBot = overlayView.findViewById(R.id.wBtnTgAutoBot)'
)

# 5.3 setup actions
fs = fs.replace(
    '        wBtnCopyCookies.setOnClickListener { ToolEngine.extractCookiesNow(); if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else ToolEngine.toast("No cookies yet") }',
    '''        wBtnCopyCookies.setOnClickListener { ToolEngine.extractCookiesNow(); if (ToolEngine.extractedCookies.isNotEmpty()) ToolEngine.copyToClipboard("X Cookies", ToolEngine.extractedCookies) else ToolEngine.toast("No cookies yet") }
        wBtnTgLogin.setOnClickListener {
            startActivity(Intent(this, TelegramBridgeActivity::class.java).apply {
                putExtra(TelegramBridgeActivity.EXTRA_MODE, TelegramBridgeActivity.MODE_LOGIN)
            })
        }
        wBtnTgAutoBot.setOnClickListener {
            startActivity(Intent(this, TelegramBridgeActivity::class.java).apply {
                putExtra(TelegramBridgeActivity.EXTRA_MODE, TelegramBridgeActivity.MODE_AUTO)
            })
        }'''
)

# 5.4 register broadcast receiver at end of onCreate (before closing brace of onCreate)
# Find the end of onCreate: after addListener/syncFromEngine lines
marker = '        ToolEngine.addListener(engineListener)\n        syncFromEngine()'
if marker in fs:
    fs = fs.replace(marker, marker + '''
        val codeReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                val code = i?.getStringExtra(TelegramBridgeActivity.EXTRA_CODE) ?: return
                wEtCode.setText(code)
                ToolEngine.submitCode(this@FloatingToolService, code) { wEtCode.setText("") }
            }
        }
        registerReceiver(codeReceiver, IntentFilter(TelegramBridgeActivity.ACTION_CODE_FOUND))''', 1)

with open(fs_path, "w", encoding="utf-8") as f:
    f.write(fs)

print("✅ ALL files created/updated: AndroidManifest (CAMERA + TG Activity), floating_overlay (TG buttons), activity_telegram.xml, TelegramBridgeActivity.kt, FloatingToolService.kt (TG buttons + receiver)")

