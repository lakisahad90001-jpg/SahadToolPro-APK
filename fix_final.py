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
                </LinearLayout>'''

new_verif_row = '''                <LinearLayout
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

assert old_verif_row in xml, "Could not find verification code row in activity_main.xml"
xml = xml.replace(old_verif_row, new_verif_row, 1)
with open(xml_path, "w", encoding="utf-8") as f:
    f.write(xml)

with open(kt_path, "r", encoding="utf-8") as f:
    kt = f.read()

old_fields = '''    private lateinit var etVerifCode: EditText
    private lateinit var btnSubmitCode: Button'''

new_fields = '''    private lateinit var etVerifCode: EditText
    private lateinit var btnPasteCode: Button
    private lateinit var btnSubmitCode: Button'''

old_bind = '''        etVerifCode = findViewById(R.id.etVerifCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode)'''

new_bind = '''        etVerifCode = findViewById(R.id.etVerifCode)
        btnPasteCode = findViewById(R.id.btnPasteCode)
        btnSubmitCode = findViewById(R.id.btnSubmitCode)'''

old_qr_helper = '''        function extractQrDataUrl() {'''
new_qr_helper = '''        function extractQrDataUrl(allowSvg) {'''

old_svg_check = '''            var svgs = document.querySelectorAll('svg');
            for (var k = 0; k < svgs.length; k++) {
                var sr = svgs[k].getBoundingClientRect();
                if (sr.width >= 90 && sr.height >= 90) {
                    try { svgs[k].scrollIntoView({ block: 'end', inline: 'center' }); } catch(e) {}
                    return { found: true, dataUrl: '' };
                }
            }'''

new_svg_check = '''            if (allowSvg) {
                var svgs = document.querySelectorAll('svg');
                for (var k = 0; k < svgs.length; k++) {
                    var sr = svgs[k].getBoundingClientRect();
                    if (sr.width >= 100 && sr.height >= 100) {
                        try { svgs[k].scrollIntoView({ block: 'end', inline: 'center' }); } catch(e) {}
                        return { found: true, dataUrl: '' };
                    }
                }
            }'''

old_paste_listener = '''        btnSubmitCode.setOnClickListener {'''
new_paste_listener = '''        btnPasteCode.setOnClickListener {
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

        btnSubmitCode.setOnClickListener {'''

old_tfa_auth = '''                        if (hasCantScanOnPage() || extractQrDataUrl().found) return { status: 'qr_screen' };
                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };'''

new_tfa_auth = '''                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };
                        if (hasCantScanOnPage() || extractQrDataUrl(false).found) return { status: 'qr_screen' };'''

old_tfa_wait = '''                        if (hasCantScanOnPage() || extractQrDataUrl().found) return { status: 'qr_screen' };
                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');'''

new_tfa_wait = '''                        if (clickButtonExactOrMatch(['get started'])) return { status: 'get_started_clicked' };
                        var passInp = document.querySelector('input[type="password"], input[name="password"], input[name="current_password"]');'''

old_tfa_wait_end = '''                        if (!document.querySelector('[role="dialog"]')) {
                            clickSmallText(['authentication app']);
                        }
                        return { status: 'waiting' };'''

new_tfa_wait_end = '''                        if (hasCantScanOnPage() || extractQrDataUrl(false).found) return { status: 'qr_screen' };
                        if (!document.querySelector('[role="dialog"]')) {
                            clickSmallText(['authentication app']);
                        }
                        return { status: 'waiting' };'''

old_qr_call = '''var qrInfo = extractQrDataUrl();'''
new_qr_call = '''var qrInfo = extractQrDataUrl(true);'''

old_tfa_done = '''            FlowState.TFA_WAIT_DONE -> {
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
                        if (extractedCookies.isNotEmpty() && !autoCopiedCookies) {
                            copyToClipboard("X Cookies", extractedCookies)
                            appendLog("📋 Cookies auto-copied to clipboard!")
                            autoCopiedCookies = true
                        }
                        stopAutomation()
                    } else {
                        extractCookiesNow()
                        heartbeatLog("⏳ Waiting for Done/Confirmation...")
                        scheduleNextStep(2000)
                    }
                }
            }'''

new_tfa_done = '''            FlowState.TFA_WAIT_DONE -> {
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

for name, target in [
    ("old_fields", old_fields), ("old_bind", old_bind),
    ("old_qr_helper", old_qr_helper), ("old_svg_check", old_svg_check),
    ("old_paste_listener", old_paste_listener), ("old_tfa_auth", old_tfa_auth),
    ("old_tfa_wait", old_tfa_wait), ("old_tfa_wait_end", old_tfa_wait_end),
    ("old_qr_call", old_qr_call), ("old_tfa_done", old_tfa_done)
]:
    assert target in kt, f"{name} not found in MainActivity.kt"

kt = kt.replace(old_fields, new_fields, 1)
kt = kt.replace(old_bind, new_bind, 1)
kt = kt.replace(old_qr_helper, new_qr_helper, 1)
kt = kt.replace(old_svg_check, new_svg_check, 1)
kt = kt.replace(old_paste_listener, new_paste_listener, 1)
kt = kt.replace(old_tfa_auth, new_tfa_auth, 1)
kt = kt.replace(old_tfa_wait, new_tfa_wait, 1)
kt = kt.replace(old_tfa_wait_end, new_tfa_wait_end, 1)
kt = kt.replace(old_qr_call, new_qr_call, 1)
kt = kt.replace(old_tfa_done, new_tfa_done, 1)

with open(kt_path, "w", encoding="utf-8") as f:
    f.write(kt)

print("✅ Final fixes applied (Get Started priority, single Cookie copy & stop, Paste button)!")
