import os

base = os.path.expanduser("~/SahadToolAPK")
nojump_path = os.path.join(base, "app/src/main/java/com/sahad/toolpro/NoJumpScrollView.kt")
xml_path = os.path.join(base, "app/src/main/res/layout/activity_main.xml")
kt_path = os.path.join(base, "app/src/main/java/com/sahad/toolpro/MainActivity.kt")

nojump_kt = r'''package com.sahad.toolpro

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.ScrollView

class NoJumpScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ScrollView(context, attrs) {

    override fun requestChildFocus(child: View?, focused: View?) {
        // Freeze scroll: never auto-jump when child views gain focus or update text
    }

    override fun onRequestFocusInDescendants(direction: Int, previouslyFocusedRect: Rect?): Boolean {
        return false
    }
}
'''

layout_xml = r'''<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#050811">

    <!-- Main App Content -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Header -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#0B1120"
            android:orientation="vertical"
            android:paddingHorizontal="14dp"
            android:paddingVertical="10dp">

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

        <com.sahad.toolpro.NoJumpScrollView
            android:id="@+id/mainScrollView"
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
                    android:layout_marginBottom="10dp"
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

                <!-- 2. Verification Code Card -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="10dp"
                    android:background="@drawable/card_bg"
                    android:orientation="vertical"
                    android:padding="12dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="6dp"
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
                            android:layout_weight="1.1"
                            android:background="@drawable/input_bg"
                            android:hint="Code (অটো পেস্ট হবে)"
                            android:inputType="text"
                            android:paddingHorizontal="10dp"
                            android:textColor="#F9FAFB"
                            android:textColorHint="#6B7280"
                            android:textSize="12sp" />

                        <Button
                            android:id="@+id/btnSubmitCode"
                            android:layout_width="0dp"
                            android:layout_height="44dp"
                            android:layout_weight="1.1"
                            android:background="@drawable/btn_green"
                            android:text="📋 Paste &amp; Submit"
                            android:textAllCaps="false"
                            android:textColor="#FFFFFF"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>

                <!-- Side-by-Side Two Column Section: Left = Live Log | Right = Live WebView -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="10dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <!-- Left Column: Live Log -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/card_bg"
                        android:orientation="vertical"
                        android:padding="10dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="30dp"
                            android:layout_marginBottom="6dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="Live Log"
                                android:textColor="#34D399"
                                android:textSize="13sp"
                                android:textStyle="bold" />
                        </LinearLayout>

                        <com.sahad.toolpro.NoJumpScrollView
                            android:id="@+id/logScrollView"
                            android:layout_width="match_parent"
                            android:layout_height="220dp"
                            android:background="@drawable/input_bg"
                            android:nestedScrollingEnabled="true"
                            android:padding="8dp">

                            <TextView
                                android:id="@+id/tvLog"
                                android:layout_width="match_parent"
                                android:layout_height="wrap_content"
                                android:focusable="false"
                                android:focusableInTouchMode="false"
                                android:fontFamily="monospace"
                                android:text="Ready. Enter credentials and press Start Login."
                                android:textColor="#A7F3D0"
                                android:textIsSelectable="true"
                                android:textSize="10sp" />
                        </com.sahad.toolpro.NoJumpScrollView>
                    </LinearLayout>

                    <!-- Right Column: Live WebView -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/card_bg"
                        android:orientation="vertical"
                        android:padding="10dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="30dp"
                            android:layout_marginBottom="6dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:text="🌐 WebView"
                                android:textColor="#38BDF8"
                                android:textSize="12sp"
                                android:textStyle="bold" />

                            <Button
                                android:id="@+id/btnExpandWebView"
                                android:layout_width="wrap_content"
                                android:layout_height="28dp"
                                android:background="@drawable/btn_dark"
                                android:minWidth="0dp"
                                android:paddingHorizontal="8dp"
                                android:text="⛶ Full"
                                android:textAllCaps="false"
                                android:textColor="#E5E7EB"
                                android:textSize="11sp" />
                        </LinearLayout>

                        <FrameLayout
                            android:id="@+id/webViewContainer"
                            android:layout_width="match_parent"
                            android:layout_height="220dp"
                            android:background="@drawable/input_bg"
                            android:clipChildren="true"
                            android:clipToPadding="true"
                            android:padding="2dp">

                            <WebView
                                android:id="@+id/webView"
                                android:layout_width="match_parent"
                                android:layout_height="match_parent" />
                        </FrameLayout>
                    </LinearLayout>
                </LinearLayout>

                <!-- 3. 2FA Setup Card -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="10dp"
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
                    android:layout_marginBottom="10dp"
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
        </com.sahad.toolpro.NoJumpScrollView>
    </LinearLayout>

    <!-- Fullscreen WebView Overlay -->
    <LinearLayout
        android:id="@+id/fullscreenOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="#050811"
        android:orientation="vertical"
        android:visibility="gone">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#0B1120"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="14dp"
            android:paddingVertical="10dp">

            <TextView
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="🌐 Live WebView (Fullscreen)"
                android:textColor="#38BDF8"
                android:textSize="15sp"
                android:textStyle="bold" />

            <Button
                android:id="@+id/btnCloseFullscreen"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:background="@drawable/btn_gold"
                android:paddingHorizontal="14dp"
                android:text="✖ Minimize"
                android:textAllCaps="false"
                android:textColor="#FFFFFF"
                android:textSize="12sp"
                android:textStyle="bold" />
        </LinearLayout>

        <FrameLayout
            android:id="@+id/fullscreenWebContainer"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:background="#000000" />
    </LinearLayout>

</FrameLayout>
'''

