import os

path = os.path.expanduser("~/SahadToolAPK/app/src/main/java/com/sahad/toolpro/MainActivity.kt")
with open(path, "r", encoding="utf-8") as f:
    code = f.read()

old_imports = '''import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.View'''

new_imports = '''import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.MediaStore
import android.view.MotionEvent
import android.view.View'''

old_has_cant_scan = '''        function hasCantScanOnPage() {
            var txt = (document.body.innerText || '').toLowerCase();
            return txt.indexOf("can't scan") !== -1 || txt.indexOf("can’t scan") !== -1 || txt.indexOf("cant scan") !== -1;
        }'''

new_has_cant_scan = '''        function hasCantScanOnPage() {
            var txt = (document.body.innerText || '').toLowerCase();
            return txt.indexOf("can't scan") !== -1 || txt.indexOf("can’t scan") !== -1 || txt.indexOf("cant scan") !== -1;
        }
        function getCantScanTapTarget() {
            var texts = ["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "can't scan", "can’t scan", "cant scan", "trouble scanning"];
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
                        try { target.scrollIntoView({ block: 'center', inline: 'center' }); } catch(e) {}
                        var r = target.getBoundingClientRect();
                        if (r.width <= 0 || r.height <= 0) r = els[i].getBoundingClientRect();
                        return {
                            found: true,
                            xRatio: (r.left + r.width / 2) / window.innerWidth,
                            yRatio: (r.top + r.height / 2) / window.innerHeight,
                            el: target,
                            inner: els[i]
                        };
                    }
                }
            }
            return { found: false };
        }'''

old_wait_cant_scan = '''            FlowState.TFA_WAIT_CANT_SCAN -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasXError()) return { status: 'x_error' };
                        if (hasCantScanOnPage()) {
                            clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "can't scan", "can’t scan", "trouble scanning"]);
                            return { status: 'clicking_cant_scan' };
                        }
                        var otpLink = document.querySelector('a[href*="otpauth://"]');
                        if (otpLink) return { status: 'ready_for_key' };
                        var bodyTxt = (document.body.innerText || '').toLowerCase();
                        if (bodyTxt.indexOf('enter this') !== -1 || bodyTxt.indexOf('text code') !== -1 || bodyTxt.indexOf('secret') !== -1 || bodyTxt.indexOf('authentication app') === -1) {
                            var leaf = document.querySelectorAll('span, code, p, strong, b, div');
                            for (var i = 0; i < leaf.length; i++) {
                                if (leaf[i].children.length === 0) {
                                    var clean = (leaf[i].innerText || '').trim().replace(/\\s+/g, '');
                                    if (/^[A-Z2-7]{16,32}$/.test(clean) && !/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(clean)) {
                                        return { status: 'ready_for_key' };
                                    }
                                }
                            }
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
                        "ready_for_key" -> {
                            appendLog("✅ Secret key page opened!")
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(1000)
                        }
                        "clicking_cant_scan" -> {
                            heartbeatLog("🔗 Clicking 'Can't scan the QR code?'...")
                            scheduleNextStep(1800)
                        }
                        else -> {
                            heartbeatLog("⏳ Looking for 'Can't scan the QR code?'...")
                            scheduleNextStep(1800)
                        }
                    }
                }
            }'''

new_wait_cant_scan = '''            FlowState.TFA_WAIT_CANT_SCAN -> {
                val doNativeTap = (loopTicks % 2 == 0)
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasXError()) return { status: 'x_error' };
                        if (hasCantScanOnPage()) {
                            var info = getCantScanTapTarget();
                            if (info.found) {
                                if (!$doNativeTap) {
                                    clickAction(info.inner);
                                    if (info.el !== info.inner) clickAction(info.el);
                                }
                                return { status: 'clicking_cant_scan', x: info.xRatio, y: info.yRatio };
                            }
                            return { status: 'clicking_cant_scan', x: -1, y: -1 };
                        }
                        var otpLink = document.querySelector('a[href*="otpauth://"]');
                        if (otpLink) return { status: 'ready_for_key' };
                        var bodyTxt = (document.body.innerText || '').toLowerCase();
                        if (bodyTxt.indexOf('enter this') !== -1 || bodyTxt.indexOf('text code') !== -1 || bodyTxt.indexOf('secret') !== -1 || bodyTxt.indexOf('authentication app') === -1) {
                            var leaf = document.querySelectorAll('span, code, p, strong, b, div');
                            for (var i = 0; i < leaf.length; i++) {
                                if (leaf[i].children.length === 0) {
                                    var clean = (leaf[i].innerText || '').trim().replace(/\\s+/g, '');
                                    if (/^[A-Z2-7]{16,32}$/.test(clean) && !/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(clean)) {
                                        return { status: 'ready_for_key' };
                                    }
                                }
                            }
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
                        "ready_for_key" -> {
                            appendLog("✅ Secret key page opened!")
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(1000)
                        }
                        "clicking_cant_scan" -> {
                            val xr = obj.optDouble("x", -1.0).toFloat()
                            val yr = obj.optDouble("y", -1.0).toFloat()
                            if (doNativeTap && xr > 0f && yr > 0f) {
                                tapWebViewNormalized(xr, yr)
                            }
                            heartbeatLog("🔗 Tapping 'Can't scan the QR code?'...")
                            scheduleNextStep(1800)
                        }
                        else -> {
                            heartbeatLog("⏳ Looking for 'Can't scan the QR code?'...")
                            scheduleNextStep(1800)
                        }
                    }
                }
            }'''

old_destroy = '''    private fun toast(msg: String) {'''

new_destroy = '''    private fun tapWebViewNormalized(xRatio: Float, yRatio: Float) {
        if (webView.width <= 10 || webView.height <= 10) return
        val x = xRatio.coerceIn(0.02f, 0.98f) * webView.width
        val y = yRatio.coerceIn(0.02f, 0.98f) * webView.height
        val downTime = SystemClock.uptimeMillis()
        val downEvent = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
        val upEvent = MotionEvent.obtain(downTime, downTime + 60, MotionEvent.ACTION_UP, x, y, 0)
        webView.dispatchTouchEvent(downEvent)
        handler.postDelayed({
            webView.dispatchTouchEvent(upEvent)
            downEvent.recycle()
            upEvent.recycle()
        }, 60)
    }

    private fun toast(msg: String) {'''

assert old_imports in code, "old_imports not found"
assert old_has_cant_scan in code, "old_has_cant_scan not found"
assert old_wait_cant_scan in code, "old_wait_cant_scan not found"
assert old_destroy in code, "old_destroy not found"

code = code.replace(old_imports, new_imports, 1)
code = code.replace(old_has_cant_scan, new_has_cant_scan, 1)
code = code.replace(old_wait_cant_scan, new_wait_cant_scan, 1)
code = code.replace(old_destroy, new_destroy, 1)

with open(path, "w", encoding="utf-8") as f:
    f.write(code)

print("✅ Native MotionEvent tap added for Can't scan QR code!")
