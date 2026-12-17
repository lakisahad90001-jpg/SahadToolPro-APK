import os

xml_path = os.path.expanduser("~/SahadToolAPK/app/src/main/res/layout/activity_main.xml")
kt_path = os.path.expanduser("~/SahadToolAPK/app/src/main/java/com/sahad/toolpro/MainActivity.kt")

with open(xml_path, "r", encoding="utf-8") as f:
    xml = f.read()

old_verif_row = '''                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <EditText
                        android:id="@+id/etVerifCode"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="1.2"
                        android:background="@drawable/input_bg"
                        android:hint="Enter Code"
                        android:inputType="text"
                        android:paddingHorizontal="10dp"
                        android:textColor="#F9FAFB"
                        android:textColorHint="#6B7280"
                        android:textSize="13sp" />

                    <Button
                        android:id="@+id/btnPasteCode"
                        android:layout_width="wrap_content"
                        android:layout_height="44dp"
                        android:layout_marginEnd="6dp"
                        android:background="@drawable/btn_dark"
                        android:paddingHorizontal="12dp"
                        android:text="📋 Paste"
                        android:textAllCaps="false"
                        android:textColor="#E5E7EB"
                        android:textSize="12sp" />

                    <Button
                        android:id="@+id/btnSubmitCode"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_green"
                        android:text="✅ Submit"
                        android:textAllCaps="false"
                        android:textColor="#FFFFFF"
                        android:textSize="13sp"
                        android:textStyle="bold" />
                </LinearLayout>'''

new_verif_row = '''                <LinearLayout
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
                </LinearLayout>'''

assert old_verif_row in xml, "Could not find verification row in activity_main.xml"
xml = xml.replace(old_verif_row, new_verif_row, 1)
with open(xml_path, "w", encoding="utf-8") as f:
    f.write(xml)

with open(kt_path, "r", encoding="utf-8") as f:
    kt = f.read()

old_fields = '''    private lateinit var etVerifCode: EditText
    private lateinit var btnPasteCode: Button
    private lateinit var btnSubmitCode: Button'''

new_fields = '''    private lateinit var etVerifCode: EditText
    private lateinit var btnSubmitCode: Button'''

old_bind = '''        etVerifCode = findViewById(R.id.etVerifCode)
        btnPasteCode = findViewById(R.id.btnPasteCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode)'''

new_bind = '''        etVerifCode = findViewById(R.id.etVerifCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode)'''

old_helper_end = '''        function hasXError() {
            var txt = (document.body.innerText || '').toLowerCase();
            return txt.indexOf('something went wrong') !== -1 || txt.indexOf('try again later') !== -1;
        }'''

new_helper_end = '''        function hasXError() {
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
                'input[inputmode="numeric"]'
            ];
            for (var i = 0; i < sels.length; i++) {
                var el = document.querySelector(sels[i]);
                if (el && isVisible(el) && !el.closest('[role="search"]')) return el;
            }
            return null;
        }
        function is2faCompletedOnPage() {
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
        }'''

old_paste_and_submit = '''        btnPasteCode.setOnClickListener {
            val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = cb.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val pasted = clip.getItemAt(0).coerceToText(this).toString().trim()
                if (pasted.isNotEmpty()) {
                    etVerifCode.setText(pasted)
                    toast("Code pasted!")
                } else {
                    toast("Clipboard is empty!")
                }
            } else {
                toast("Nothing in clipboard!")
            }
        }

        btnSubmitCode.setOnClickListener {
            val code = etVerifCode.text.toString().trim()
            if (code.isEmpty()) {
                toast("Verification Code লিখুন!")
                return@setOnClickListener
            }'''

new_paste_and_submit = '''        btnSubmitCode.setOnClickListener {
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
            }'''