main_kt = r'''package com.sahad.toolpro

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.EnumMap
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvHeader: TextView
    private lateinit var btnExpandWebView: Button
    private lateinit var webViewContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var fullscreenOverlay: LinearLayout
    private lateinit var fullscreenWebContainer: FrameLayout
    private lateinit var btnCloseFullscreen: Button

    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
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
    private lateinit var btnCopyKey: Button

    private lateinit var tvCookiesDisplay: TextView
    private lateinit var btnCopyCookies: Button
    private lateinit var btnSaveFile: Button

    private val handler = Handler(Looper.getMainLooper())
    private var isWebViewFullscreen = false
    private var lastMiniW = 0
    private var lastMiniH = 0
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
        TFA_WAIT_QR_OR_KEY,
        TFA_SUBMIT_TOTP,
        TFA_WAIT_DONE
    }

    private var currentState = FlowState.IDLE
    private var isEmailLoginMode = false
    private var waitingFor2faCode = false
    private var autoCopiedKey = false
    private var autoCopiedCookies = false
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
            try {
                el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'insertText', data: val }));
            } catch(e) {
                el.dispatchEvent(new Event('input', { bubbles: true }));
            }
            el.dispatchEvent(new Event('change', { bubbles: true }));
            if (el.value !== val) {
                try {
                    el.select();
                    document.execCommand('insertText', false, val);
                } catch(e) {}
            }
            return el.value.length > 0;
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
        function clickSendCodeExact() {
            var els = Array.prototype.slice.call(
                document.querySelectorAll('a, button, [role="button"], [role="link"], span')
            ).filter(function(el) {
                return isVisible(el) && !el.disabled && el.getAttribute('aria-disabled') !== 'true';
            });
            for (var i = 0; i < els.length; i++) {
                var t = (els[i].innerText || els[i].textContent || '').trim().toLowerCase();
                if (t === 'send code' || t === 'send email') {
                    var target = els[i].closest('a, button, [role="button"], [role="link"]') || els[i];
                    clickAction(els[i]);
                    if (target !== els[i]) clickAction(target);
                    return true;
                }
            }
            return false;
        }
        function clickSmallText(texts) {
            var els = Array.prototype.slice.call(
                document.querySelectorAll('a, button, [role="button"], [role="link"], span, label, p, div')
            ).filter(function(el) {
                return isVisible(el);
            });
            els.sort(function(a, b) {
                return (a.innerText || '').length - (b.innerText || '').length;
            });
            for (var j = 0; j < texts.length; j++) {
                for (var i = 0; i < els.length; i++) {
                    var t = (els[i].innerText || els[i].textContent || '').trim().toLowerCase();
                    if (t.length > 0 && t.length < 65 && t.indexOf(texts[j]) !== -1) {
                        var target = els[i].closest('a, button, [role="button"], [role="link"]') || els[i];
                        clickAction(els[i]);
                        if (target !== els[i]) clickAction(target);
                        return true;
                    }
                }
            }
            return false;
        }
        function hasCantScanOnPage() {
            var txt = (document.body.innerText || '').toLowerCase();
            return txt.indexOf("can't scan") !== -1 || txt.indexOf("can’t scan") !== -1 || txt.indexOf("cant scan") !== -1;
        }
        function hasXError() {
            var txt = (document.body.innerText || '').toLowerCase();
            return txt.indexOf('something went wrong') !== -1 || txt.indexOf('try again later') !== -1;
        }
        function findTotpInput() {
            var sels = [
                '[role="dialog"] input[autocomplete="one-time-code"]',
                '[role="dialog"] input[inputmode="numeric"]',
                '[role="dialog"] input[type="text"]',
                '[role="dialog"] input[type="tel"]',
                '[role="dialog"] input[type="number"]',
                'input[autocomplete="one-time-code"]',
                'input[inputmode="numeric"]',
                'input[name*="code"]',
                'input[id*="code"]',
                'input[data-testid="ocfEnterTextTextInput"]'
            ];
            for (var i = 0; i < sels.length; i++) {
                var list = document.querySelectorAll(sels[i]);
                for (var j = 0; j < list.length; j++) {
                    var el = list[j];
                    if (isVisible(el) && !el.closest('[role="search"]')) return el;
                }
            }
            var ae = document.activeElement;
            if (ae && ae.tagName === 'INPUT' && isVisible(ae) && !ae.closest('[role="search"]')) {
                var aet = (ae.type || 'text').toLowerCase();
                if (aet !== 'checkbox' && aet !== 'radio' && aet !== 'password' && aet !== 'hidden' && aet !== 'submit' && aet !== 'button') {
                    return ae;
                }
            }
            var all = document.querySelectorAll('input');
            for (var k = 0; k < all.length; k++) {
                var inp = all[k];
                var t = (inp.type || 'text').toLowerCase();
                var tid = ((inp.getAttribute('data-testid') || '') + ' ' + (inp.placeholder || '') + ' ' + (inp.id || '')).toLowerCase();
                if (isVisible(inp) && !inp.closest('[role="search"]') &&
                    tid.indexOf('search') === -1 && tid.indexOf('username') === -1 && tid.indexOf('email') === -1 &&
                    t !== 'checkbox' && t !== 'radio' && t !== 'password' && t !== 'hidden' && t !== 'submit' && t !== 'button') {
                    return inp;
                }
            }
            return null;
        }
        function is2faCompletedOnPage() {
            if (findTotpInput()) return false;
            var dialog = document.querySelector('[role="dialog"]');
            var txt = (document.body.innerText || '').toLowerCase();
            if (txt.indexOf("you're all set") !== -1 || txt.indexOf("you’re all set") !== -1 ||
                txt.indexOf("two-factor authentication is on") !== -1) {
                return true;
            }
            if (!dialog) {
                var cbs = document.querySelectorAll('input[type="checkbox"]');
                for (var i = 0; i < cbs.length; i++) {
                    if (cbs[i].checked) return true;
                }
                if (txt.indexOf('backup codes') !== -1 && txt.indexOf('additional methods') !== -1) {
                    return true;
                }
            }
            return false;
        }
        function extractQrDataUrl(allowSvg) {
            var imgs = document.querySelectorAll('img');
            for (var i = 0; i < imgs.length; i++) {
                var img = imgs[i];
                var r = img.getBoundingClientRect();
                if ((img.naturalWidth >= 80 && img.naturalHeight >= 80) || (r.width >= 90 && r.height >= 90)) {
                    try { img.scrollIntoView({ block: 'end', inline: 'center' }); } catch(e) {}
                    if (img.src && img.src.indexOf('data:image/') === 0) {
                        return { found: true, dataUrl: img.src };
                    }
                    try {
                        var c = document.createElement('canvas');
                        c.width = img.naturalWidth || r.width;
                        c.height = img.naturalHeight || r.height;
                        var ctx = c.getContext('2d');
                        ctx.fillStyle = '#FFFFFF';
                        ctx.fillRect(0, 0, c.width, c.height);
                        ctx.drawImage(img, 0, 0, c.width, c.height);
                        return { found: true, dataUrl: c.toDataURL('image/png') };
                    } catch(e) {
                        return { found: true, dataUrl: '' };
                    }
                }
            }
            var canvases = document.querySelectorAll('canvas');
            for (var j = 0; j < canvases.length; j++) {
                var cv = canvases[j];
                if (cv.width >= 80 && cv.height >= 80) {
                    try { cv.scrollIntoView({ block: 'end', inline: 'center' }); } catch(e) {}
                    try {
                        return { found: true, dataUrl: cv.toDataURL('image/png') };
                    } catch(e) {
                        return { found: true, dataUrl: '' };
                    }
                }
            }
            if (allowSvg) {
                var svgs = document.querySelectorAll('svg');
                for (var k = 0; k < svgs.length; k++) {
                    var sr = svgs[k].getBoundingClientRect();
                    if (sr.width >= 100 && sr.height >= 100) {
                        try { svgs[k].scrollIntoView({ block: 'end', inline: 'center' }); } catch(e) {}
                        return { found: true, dataUrl: '' };
                    }
                }
            }
            return { found: false, dataUrl: '' };
        }
        function findCodeInput() {
            var selectors = [
                'input[data-testid="ocfEnterTextTextInput"]',
                'input[name="verfication_code"]',
                'input[name="verification_code"]',
                'input[name="code"]',
                'input[autocomplete="one-time-code"]',
                'input[inputmode="numeric"]',
                'input[id*="code"]',
                'input[id*="otp"]'
            ];
            for (var i = 0; i < selectors.length; i++) {
                var list = document.querySelectorAll(selectors[i]);
                for (var j = 0; j < list.length; j++) {
                    if (isVisible(list[j]) && !list[j].closest('[role="search"]')) return list[j];
                }
            }
            var bodyTxt = (document.body.innerText || '').toLowerCase();
            if (bodyTxt.indexOf('code') !== -1 || bodyTxt.indexOf('verify') !== -1 ||
                bodyTxt.indexOf('sent') !== -1 || bodyTxt.indexOf('email') !== -1 ||
                bodyTxt.indexOf('confirm') !== -1) {
                var anyInputs = document.querySelectorAll('input[type="text"], input[type="tel"], input[type="number"], input:not([type])');
                for (var k = 0; k < anyInputs.length; k++) {
                    var inp = anyInputs[k];
                    var idStr = ((inp.id || '') + ' ' + (inp.name || '') + ' ' + (inp.autocomplete || '')).toLowerCase();
                    if (isVisible(inp) && !inp.closest('[role="search"]') && idStr.indexOf('username') === -1 && idStr.indexOf('email') === -1 && inp.type !== 'password') {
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

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isWebViewFullscreen) {
                    exitWebViewFullscreen()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun bindViews() {
        tvHeader = findViewById(R.id.tvHeader)
        btnExpandWebView = findViewById(R.id.btnExpandWebView)
        webViewContainer = findViewById(R.id.webViewContainer)
        webView = findViewById(R.id.webView)
        fullscreenOverlay = findViewById(R.id.fullscreenOverlay)
        fullscreenWebContainer = findViewById(R.id.fullscreenWebContainer)
        btnCloseFullscreen = findViewById(R.id.btnCloseFullscreen)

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
        val realUa = WebSettings.getDefaultUserAgent(this).replace("; wv", "")
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            userAgentString = realUa
        }
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(webView, true)

        // Independent scrolling inside Live Log and Live WebView
        logScrollView.setOnTouchListener { v, _ ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }
        webView.setOnTouchListener { v, _ ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        // Responsive scaling inside the right-hand mini WebView card
        webViewContainer.addOnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
            if (!isWebViewFullscreen) {
                val cw = right - left - webViewContainer.paddingLeft - webViewContainer.paddingRight
                val ch = bottom - top - webViewContainer.paddingTop - webViewContainer.paddingBottom
                if (cw > 20 && ch > 20 && (cw != lastMiniW || ch != lastMiniH)) {
                    lastMiniW = cw
                    lastMiniH = ch
                    applyMiniWebViewScale(cw, ch)
                }
            }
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

    private fun applyMiniWebViewScale(containerW: Int, containerH: Int) {
        val density = resources.displayMetrics.density
        val virtualW = (360f * density).toInt().coerceAtLeast(containerW)
        val scale = containerW.toFloat() / virtualW.toFloat()
        val virtualH = (containerH.toFloat() / scale).toInt().coerceAtLeast(containerH)

        webView.layoutParams = FrameLayout.LayoutParams(virtualW, virtualH)
        webView.pivotX = 0f
        webView.pivotY = 0f
        webView.scaleX = scale
        webView.scaleY = scale
    }

    private fun enterWebViewFullscreen() {
        if (isWebViewFullscreen) return
        isWebViewFullscreen = true
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.scaleX = 1.0f
        webView.scaleY = 1.0f
        webView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        fullscreenWebContainer.addView(webView)
        fullscreenOverlay.visibility = View.VISIBLE
    }

    private fun exitWebViewFullscreen() {
        if (!isWebViewFullscreen) return
        isWebViewFullscreen = false
        fullscreenOverlay.visibility = View.GONE
        (webView.parent as? ViewGroup)?.removeView(webView)
        webViewContainer.addView(webView)
        webViewContainer.post {
            val cw = webViewContainer.width - webViewContainer.paddingLeft - webViewContainer.paddingRight
            val ch = webViewContainer.height - webViewContainer.paddingTop - webViewContainer.paddingBottom
            if (cw > 20 && ch > 20) {
                lastMiniW = cw
                lastMiniH = ch
                applyMiniWebViewScale(cw, ch)
            }
        }
    }

    private fun setupListeners() {
        btnExpandWebView.setOnClickListener {
            enterWebViewFullscreen()
        }

        btnCloseFullscreen.setOnClickListener {
            exitWebViewFullscreen()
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
            autoCopiedKey = false
            autoCopiedCookies = false
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
            webView.clearCache(true)
            webView.loadUrl("about:blank")
            extractedKey = ""
            extractedCookies = ""
            tvTotpKeyDisplay.text = "Not extracted yet"
            tvCookiesDisplay.text = "No cookies extracted yet"
            etSecretKey.setText("")
            tvLog.text = ""
            appendLog("🧹 Session, storage & cookies cleared.")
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
            autoCopiedKey = false
            autoCopiedCookies = false
            isEmailLoginMode = email.isNotEmpty()
            tvLog.text = ""
            extractedKey = ""
            extractedCookies = ""
            tvTotpKeyDisplay.text = "Not extracted yet"
            tvCookiesDisplay.text = "Waiting..."

            CookieManager.getInstance().removeAllCookies {
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
                webView.clearCache(true)
                val modeStr = if (isEmailLoginMode) "Email Mode" else "Username Mode"
                appendLog("🚀 Starting X Login ($modeStr)...")
                isRunning = true
                currentState = FlowState.LOGIN_WAIT_USER_INPUT
                loopTicks = 0
                webView.loadUrl("https://x.com/i/flow/login")
                scheduleNextStep(2200)
            }
        }

        btnSubmitCode.setOnClickListener {
            var code = etVerifCode.text.toString().trim()
            if (code.isEmpty()) {
                val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = cb.primaryClip
                if (clip != null && clip.itemCount > 0) {
                    val pasted = clip.getItemAt(0).coerceToText(this).toString().trim()
                    if (pasted.isNotEmpty()) {
                        code = pasted
                        etVerifCode.setText(code)
                    }
                }
            }
            if (code.isEmpty()) {
                toast("Clipboard খালি! আগে কোড কপি করুন।")
                return@setOnClickListener
            }
            appendLog("📩 Submitting Verification Code ($code)...")
            val safeCode = JSONObject.quote(code)
            val js = """
                (function() {
                    $reactHelpersJs
                    var inp = findCodeInput();
                    if (!inp) {
                        var list = document.querySelectorAll('input[type="text"], input[type="tel"], input[type="number"]');
                        for (var i = 0; i < list.length; i++) {
                            if (isVisible(list[i]) && !list[i].closest('[role="search"]')) { inp = list[i]; break; }
                        }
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
                    scheduleNextStep(2500)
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
        autoCopiedKey = false
        autoCopiedCookies = false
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
                        if (hasXError()) return { status: 'x_error' };
                        var inp = document.querySelector('#jf-input-username_or_email, input[autocomplete="username"], input[name="text"]');
                        if (!inp || !isVisible(inp)) return { status: 'waiting' };
                        if (setReactVal(inp, $safeId) && inp.value.length > 0) {
                            return { status: 'filled' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X Error: 'Something went wrong'. Wait a moment and retry.")
                            stopAutomation()
                        }
                        "filled" -> {
                            appendLog("✏️ Input filled. Clicking Continue/Next...")
                            currentState = FlowState.LOGIN_CLICK_NEXT
                            loopTicks = 0
                            scheduleNextStep(700)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for Email/Username box...")
                            scheduleNextStep(1500)
                        }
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
                        if (hasXError()) return { status: 'x_error' };
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp && isVisible(passInp)) {
                            if (setReactVal(passInp, $safePass) && passInp.value.length > 0) {
                                return { status: 'password_filled' };
                            }
                            return { status: 'waiting' };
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
                        if (clickSendCodeExact()) {
                            return { status: 'send_code_clicked' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X Error: 'Something went wrong'. Wait a moment and retry.")
                            stopAutomation()
                        }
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
                        "send_code_clicked" -> {
                            appendLog("📨 Clicked 'Send code'. Waiting for code box...")
                            loopTicks = 0
                            scheduleNextStep(3000)
                        }
                        "code_requested" -> {
                            appendLog("⏳ Verification code requested! Copy code & tap Paste & Submit.")
                            waitingFor2faCode = false
                            isRunning = false
                        }
                        "still_on_user_screen" -> {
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
                val pass = etPassword.text.toString()
                val safePass = JSONObject.quote(pass)
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasXError()) return { status: 'x_error' };
                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (!passInp || !isVisible(passInp)) {
                            return { status: 'already_advanced' };
                        }
                        if (!passInp.value || passInp.value.length === 0) {
                            setReactVal(passInp, $safePass);
                            return { status: 'refilled' };
                        }
                        var btn = document.querySelector('[data-testid="LoginForm_Login_Button"]');
                        var clicked = false;
                        if (btn && isVisible(btn) && !btn.disabled && btn.getAttribute('aria-disabled') !== 'true') {
                            clicked = clickAction(btn);
                        } else {
                            clicked = clickButtonExactOrMatch(['log in', 'sign in', 'continue', 'next', 'submit', 'লগ ইন']);
                        }
                        if (!clicked) {
                            var sub = document.querySelector('button[type="submit"]:not([disabled])');
                            if (sub && isVisible(sub)) clicked = clickAction(sub);
                        }
                        if (!clicked) {
                            pressEnter(passInp);
                            return { status: 'enter_sent' };
                        }
                        return { status: 'clicked' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X Error: 'Something went wrong'. Wait a moment and retry.")
                            stopAutomation()
                        }
                        "already_advanced" -> {
                            currentState = FlowState.LOGIN_WAIT_HOME
                            loopTicks = 0
                            scheduleNextStep(500)
                        }
                        "refilled" -> {
                            appendLog("🔑 Password box was empty, refilling...")
                            scheduleNextStep(800)
                        }
                        "clicked" -> {
                            heartbeatLog("🚀 Clicked Log in...")
                            currentState = FlowState.LOGIN_WAIT_HOME
                            scheduleNextStep(2500)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for Log in button to enable...")
                            scheduleNextStep(1200)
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
                    val js = """
                        (function() {
                            $reactHelpersJs
                            if (hasXError()) return { status: 'x_error' };
                            var passInp = document.querySelector('input[name="password"], input[type="password"]');
                            if (passInp && isVisible(passInp)) return { status: 'still_on_password' };
                            var codeInp = findCodeInput();
                            if (codeInp) {
                                var txt = (document.body.innerText || '').toLowerCase();
                                if (txt.indexOf('invalid') !== -1 || txt.indexOf('incorrect') !== -1 || txt.indexOf('wrong') !== -1) {
                                    return { status: 'invalid_code' };
                                }
                                if (!codeInp.value || codeInp.value.length === 0) {
                                    return { status: 'code_requested' };
                                }
                                return { status: 'code_processing' };
                            }
                            if (clickSendCodeExact()) {
                                return { status: 'send_code_clicked' };
                            }
                            return { status: 'waiting' };
                        })();
                    """.trimIndent()
                    evalJs(js) { obj ->
                        when (obj?.optString("status")) {
                            "x_error" -> {
                                appendLog("⚠️ X Error: 'Something went wrong'. Wait a moment and retry.")
                                stopAutomation()
                            }
                            "still_on_password" -> {
                                currentState = FlowState.LOGIN_CLICK_SIGN_IN
                                scheduleNextStep(1000)
                            }
                            "send_code_clicked" -> {
                                appendLog("📨 Clicked 'Send code'. Waiting for code box...")
                                scheduleNextStep(3000)
                            }
                            "invalid_code" -> {
                                appendLog("❌ X says invalid/incorrect code! Copy latest code & tap Paste & Submit.")
                                waitingFor2faCode = false
                                isRunning = false
                            }
                            "code_requested" -> {
                                appendLog("⏳ Verification code requested! Copy code & tap Paste & Submit.")
                                waitingFor2faCode = false
                                isRunning = false
                            }
                            "code_processing" -> {
                                heartbeatLog("⏳ Verifying login code...")
                                scheduleNextStep(2000)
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
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasXError()) return { status: 'x_error' };
                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };
                        if (hasCantScanOnPage() || extractQrDataUrl(false).found) return { status: 'qr_screen' };
                        var codeInp = findCodeInput();
                        if (codeInp) return { status: 'code_screen' };
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');
                        if (passInp && isVisible(passInp)) return { status: 'password_screen' };
                        if (clickSendCodeExact()) return { status: 'send_code_clicked' };
                        var cb = document.querySelector('input[type="checkbox"]');
                        if (cb && cb.checked) return { status: 'already_checked' };
                        if (clickSmallText(['authentication app'])) return { status: 'clicked' };
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X showed 'Oops, something went wrong'. Tap OK in WebView, wait 1 min & tap Start 2FA Setup.")
                            stopAutomation()
                        }
                        "clicked", "already_checked" -> {
                            appendLog("✅ Clicked Authentication app.")
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                            loopTicks = 0
                            scheduleNextStep(2200)
                        }
                        "send_code_clicked" -> {
                            appendLog("📨 Clicked 'Send code'. Waiting for code box...")
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                            loopTicks = 0
                            scheduleNextStep(3000)
                        }
                        "password_screen", "code_screen" -> {
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED
                            loopTicks = 0
                            scheduleNextStep(500)
                        }
                        "get_started_clicked" -> {
                            appendLog("🚀 Clicked Get Started. Waiting for QR page...")
                            currentState = FlowState.TFA_WAIT_QR_OR_KEY
                            loopTicks = 0
                            scheduleNextStep(2500)
                        }
                        "qr_screen" -> {
                            currentState = FlowState.TFA_WAIT_QR_OR_KEY
                            loopTicks = 0
                            scheduleNextStep(800)
                        }
                        else -> {
                            heartbeatLog("⏳ Looking for Authentication app...")
                            scheduleNextStep(2000)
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
                        if (hasXError()) return { status: 'x_error' };
                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');
                        if (passInp && isVisible(passInp)) {
                            if (!passInp.value || passInp.value.length === 0) {
                                setReactVal(passInp, $safePass);
                                return { status: 'password_filled' };
                            }
                            if (!clickButtonExactOrMatch(['confirm', 'next', 'continue', 'verify', 'submit'])) {
                                pressEnter(passInp);
                            }
                            return { status: 'password_submitted' };
                        }
                        var codeInp = findCodeInput();
                        if (codeInp) {
                            var txt = (document.body.innerText || '').toLowerCase();
                            if (txt.indexOf('invalid') !== -1 || txt.indexOf('incorrect') !== -1 || txt.indexOf('wrong') !== -1) {
                                return { status: 'invalid_code' };
                            }
                            if (!codeInp.value || codeInp.value.length === 0) {
                                return { status: 'code_requested' };
                            }
                            return { status: 'code_processing' };
                        }
                        if (clickSendCodeExact()) {
                            return { status: 'send_code_clicked' };
                        }
                        if (hasCantScanOnPage() || extractQrDataUrl(false).found) return { status: 'qr_screen' };
                        if (!document.querySelector('[role="dialog"]')) {
                            clickSmallText(['authentication app']);
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X showed 'Oops, something went wrong'. Tap OK in WebView, wait 1 min & tap Start 2FA Setup.")
                            stopAutomation()
                        }
                        "send_code_clicked" -> {
                            appendLog("📨 Clicked 'Send code'. Waiting for code box...")
                            loopTicks = 0
                            scheduleNextStep(3000)
                        }
                        "password_filled" -> {
                            appendLog("🔑 2FA password filled. Clicking Confirm...")
                            scheduleNextStep(800)
                        }
                        "password_submitted" -> {
                            heartbeatLog("🔑 2FA password submitted. Waiting...")
                            scheduleNextStep(2000)
                        }
                        "invalid_code" -> {
                            appendLog("❌ X says invalid/incorrect 2FA code! Copy latest code & tap Paste & Submit.")
                            waitingFor2faCode = true
                            isRunning = false
                        }
                        "code_requested" -> {
                            appendLog("⏳ 2FA Verification code requested! Copy code & tap Paste & Submit.")
                            waitingFor2faCode = true
                            isRunning = false
                        }
                        "code_processing" -> {
                            heartbeatLog("⏳ Submitting 2FA code...")
                            scheduleNextStep(2000)
                        }
                        "get_started_clicked" -> {
                            appendLog("🚀 Clicked Get Started. Waiting for QR page...")
                            currentState = FlowState.TFA_WAIT_QR_OR_KEY
                            loopTicks = 0
                            scheduleNextStep(2500)
                        }
                        "qr_screen" -> {
                            currentState = FlowState.TFA_WAIT_QR_OR_KEY
                            loopTicks = 0
                            scheduleNextStep(800)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for Send Code / Password / Code / Get Started...")
                            scheduleNextStep(2000)
                        }
                    }
                }
            }

            FlowState.TFA_WAIT_QR_OR_KEY -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasXError()) return { status: 'x_error' };
                        var otpLink = document.querySelector('a[href*="otpauth://"]');
                        if (otpLink) {
                            var mOtp = otpLink.href.match(/secret=([A-Z2-7]{12,64})/i);
                            if (mOtp) return { status: 'key_found', key: mOtp[1].toUpperCase() };
                        }
                        if (!hasCantScanOnPage()) {
                            var candidates = document.querySelectorAll('span, div, code, p, strong, b');
                            for (var i = 0; i < candidates.length; i++) {
                                var clean = (candidates[i].innerText || '').trim().replace(/\s+/g, '');
                                if (/^[A-Z2-7]{16,32}$/.test(clean) && candidates[i].children.length === 0 && !/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(clean)) {
                                    return { status: 'key_found', key: clean };
                                }
                            }
                        }
                        var qrInfo = extractQrDataUrl(true);
                        if (qrInfo.found) {
                            return { status: 'qr_image', dataUrl: qrInfo.dataUrl };
                        }
                        if (hasCantScanOnPage()) {
                            clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "can't scan"]);
                            return { status: 'clicking_cant_scan' };
                        }
                        clickButtonExactOrMatch(['get started']);
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> {
                            appendLog("⚠️ X Error on QR page. Tap OK & retry Start 2FA Setup.")
                            stopAutomation()
                        }
                        "key_found" -> {
                            val key = obj.optString("key")
                            onSecretKeyFound(key)
                        }
                        "qr_image" -> {
                            val dataUrl = obj.optString("dataUrl")
                            var secret = ""
                            if (dataUrl.contains("base64,")) {
                                secret = decodeSecretFromDataUrl(dataUrl)
                            }
                            if (secret.isEmpty()) {
                                secret = decodeSecretFromWebViewScreen()
                            }
                            if (secret.isNotEmpty()) {
                                appendLog("📸 QR Code scanned automatically!")
                                onSecretKeyFound(secret)
                            } else {
                                heartbeatLog("📸 Scanning QR Code...")
                                scheduleNextStep(1500)
                            }
                        }
                        "clicking_cant_scan" -> {
                            heartbeatLog("🔗 Opening Secret Key...")
                            scheduleNextStep(1500)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for QR Code / Secret Key...")
                            scheduleNextStep(1800)
                        }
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
                        if (clickButtonExactOrMatch(['done', 'got it', 'finish'])) {
                            return { status: 'done' };
                        }
                        if (is2faCompletedOnPage()) {
                            return { status: 'done' };
                        }
                        var inp = findTotpInput();
                        if (!inp) {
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
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "submitted" -> {
                            appendLog("⚡ Submitted TOTP: $totp")
                            currentState = FlowState.TFA_WAIT_DONE
                            loopTicks = 0
                            scheduleNextStep(2800)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for TOTP input box...")
                            scheduleNextStep(1500)
                        }
                    }
                }
            }

            FlowState.TFA_WAIT_DONE -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (clickButtonExactOrMatch(['done', 'got it', 'finish', 'close'])) {
                            return { status: 'done' };
                        }
                        if (is2faCompletedOnPage()) {
                            return { status: 'done' };
                        }
                        var totpInp = findTotpInput();
                        if (totpInp) {
                            var dialog = document.querySelector('[role="dialog"]');
                            var dTxt = ((dialog ? dialog.innerText : document.body.innerText) || '').toLowerCase();
                            if (dTxt.indexOf('incorrect code') !== -1 || dTxt.indexOf('invalid code') !== -1 ||
                                dTxt.indexOf('wrong code') !== -1 || dTxt.indexOf('please try again') !== -1 ||
                                dTxt.indexOf('expired') !== -1) {
                                return { status: 'totp_retry' };
                            }
                            clickButtonExactOrMatch(['confirm', 'verify', 'next', 'continue', 'submit']);
                            return { status: 'waiting' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "totp_retry" -> {
                            appendLog("⚠️ TOTP rejected, retrying with fresh code...")
                            currentState = FlowState.TFA_SUBMIT_TOTP
                            scheduleNextStep(1000)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for 2FA completion...")
                            scheduleNextStep(1800)
                        }
                    }
                }
            }

            FlowState.IDLE -> stopAutomation()
        }
    }

    private fun finish2faAndCopyCookies() {
        appendLog("🎉 2FA Setup Completed!")
        extractCookiesNow()
        if (extractedCookies.isNotEmpty() && !autoCopiedCookies) {
            copyToClipboard("X Cookies", extractedCookies)
            appendLog("📋 Cookies auto-copied to clipboard!")
            autoCopiedCookies = true
        }
        stopAutomation()
    }

    private fun onSecretKeyFound(key: String) {
        extractedKey = key
        tvTotpKeyDisplay.text = key
        etSecretKey.setText(key)
        appendLog("🔐 Secret Key Extracted: $key")
        if (!autoCopiedKey && key.isNotEmpty()) {
            copyToClipboard("2FA Key", key)
            appendLog("📋 2FA Key auto-copied to clipboard!")
            autoCopiedKey = true
        }
        val clickNextJs = """
            (function() {
                $reactHelpersJs
                clickButtonExactOrMatch(['next', 'continue']);
                return { ok: true };
            })();
        """.trimIndent()
        evalJs(clickNextJs) {
            currentState = FlowState.TFA_SUBMIT_TOTP
            loopTicks = 0
            scheduleNextStep(2000)
        }
    }

    private fun decodeSecretFromDataUrl(dataUrl: String): String {
        return try {
            val b64 = dataUrl.substringAfter("base64,")
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return ""
            val qrText = decodeQrFromBitmap(bmp) ?: return ""
            extractSecretFromQrText(qrText)
        } catch (_: Exception) {
            ""
        }
    }

    private fun decodeSecretFromWebViewScreen(): String {
        if (webView.width <= 20 || webView.height <= 20) return ""
        return try {
            val bmp = Bitmap.createBitmap(webView.width, webView.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            webView.draw(canvas)
            val qrText = decodeQrFromBitmap(bmp) ?: ""
            bmp.recycle()
            if (qrText.isNotEmpty()) extractSecretFromQrText(qrText) else ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        return try {
            val w = bitmap.width
            val h = bitmap.height
            if (w <= 0 || h <= 0) return null
            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            val source = RGBLuminanceSource(w, h, pixels)
            val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
                put(DecodeHintType.TRY_HARDER, true)
            }
            val reader = MultiFormatReader()
            val result = try {
                reader.decode(BinaryBitmap(HybridBinarizer(source)), hints)
            } catch (_: Exception) {
                reader.decode(BinaryBitmap(HybridBinarizer(source.invert())), hints)
            }
            result?.text
        } catch (_: Exception) {
            null
        }
    }

    private fun extractSecretFromQrText(qrText: String): String {
        try {
            if (qrText.contains("otpauth://", ignoreCase = true)) {
                val secret = Uri.parse(qrText).getQueryParameter("secret")
                if (!secret.isNullOrBlank()) {
                    return secret.trim().uppercase(Locale.US)
                }
            }
        } catch (_: Exception) {}
        val match = Regex("secret=([A-Z2-7]{12,64})", RegexOption.IGNORE_CASE).find(qrText)
        if (match != null) return match.groupValues[1].uppercase(Locale.US)
        val rawClean = qrText.trim().uppercase(Locale.US)
        if (Regex("^[A-Z2-7]{16,32}$").matches(rawClean)) return rawClean
        return ""
    }

    private fun submitTotpCode(totp: String) {
        val safeTotp = JSONObject.quote(totp)
        val js = """
            (function() {
                $reactHelpersJs
                var inp = findTotpInput();
                if (!inp) return { ok: false };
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
        // Freeze scroll: append text without ever forcing scroll position
        tvLog.append(line)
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

with open(nojump_path, "w", encoding="utf-8") as f:
    f.write(nojump_kt)

with open(xml_path, "w", encoding="utf-8") as f:
    f.write(layout_xml)

with open(kt_path, "w", encoding="utf-8") as f:
    f.write(main_kt)

print("✅ v3 Layout Update Applied (Side-by-Side Log & WebView + Fullscreen + Freeze Scroll)!")
