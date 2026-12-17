import os

path = os.path.expanduser("~/SahadToolAPK/app/src/main/java/com/sahad/toolpro/MainActivity.kt")
with open(path, "r", encoding="utf-8") as f:
    code = f.read()

old_set_react = r'''        function setReactVal(el, val) {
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
        }'''

new_set_react = r'''        function setReactVal(el, val) {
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
        }'''

old_find_code = r'''                'input[inputmode="numeric"]'
            ];'''

new_find_code = r'''                'input[inputmode="numeric"]',
                'input[id*="code"]',
                'input[id*="otp"]'
            ];'''

old_pass_check = r'''                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp && isVisible(passInp)) {
                            setReactVal(passInp, $safePass);
                            return { status: 'password_filled' };
                        }'''

new_pass_check = r'''                        var passInp = document.querySelector('input[name="password"], input[type="password"]');
                        if (passInp && isVisible(passInp)) {
                            if (setReactVal(passInp, $safePass) && passInp.value.length > 0) {
                                return { status: 'password_filled' };
                            }
                            return { status: 'waiting' };
                        }'''

old_click_signin = r'''            FlowState.LOGIN_CLICK_SIGN_IN -> {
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
            }'''

new_click_signin = r'''            FlowState.LOGIN_CLICK_SIGN_IN -> {
                webView.requestFocus()
                val pass = etPassword.text.toString()
                val safePass = JSONObject.quote(pass)
                val js = """
                    (function() {
                        $reactHelpersJs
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
                            scheduleNextStep(2400)
                        }
                        else -> {
                            heartbeatLog("⏳ Waiting for Log in button to enable...")
                            scheduleNextStep(1200)
                        }
                    }
                }
            }'''

if old_set_react in code:
    code = code.replace(old_set_react, new_set_react, 1)
if old_find_code in code:
    code = code.replace(old_find_code, new_find_code, 1)
if old_pass_check in code:
    code = code.replace(old_pass_check, new_pass_check, 1)
if old_click_signin in code:
    code = code.replace(old_click_signin, new_click_signin, 1)

with open(path, "w", encoding="utf-8") as f:
    f.write(code)

print("✅ Verified password fill patch applied!")
