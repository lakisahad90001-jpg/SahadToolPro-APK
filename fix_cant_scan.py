import os

path = os.path.expanduser("~/SahadToolAPK/app/src/main/java/com/sahad/toolpro/MainActivity.kt")
with open(path, "r", encoding="utf-8") as f:
    code = f.read()

old_click_small = r'''        function clickSmallText(texts) {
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
        }'''

new_click_small = r'''        function clickSmallText(texts) {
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
        }'''

old_cant_scan_states = r'''            FlowState.TFA_WAIT_CANT_SCAN -> {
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
                """.trimIndent()'''

new_cant_scan_states = r'''            FlowState.TFA_WAIT_CANT_SCAN -> {
                val js = """
                    (function() {
                        $reactHelpersJs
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
                                    var clean = (leaf[i].innerText || '').trim().replace(/\s+/g, '');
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
            }

            FlowState.TFA_EXTRACT_KEY_AND_NEXT -> {
                val js = """
                    (function() {
                        $reactHelpersJs
                        if (hasCantScanOnPage()) {
                            clickSmallText(["can't scan the qr code", "can’t scan the qr code", "can't scan qr", "can't scan", "can’t scan"]);
                            return { status: 'need_cant_scan' };
                        }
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
                                if (/^[A-Z2-7]{16,32}$/.test(clean) && candidates[i].children.length === 0 && !/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(clean)) {
                                    key = clean;
                                    break;
                                }
                            }
                        }
                        if (!key) {
                            var m = text.match(/\b([A-Z2-7]{16,32})\b/);
                            if (m && !/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(m[1])) {
                                key = m[1];
                            }
                        }
                        if (key) {
                            setTimeout(function() {
                                clickButtonExactOrMatch(['next', 'continue']);
                            }, 500);
                            return { status: 'found', key: key };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()'''

old_tfa_jump = '''                        "qr_screen" -> {
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(1500)
                        }'''

new_tfa_jump = '''                        "qr_screen" -> {
                            currentState = FlowState.TFA_WAIT_CANT_SCAN
                            loopTicks = 0
                            scheduleNextStep(1500)
                        }'''

old_tfa_jump2 = '''                        "cant_scan_clicked" -> {
                            appendLog("✅ Clicked 'Can't scan the QR code?'.")
                            currentState = FlowState.TFA_EXTRACT_KEY_AND_NEXT
                            loopTicks = 0
                            scheduleNextStep(2000)
                        }'''

new_tfa_jump2 = '''                        "cant_scan_clicked" -> {
                            appendLog("🔗 Clicking 'Can't scan the QR code?'...")
                            currentState = FlowState.TFA_WAIT_CANT_SCAN
                            loopTicks = 0
                            scheduleNextStep(1800)
                        }'''

assert old_click_small in code, "old_click_small not found"
assert old_cant_scan_states in code, "old_cant_scan_states not found"
assert old_tfa_jump in code, "old_tfa_jump not found"
assert old_tfa_jump2 in code, "old_tfa_jump2 not found"

code = code.replace(old_click_small, new_click_small, 1)
code = code.replace(old_cant_scan_states, new_cant_scan_states, 1)
code = code.replace(old_tfa_jump, new_tfa_jump, 1)
code = code.replace(old_tfa_jump2, new_tfa_jump2, 1)

with open(path, "w", encoding="utf-8") as f:
    f.write(code)

print("✅ Can't scan QR code click + secret key verification fixed!")