old_totp_submit_and_done = '''            FlowState.TFA_SUBMIT_TOTP -> {
                webView.requestFocus()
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
                        var totpInp = document.querySelector('input[type="text"], input[type="tel"], input[type="number"], input[autocomplete="one-time-code"], input[inputmode="numeric"]');
                        var txt = (document.body.innerText || '').toLowerCase();
                        if (totpInp && isVisible(totpInp)) {
                            if (txt.indexOf('incorrect') !== -1 || txt.indexOf('invalid') !== -1 || txt.indexOf('wrong') !== -1 || txt.indexOf('expired') !== -1) {
                                return { status: 'totp_retry' };
                            }
                            clickButtonExactOrMatch(['confirm', 'verify', 'next', 'continue', 'submit']);
                            return { status: 'waiting' };
                        }
                        if (clickButtonExactOrMatch(['done', 'got it', 'finish', 'close'])) {
                            return { status: 'done' };
                        }
                        if (txt.indexOf("you're all set") !== -1 || txt.indexOf("you’re all set") !== -1 ||
                            txt.indexOf("backup code") !== -1 || txt.indexOf("additional methods") !== -1 ||
                            txt.indexOf("two-factor authentication is on") !== -1 ||
                            document.querySelector('input[type="checkbox"]:checked')) {
                            return { status: 'done' };
                        }
                        return { status: 'waiting' };
                    })();
                """.trimIndent()
                evalJs(js) { obj ->
                    when (obj?.optString("status")) {
                        "done" -> {
                            appendLog("🎉 2FA Setup Completed!")
                            extractCookiesNow()
                            if (extractedCookies.isNotEmpty() && !autoCopiedCookies) {
                                copyToClipboard("X Cookies", extractedCookies)
                                appendLog("📋 Cookies auto-copied to clipboard!")
                                autoCopiedCookies = true
                            }
                            stopAutomation()
                        }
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
            }'''

new_totp_submit_and_done = '''            FlowState.TFA_SUBMIT_TOTP -> {
                webView.requestFocus()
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
                        "done" -> {
                            finish2faAndCopyCookies()
                        }
                        "submitted" -> {
                            appendLog("⚡ Submitted TOTP: $totp")
                            currentState = FlowState.TFA_WAIT_DONE
                            loopTicks = 0
                            scheduleNextStep(2500)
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
                            if (dTxt.indexOf('incorrect') !== -1 || dTxt.indexOf('invalid') !== -1 || dTxt.indexOf('wrong code') !== -1 || dTxt.indexOf('expired') !== -1) {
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
                        "done" -> {
                            finish2faAndCopyCookies()
                        }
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
            }'''

old_on_secret = '''    private fun onSecretKeyFound(key: String) {'''

new_on_secret = '''    private fun finish2faAndCopyCookies() {
        appendLog("🎉 2FA Setup Completed!")
        extractCookiesNow()
        if (extractedCookies.isNotEmpty() && !autoCopiedCookies) {
            copyToClipboard("X Cookies", extractedCookies)
            appendLog("📋 Cookies auto-copied to clipboard!")
            autoCopiedCookies = true
        }
        stopAutomation()
    }

    private fun onSecretKeyFound(key: String) {'''

for name, target in [
    ("old_fields", old_fields), ("old_bind", old_bind),
    ("old_helper_end", old_helper_end), ("old_paste_and_submit", old_paste_and_submit),
    ("old_totp_submit_and_done", old_totp_submit_and_done), ("old_on_secret", old_on_secret)
]:
    assert target in kt, f"{name} not found in MainActivity.kt"

kt = kt.replace(old_fields, new_fields, 1)
kt = kt.replace(old_bind, new_bind, 1)
kt = kt.replace(old_helper_end, new_helper_end, 1)
kt = kt.replace(old_paste_and_submit, new_paste_and_submit, 1)
kt = kt.replace(old_totp_submit_and_done, new_totp_submit_and_done, 1)
kt = kt.replace(old_on_secret, new_on_secret, 1)

with open(kt_path, "w", encoding="utf-8") as f:
    f.write(kt)

print("✅ Paste & Submit button + Accurate 2FA Done & Cookie Auto-Copy applied!")
