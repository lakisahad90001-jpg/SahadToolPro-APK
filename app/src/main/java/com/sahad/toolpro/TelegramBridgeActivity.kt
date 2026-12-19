package com.sahad.toolpro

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
