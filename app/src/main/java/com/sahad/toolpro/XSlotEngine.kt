package com.sahad.toolpro

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Service
import android.content.*
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.util.Base64
import android.view.ViewGroup
import android.webkit.*
import androidx.core.content.ContextCompat
import androidx.webkit.Profile
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class XSlotEngine(val slotIndex: Int) {
    enum class FlowState {
        IDLE, LOGIN_WAIT_USER_INPUT, LOGIN_CLICK_NEXT, LOGIN_WAIT_NEXT_SCREEN,
        LOGIN_CLICK_SIGN_IN, LOGIN_WAIT_HOME, TFA_CLICK_AUTH_APP,
        TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED, TFA_WAIT_QR_OR_KEY, TFA_SUBMIT_TOTP, TFA_WAIT_DONE
    }

    private lateinit var appCtx: Context
    private var webView: WebView? = null
    private var wvContextWrapper: MutableContextWrapper? = null
    private var slotProfile: Profile? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stepRunnable: Runnable? = null
    private var extraCodeRunnable: Runnable? = null
    private var resendTickerRunnable: Runnable? = null
    private var dobWatcherRunnable: Runnable? = null

    var isRunning = false
    var currentState = FlowState.IDLE
    var statusText = "● READY"
    var completedCount = 0
    var savedEmail = ""
    var savedUsername = ""
    var savedPassword = ""
    var savedName = ""
    var saved2faPassword = ""
    var useEmailLogin = false
    var runningStartedAtMs = 0L

    private var isEmailLoginMode = false
    private var waitingFor2faCode = false
    private var autoCopiedKey = false
    private var autoCopiedCookies = false
    private var autoExtraCodeTriggered = false
    private var codeScreenEnteredAtMs = 0L
    private var invalidCodeRetries = 0
    private var loopTicks = 0

    var extractedKey = ""
    var extractedCookies = ""
    private val blockedCookies = setOf("IDE", "__cuid", "NID", "__cf_bm")

    private fun slotTag() = if (ToolEngine.dualMode) "[S${slotIndex + 1}] " else ""
    private fun log(msg: String) = ToolEngine.appendLog("${slotTag()}$msg")
    private fun notifyChanged() = ToolEngine.notifyListenersPublic()

    private fun cm(): CookieManager = slotProfile?.cookieManager ?: CookieManager.getInstance()
    private fun ws(): WebStorage = slotProfile?.webStorage ?: WebStorage.getInstance()

    @SuppressLint("SetJavaScriptEnabled")
    fun ensureWebView(ctx: Context): WebView {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        if (wvContextWrapper == null) wvContextWrapper = MutableContextWrapper(ctx)
        else if (ctx is Activity) wvContextWrapper?.setBaseContext(ctx)
        startDobWatcher()
        webView?.let { return it }

        val wv = WebView(wvContextWrapper ?: appCtx)
        if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            try {
                val profName = "x_slot_$slotIndex"
                WebViewCompat.setProfile(wv, profName)
                slotProfile = ProfileStore.getInstance().getOrCreateProfile(profName)
            } catch (_: Throwable) {
                slotProfile = null
            }
        }
        wv.settings.apply {
            javaScriptEnabled = true; domStorageEnabled = true; databaseEnabled = true
            allowFileAccess = true; allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = true; setSupportMultipleWindows(false)
            useWideViewPort = true; loadWithOverviewMode = true; mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            userAgentString = WebSettings.getDefaultUserAgent(appCtx).replace("; wv", "")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) wv.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
        val cookieMgr = cm()
        cookieMgr.setAcceptCookie(true)
        cookieMgr.setAcceptThirdPartyCookies(wv, true)

        wv.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                handler.post {
                    if (request == null) return@post
                    val res = request.resources ?: emptyArray()
                    val needsCam = res.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                    if (needsCam && ContextCompat.checkSelfPermission(appCtx, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        log("⚠️ Camera permission missing!"); request.deny()
                    } else if (res.isNotEmpty()) request.grant(res) else request.deny()
                }
            }
            override fun onShowFileChooser(wv2: WebView?, filePathCallback: ValueCallback<Array<Uri>>?, params: FileChooserParams?): Boolean {
                ToolEngine.pendingFileCallback?.onReceiveValue(null)
                ToolEngine.pendingFileCallback = filePathCallback
                val intent = try { params?.createIntent() } catch (_: Exception) { null }
                    ?: Intent(Intent.ACTION_GET_CONTENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
                val launcher = ToolEngine.onLaunchFileChooser
                if (launcher != null) { launcher(intent); return true }
                ToolEngine.pendingFileCallback?.onReceiveValue(null); ToolEngine.pendingFileCallback = null; return false
            }
        }
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                view?.let { applyResponsiveFit(it) }
                if (!url.isNullOrEmpty() && isRunning) {
                    log("🌐 Loaded: ${url.take(45)}")
                    if (url.contains("x.com") && (currentState == FlowState.LOGIN_WAIT_USER_INPUT || currentState == FlowState.TFA_CLICK_AUTH_APP)) {
                        scheduleNextStep(200)
                    }
                }
                if (!url.isNullOrEmpty() && url.contains("x.com") && !isRunning) handler.postDelayed({ tryAutoSelectAdultDob(false) }, 500)
            }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) log("⚠️ Load error: ${error?.description}")
            }
            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                log("⚠️ Low RAM renderer reset, recovering...")
                val p = webView?.parent as? ViewGroup; p?.removeView(webView)
                try { webView?.destroy() } catch (_: Exception) {}
                webView = null
                if (p != null) attachWebViewTo(appCtx, p)
                return true
            }
        }
        webView = wv; return wv
    }

    fun applyResponsiveFit(wv: WebView? = webView) {
        val v = wv ?: return
        if (v.width <= 0) return
        val widthDp = v.width / v.resources.displayMetrics.density
        val vp = if (widthDp in 1f..270f) {
            "width=410, initial-scale=0.44, maximum-scale=2.0, user-scalable=yes"
        } else {
            "width=device-width, initial-scale=1.0, maximum-scale=2.0, user-scalable=yes"
        }
        v.evaluateJavascript(
            "(function(){if(!document.head)return;var m=document.querySelector('meta[name=viewport]');if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m);}m.setAttribute('content','$vp');})();",
            null
        )
    }

    fun attachWebViewTo(ctx: Context, container: ViewGroup) {
        if (ctx is Activity || ctx is Service) wvContextWrapper?.setBaseContext(ctx)
        val wv = ensureWebView(ctx)
        if (wv.parent === container) {
            wv.post { applyResponsiveFit(wv) }
            return
        }
        (wv.parent as? ViewGroup)?.removeView(wv)
        container.addView(wv, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        wv.post { applyResponsiveFit(wv) }
    }

    fun openXSignUp(ctx: Context, forceReload: Boolean = false) {
        val wv = ensureWebView(ctx); stopAutomation()
        val cur = wv.url ?: ""
        if (forceReload || cur.isEmpty() || cur == "about:blank" || !cur.contains("x.com")) {
            log("📝 Opening X Sign Up...")
            wv.loadUrl("https://x.com/i/flow/signup")
        }
    }

    fun openXLoginPage(ctx: Context) {
        val wv = ensureWebView(ctx); stopAutomation()
        log("🔑 Opening X Login...")
        wv.loadUrl("https://x.com/i/flow/login")
    }

    fun goBackX(ctx: Context) { val wv = ensureWebView(ctx); if (wv.canGoBack()) wv.goBack() }
    fun reloadXPage(ctx: Context) { ensureWebView(ctx).reload() }
    fun autoPickAdultDob(ctx: Context) { ensureWebView(ctx); tryAutoSelectAdultDob(true) }

    private val jsHelpers = """
        function getAllDocs(){var docs=[document];function scan(d){try{var ifs=d.querySelectorAll('iframe');for(var i=0;i<ifs.length;i++){try{var cd=ifs[i].contentDocument||(ifs[i].contentWindow&&ifs[i].contentWindow.document);if(cd&&docs.indexOf(cd)===-1){docs.push(cd);scan(cd);}}catch(e){}}}catch(e){}}scan(document);return docs;}
        function qAll(sel){var out=[];getAllDocs().forEach(function(d){try{var l=d.querySelectorAll(sel);for(var i=0;i<l.length;i++)out.push(l[i]);}catch(e){}});return out;}
        function allBodyText(){return getAllDocs().map(function(d){try{return d.body?d.body.innerText:'';}catch(e){return '';}}).join('\n');}
        function isVisible(el){if(!el)return false;var r=el.getBoundingClientRect();if(r.width>0&&r.height>0)return true;try{var s=getComputedStyle(el);return s.display!=='none'&&s.visibility!=='hidden'&&el.offsetParent!==null;}catch(e){return false;}}
        function setReactVal(el,val){if(!el)return false;try{el.focus();}catch(e){}var proto=(el.ownerDocument&&el.ownerDocument.defaultView&&el.ownerDocument.defaultView.HTMLInputElement)?el.ownerDocument.defaultView.HTMLInputElement.prototype:window.HTMLInputElement.prototype;var d=Object.getOwnPropertyDescriptor(proto,'value');if(d&&d.set)d.set.call(el,val);else el.value=val;try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:val}));}catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}el.dispatchEvent(new Event('change',{bubbles:true}));if(el.value!==val){try{el.select();el.ownerDocument.execCommand('insertText',false,val);}catch(e){}}return el.value.length===val.length;}
        function pressEnter(el){if(!el)return;['keydown','keypress','keyup'].forEach(function(t){el.dispatchEvent(new KeyboardEvent(t,{key:'Enter',code:'Enter',keyCode:13,which:13,bubbles:true}));});}
        function clickAction(el){if(!el)return false;try{el.scrollIntoView({block:'center'});}catch(e){}['pointerdown','mousedown','pointerup','mouseup','click'].forEach(function(ev){try{el.dispatchEvent(new MouseEvent(ev,{bubbles:true,cancelable:true,view:el.ownerDocument.defaultView||window}));}catch(e){}});try{el.click();}catch(e){}return true;}
        function clickBtn(texts){var els=qAll('button,[role="button"],input[type="submit"],a').filter(function(el){return isVisible(el)&&!el.disabled&&el.getAttribute('aria-disabled')!=='true';});for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].value||els[i].textContent||'').trim().toLowerCase();if(t===texts[j])return clickAction(els[i]);}}for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].value||els[i].textContent||'').trim().toLowerCase();if(t.length<40&&t.indexOf(texts[j])!==-1)return clickAction(els[i]);}}return false;}
        function clickSendCodeExact(){var els=qAll('a,button,[role="button"],[role="link"],span').filter(function(el){return isVisible(el)&&!el.disabled&&el.getAttribute('aria-disabled')!=='true';});for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();if(t==='send code'||t==='send email'){var tg=els[i].closest('a,button,[role="button"],[role="link"]')||els[i];clickAction(els[i]);if(tg!==els[i])clickAction(tg);return true;}}return false;}
        function clickSmallText(texts){var els=qAll('a,button,[role="button"],[role="link"],span,label,p,div').filter(function(el){return isVisible(el);});els.sort(function(a,b){return (a.innerText||'').length-(b.innerText||'').length;});for(var j=0;j<texts.length;j++){for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();if(t.length>0&&t.length<65&&t.indexOf(texts[j])!==-1){var tg=els[i].closest('a,button,[role="button"],[role="link"]')||els[i];clickAction(els[i]);if(tg!==els[i])clickAction(tg);return true;}}}return false;}
        function hasCantScan(){var t=allBodyText().toLowerCase();return t.indexOf("can't scan")!==-1||t.indexOf("can’t scan")!==-1||t.indexOf("cant scan")!==-1;}
        function hasXError(){var t=allBodyText().toLowerCase();return t.indexOf('something went wrong')!==-1||t.indexOf('try again later')!==-1;}
        function findOtpBoxes(){var boxes=qAll('input[maxlength="1"]').filter(function(el){var tp=(el.type||'text').toLowerCase();return isVisible(el)&&!el.closest('[role="search"]')&&tp!=='checkbox'&&tp!=='radio'&&tp!=='hidden';});if(boxes.length>=4)return boxes;return null;}
        function fillCodeAnywhere(code){var boxes=findOtpBoxes();if(boxes){var chars=code.split('');for(var i=0;i<boxes.length&&i<chars.length;i++){setReactVal(boxes[i],chars[i]);}var last=boxes[Math.min(boxes.length,chars.length)-1];setTimeout(function(){if(!clickBtn(['next','continue','verify','submit','confirm']))pressEnter(last);},220);return true;}var inp=findCodeInput();if(!inp)return false;setReactVal(inp,code);setTimeout(function(){if(!clickBtn(['next','continue','verify','submit','confirm']))pressEnter(inp);},220);return true;}
        function findTotpInput(){var sels=['[role="dialog"] input[autocomplete="one-time-code"]','[role="dialog"] input[inputmode="numeric"]','[role="dialog"] input[type="text"]','[role="dialog"] input[type="tel"]','[role="dialog"] input[type="number"]','input[autocomplete="one-time-code"]','input[inputmode="numeric"]','input[name*="code"]','input[id*="code"]','input[data-testid="ocfEnterTextTextInput"]'];for(var i=0;i<sels.length;i++){var l=qAll(sels[i]);for(var j=0;j<l.length;j++){if(isVisible(l[j])&&!l[j].closest('[role="search"]'))return l[j];}}var ae=document.activeElement;if(ae&&ae.tagName==='INPUT'&&isVisible(ae)&&!ae.closest('[role="search"]')){var at=(ae.type||'text').toLowerCase();if(at!=='checkbox'&&at!=='radio'&&at!=='password'&&at!=='hidden'&&at!=='submit'&&at!=='button')return ae;}var all=qAll('input');for(var k=0;k<all.length;k++){var p=all[k],tp=(p.type||'text').toLowerCase();var tid=((p.getAttribute('data-testid')||'')+' '+(p.placeholder||'')+' '+(p.id||'')).toLowerCase();if(isVisible(p)&&!p.closest('[role="search"]')&&tid.indexOf('search')===-1&&tid.indexOf('username')===-1&&tid.indexOf('email')===-1&&tp!=='checkbox'&&tp!=='radio'&&tp!=='password'&&tp!=='hidden'&&tp!=='submit'&&tp!=='button')return p;}return null;}
        function is2faDone(){if(findTotpInput())return false;var d=document.querySelector('[role="dialog"]'),t=allBodyText().toLowerCase();if(t.indexOf("you're all set")!==-1||t.indexOf("you’re all set")!==-1||t.indexOf("two-factor authentication is on")!==-1)return true;if(!d){var cbs=qAll('input[type="checkbox"]');for(var i=0;i<cbs.length;i++)if(cbs[i].checked)return true;if(t.indexOf('backup codes')!==-1&&t.indexOf('additional methods')!==-1)return true;}return false;}
        function extractQr(allowSvg){var imgs=qAll('img');for(var i=0;i<imgs.length;i++){var m=imgs[i],r=m.getBoundingClientRect();if((m.naturalWidth>=80&&m.naturalHeight>=80)||(r.width>=90&&r.height>=90)){try{m.scrollIntoView({block:'end',inline:'center'});}catch(e){}if(m.src&&m.src.indexOf('data:image/')===0)return{found:true,dataUrl:m.src};try{var c=document.createElement('canvas');c.width=m.naturalWidth||r.width;c.height=m.naturalHeight||r.height;var ctx=c.getContext('2d');ctx.fillStyle='#FFFFFF';ctx.fillRect(0,0,c.width,c.height);ctx.drawImage(m,0,0,c.width,c.height);return{found:true,dataUrl:c.toDataURL('image/png')};}catch(e){return{found:true,dataUrl:''};}}}var cvs=qAll('canvas');for(var j=0;j<cvs.length;j++){if(cvs[j].width>=80&&cvs[j].height>=80){try{cvs[j].scrollIntoView({block:'end',inline:'center'});}catch(e){}try{return{found:true,dataUrl:cvs[j].toDataURL('image/png')};}catch(e){return{found:true,dataUrl:''};}}}if(allowSvg){var svgs=qAll('svg');for(var k=0;k<svgs.length;k++){var sr=svgs[k].getBoundingClientRect();if(sr.width>=100&&sr.height>=100){try{svgs[k].scrollIntoView({block:'end',inline:'center'});}catch(e){}return{found:true,dataUrl:''};}}}return{found:false,dataUrl:''};}
        function findCodeInput(){if(findOtpBoxes())return findOtpBoxes()[0];var sels=['input[data-testid="ocfEnterTextTextInput"]','input[name="verfication_code"]','input[name="verification_code"]','input[name="code"]','input[autocomplete="one-time-code"]','input[inputmode="numeric"]','input[id*="code"]','input[id*="otp"]','[role="dialog"] input[type="text"]','[role="dialog"] input[type="tel"]','[role="dialog"] input[type="number"]'];for(var i=0;i<sels.length;i++){var l=qAll(sels[i]);for(var j=0;j<l.length;j++){var p=l[j];var tid=((p.id||'')+' '+(p.name||'')+' '+(p.autocomplete||'')+' '+(p.placeholder||'')).toLowerCase();if(isVisible(p)&&!p.closest('[role="search"]')&&tid.indexOf('search')===-1&&tid.indexOf('username')===-1&&tid.indexOf('email')===-1&&p.type!=='password')return p;}}var ae=document.activeElement;if(ae&&ae.tagName==='INPUT'&&isVisible(ae)&&!ae.closest('[role="search"]')&&ae.type!=='password'&&ae.type!=='checkbox'&&ae.type!=='hidden')return ae;var ins=qAll('input[type="text"],input[type="tel"],input[type="number"],input:not([type])');for(var k=0;k<ins.length;k++){var p=ins[k],id=((p.id||'')+' '+(p.name||'')+' '+(p.autocomplete||'')+' '+(p.placeholder||'')).toLowerCase();if(isVisible(p)&&!p.closest('[role="search"]')&&id.indexOf('search')===-1&&id.indexOf('username')===-1&&id.indexOf('email')===-1&&p.type!=='password'&&p.type!=='checkbox'&&p.type!=='radio'&&p.type!=='hidden')return p;}return null;}
    """.trimIndent()

    fun clearAllData(ctx: Context, openSignUpAfter: Boolean = false) {
        val wv = ensureWebView(ctx)
        stopAutomation(); waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false
        autoExtraCodeTriggered = false; codeScreenEnteredAtMs = 0L; invalidCodeRetries = 0
        try { wv.clearFormData() } catch (_: Exception) {}
        try { wv.clearHistory() } catch (_: Exception) {}
        try { wv.clearCache(true); wv.clearMatches(); wv.clearSslPreferences() } catch (_: Exception) {}
        try { ws().deleteAllData() } catch (_: Exception) {}
        val cookieMgr = cm()
        cookieMgr.removeSessionCookies(null)
        cookieMgr.removeAllCookies {
            cookieMgr.flush()
            wv.loadUrl(if (openSignUpAfter) "https://x.com/i/flow/signup" else "about:blank")
            handler.postDelayed({ try { wv.clearHistory() } catch (_: Exception) {} }, 300)
        }
        extractedKey = ""; extractedCookies = ""; statusText = "● READY"
        log("🧹 Cleared Slot ${slotIndex + 1} session & cookies!")
        ToolEngine.toast("Slot ${slotIndex + 1} Data Cleared!")
        notifyChanged()
    }

    fun resetSession(ctx: Context) { clearAllData(ctx, false) }

    fun stopByUser() {
        val hadPending = extraCodeRunnable != null || resendTickerRunnable != null
        if (isRunning || hadPending) {
            stopAutomation()
            statusText = "● STOPPED"
            log("🛑 Stopped by user.")
            notifyChanged()
        } else ToolEngine.toast("Already stopped")
    }

    private fun stopAutomation() {
        isRunning = false
        currentState = FlowState.IDLE
        runningStartedAtMs = 0L
        stepRunnable?.let { handler.removeCallbacks(it) }; stepRunnable = null
        extraCodeRunnable?.let { handler.removeCallbacks(it) }; extraCodeRunnable = null
        resendTickerRunnable?.let { handler.removeCallbacks(it) }; resendTickerRunnable = null
    }

    private fun scheduleNextStep(ms: Long) { stepRunnable?.let { handler.removeCallbacks(it) }; if (!isRunning) return; val r = Runnable { runAutomationStep() }; stepRunnable = r; handler.postDelayed(r, ms) }
    private fun heartbeatLog(msg: String) { loopTicks++; if (loopTicks == 1 || loopTicks % 6 == 0) log("$msg (#$loopTicks)") }

    fun startLogin(ctx: Context, email: String, username: String, password: String) {
        val wv = ensureWebView(ctx)
        savedEmail = email.trim(); savedUsername = username.trim(); savedPassword = password
        isEmailLoginMode = useEmailLogin && savedEmail.isNotEmpty()
        val loginId = if (isEmailLoginMode) savedEmail else savedUsername.ifEmpty { savedEmail }
        if (loginId.isEmpty()) { ToolEngine.toast("Slot ${slotIndex + 1}: Email অথবা Username দিন!"); return }
        if (savedPassword.isEmpty()) { ToolEngine.toast("Slot ${slotIndex + 1}: Password দিন!"); return }
        stopAutomation(); waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false
        autoExtraCodeTriggered = false; codeScreenEnteredAtMs = 0L; invalidCodeRetries = 0
        extractedKey = ""; extractedCookies = ""; statusText = "● RUNNING"; runningStartedAtMs = System.currentTimeMillis()
        val cookieMgr = cm()
        cookieMgr.removeAllCookies {
            cookieMgr.flush(); ws().deleteAllData(); wv.clearCache(true)
            log("🚀 Fast X Login (${if (isEmailLoginMode) "Email" else "Username"}: $loginId)...")
            isRunning = true; currentState = FlowState.LOGIN_WAIT_USER_INPUT; loopTicks = 0
            wv.loadUrl("https://x.com/i/flow/login"); scheduleNextStep(650)
        }
        notifyChanged()
    }

    fun start2faFlow(ctx: Context, tfaPass: String) {
        val wv = ensureWebView(ctx); saved2faPassword = tfaPass; stopAutomation()
        waitingFor2faCode = false; autoCopiedKey = false; autoCopiedCookies = false
        codeScreenEnteredAtMs = 0L; invalidCodeRetries = 0; statusText = "● 2FA SETUP"
        if (runningStartedAtMs == 0L) runningStartedAtMs = System.currentTimeMillis()
        log("🔐 Navigating to 2FA Setup..."); isRunning = true; currentState = FlowState.TFA_CLICK_AUTH_APP; loopTicks = 0
        wv.loadUrl("https://x.com/settings/account/login_verification"); scheduleNextStep(1000); notifyChanged()
    }

    fun submitCode(ctx: Context, rawCode: String, onClear: () -> Unit) {
        ensureWebView(ctx); var code = rawCode.trim()
        if (code.isEmpty()) {
            val cb = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = cb.primaryClip; if (clip != null && clip.itemCount > 0) code = clip.getItemAt(0).coerceToText(appCtx).toString().trim()
        }
        if (code.isEmpty()) { ToolEngine.toast("Clipboard খালি! আগে কোড কপি করুন।"); return }
        log("📩 Submitting Code ($code)...")
        submitCodeWithRetry(code, 0, onClear)
    }

    private fun submitCodeWithRetry(code: String, attempt: Int, onClear: () -> Unit) {
        val safeCode = JSONObject.quote(code)
        val js = "(function(){ $jsHelpers var ok=fillCodeAnywhere($safeCode); return{ok:ok}; })();"
        evalJs(js) { obj ->
            if (obj?.optBoolean("ok") == true) {
                log("✅ Code submitted (try #${attempt + 1})."); onClear()
                if (currentState != FlowState.IDLE || waitingFor2faCode || !isRunning) {
                    isRunning = true; statusText = "● RUNNING"; loopTicks = 0
                    if (runningStartedAtMs == 0L) runningStartedAtMs = System.currentTimeMillis()
                    currentState = if (waitingFor2faCode) { waitingFor2faCode = false; FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED } else FlowState.LOGIN_WAIT_HOME
                    scheduleNextStep(1000)
                }
                notifyChanged()
            } else if (attempt < 7) {
                if (attempt == 0) log("🔍 Searching code box (auto-retry)...")
                handler.postDelayed({ submitCodeWithRetry(code, attempt + 1, onClear) }, 500L)
            } else {
                log("⚠️ Code box not found after 8 tries.")
            }
        }
    }

    fun generateAndSubmitTotp(ctx: Context, manualKey: String) {
        ensureWebView(ctx); val key = manualKey.trim().ifEmpty { extractedKey }
        if (key.isEmpty()) { ToolEngine.toast("2FA Secret Key দিন!"); return }
        val totp = TotpHelper.generateTotp(key); if (totp.isEmpty()) { ToolEngine.toast("Invalid Secret Key!"); return }
        log("⚡ Generated TOTP: $totp"); val st = JSONObject.quote(totp)
        evalJs("(function(){ $jsHelpers var inp=findTotpInput(); if(!inp)return{ok:false}; setReactVal(inp,$st); setTimeout(function(){if(!clickBtn(['confirm','verify','next','continue','done','submit']))pressEnter(inp);},220); return{ok:true}; })();") { obj ->
            log(if (obj?.optBoolean("ok") == true) "✅ TOTP submitted." else "⚠️ TOTP box not found.")
        }
    }

    private fun triggerAutoExtraCodeIfEnabled() {
        if (codeScreenEnteredAtMs == 0L) codeScreenEnteredAtMs = System.currentTimeMillis()
        if (autoExtraCodeTriggered) return
        if (!TgManager.isAutoEnabledForSlot(slotIndex)) return
        val tgIdx = TgManager.tgIndexForSlot(slotIndex)
        if (!TgManager.isReady(tgIdx)) {
            log("⚠️ TG $tgIdx not connected for Auto Email Code")
            return
        }
        autoExtraCodeTriggered = true
        log("⏳ Waiting 2.5s before clicking Extra 2FA Email Code...")
        extraCodeRunnable?.let { handler.removeCallbacks(it) }
        val r = Runnable {
            extraCodeRunnable = null
            if (!TgManager.isAutoEnabledForSlot(slotIndex)) return@Runnable
            log("🤖 Auto TG: Fetching Extra 2FA Email Code...")
            TgManager.runGetExtraEmailCode(slotIndex, forceReclick = false) { code ->
                submitCode(appCtx, code) {}
            }
        }
        extraCodeRunnable = r
        handler.postDelayed(r, 2500L)
    }

    private fun handleInvalidCodeResend(is2fa: Boolean) {
        if (!TgManager.isAutoEnabledForSlot(slotIndex) || invalidCodeRetries >= 3) {
            statusText = "● BAD CODE"
            log("❌ Invalid code! Retry manually.")
            waitingFor2faCode = is2fa
            isRunning = false
            notifyChanged()
            return
        }
        invalidCodeRetries++
        isRunning = false
        waitingFor2faCode = is2fa
        val baseTime = if (codeScreenEnteredAtMs > 0L) codeScreenEnteredAtMs else System.currentTimeMillis()
        val targetAt = baseTime + 32_000L
        log("⏳ Invalid code (#$invalidCodeRetries) — waiting 32s timer for Send again...")

        resendTickerRunnable?.let { handler.removeCallbacks(it) }
        val ticker = object : Runnable {
            override fun run() {
                val remMs = targetAt - System.currentTimeMillis()
                if (remMs > 0L) {
                    val sec = ((remMs + 999L) / 1000L).toInt()
                    statusText = "● WAIT ${sec}s"
                    notifyChanged()
                    handler.postDelayed(this, 1000L)
                    return
                }
                resendTickerRunnable = null
                statusText = "● RESENDING"
                notifyChanged()
                evalJs("(function(){ $jsHelpers var ci=findCodeInput(); if(ci) setReactVal(ci,''); var ok=clickBtn(['send again','resend','resend code']) || clickSmallText(['send again','resend']); if(!ok){ if(clickSmallText([\"didn't receive\",\"didnt receive\",\"didn’t receive\"])) { setTimeout(function(){ clickBtn(['send again','send email','resend'])||clickSmallText(['send again','send email']); }, 500); ok=true; } } return {ok:ok}; })();") {
                    log("📨 Clicked Send again! Fetching fresh code from bot...")
                    codeScreenEnteredAtMs = System.currentTimeMillis()
                    autoExtraCodeTriggered = false
                    handler.postDelayed({
                        if (!TgManager.isAutoEnabledForSlot(slotIndex)) return@postDelayed
                        TgManager.runGetExtraEmailCode(slotIndex, forceReclick = true) { newCode ->
                            submitCode(appCtx, newCode) {}
                        }
                    }, 1200L)
                }
            }
        }
        resendTickerRunnable = ticker
        handler.post(ticker)
    }

    private fun startDobWatcher() {
        if (dobWatcherRunnable != null) return
        val r = object : Runnable {
            override fun run() {
                val u = webView?.url ?: ""
                if (!isRunning && (u.contains("x.com") || u.contains("twitter.com"))) tryAutoSelectAdultDob(false)
                handler.postDelayed(this, 1600)
            }
        }
        dobWatcherRunnable = r; handler.postDelayed(r, 1600)
    }

    private fun tryAutoSelectAdultDob(force: Boolean) {
        val fFlag = if (force) "true" else "false"
        val js = """(function(){
            function setSel(el,val){
                var d=Object.getOwnPropertyDescriptor(window.HTMLSelectElement.prototype,'value');
                if(d&&d.set)d.set.call(el,val);else el.value=val;
                el.dispatchEvent(new Event('input',{bubbles:true}));
                el.dispatchEvent(new Event('change',{bubbles:true}));
            }
            var sels=document.querySelectorAll('select');
            if(!sels||sels.length===0)return{changed:false};
            var ySel=null,mSel=null,dSel=null;
            for(var i=0;i<sels.length;i++){
                var s=sels[i], lbl=((s.getAttribute('aria-label')||'')+' '+(s.id||'')+' '+(s.name||'')).toLowerCase();
                var opts=s.options?Array.prototype.slice.call(s.options):[];
                var has2025=opts.some(function(o){return o.value==='2025'||o.value==='2024'||o.value==='2026';});
                var has1995=opts.some(function(o){return o.value==='1995';});
                if(lbl.indexOf('year')!==-1||(has2025&&has1995))ySel=s;
                else if(lbl.indexOf('month')!==-1||opts.length===13)mSel=s;
                else if(lbl.indexOf('day')!==-1||(opts.length>=29&&opts.length<=32))dSel=s;
            }
            if(!ySel)return{changed:false};
            var curY=parseInt(ySel.value||'0',10);
            if(!$fFlag && ySel.getAttribute('data-dob-auto')==='1' && curY>0 && curY<2004)return{changed:false};
            if(!$fFlag && curY>0 && curY<2004)return{changed:false};
            var validY=[];
            for(var k=0;k<ySel.options.length;k++){
                var yv=parseInt(ySel.options[k].value,10);
                if(!isNaN(yv)&&yv>=1992&&yv<=2003)validY.push(ySel.options[k].value);
            }
            if(validY.length===0)return{changed:false};
            var chosenY=validY[Math.floor(Math.random()*validY.length)];
            setSel(ySel,chosenY);
            ySel.setAttribute('data-dob-auto','1');
            if(mSel&&(mSel.value===''||$fFlag)){
                var mOpts=Array.prototype.slice.call(mSel.options).filter(function(o){return o.value!=='';});
                if(mOpts.length>0)setSel(mSel,mOpts[Math.floor(Math.random()*mOpts.length)].value);
            }
            if(dSel&&(dSel.value===''||$fFlag)){
                var dOpts=Array.prototype.slice.call(dSel.options).filter(function(o){var n=parseInt(o.value,10);return !isNaN(n)&&n>=1&&n<=28;});
                if(dOpts.length>0)setSel(dSel,dOpts[Math.floor(Math.random()*dOpts.length)].value);
            }
            return{changed:true,year:chosenY};
        })();"""
        evalJs(js) { obj ->
            if (obj?.optBoolean("changed") == true) log("🎂 Auto-selected Birth Year: ${obj.optString("year")} (20+ yrs)")
        }
    }

    private fun runAutomationStep() {
        if (!isRunning) return
        val wv = webView ?: return
        when (currentState) {
            FlowState.LOGIN_WAIT_USER_INPUT -> {
                val safeId = JSONObject.quote(if (isEmailLoginMode) savedEmail else savedUsername.ifEmpty { savedEmail })
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var inp=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]'); if(!inp||!isVisible(inp))return{status:'waiting'}; if(setReactVal(inp,$safeId)&&inp.value.length>0)return{status:'filled'}; return{status:'waiting'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error: Try again later."); stopAutomation(); notifyChanged() }
                        "filled" -> { log("✏️ Input filled. Clicking Next..."); currentState = FlowState.LOGIN_CLICK_NEXT; loopTicks = 0; scheduleNextStep(220) }
                        else -> { heartbeatLog("⏳ Waiting for Email/Username..."); scheduleNextStep(500) }
                    }
                }
            }
            FlowState.LOGIN_CLICK_NEXT -> {
                evalJs("(function(){ $jsHelpers var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p))return{status:'moved'}; if(findCodeInput()&&!document.querySelector('#jf-input-username_or_email'))return{status:'moved'}; var c=clickBtn(['continue','next','পরবর্তী','চালিয়ে যান','forward']); if(!c){var s=document.querySelector('button[type=\"submit\"]:not([disabled])');if(s&&isVisible(s))c=clickAction(s);} if(!c){var i=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]');if(i)pressEnter(i);} return{status:c?'clicked':'enter'}; })();") { obj ->
                    if (obj?.optString("status") == "moved") { currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN; loopTicks = 0; scheduleNextStep(220) }
                    else { heartbeatLog("➡️ Clicking Continue/Next..."); currentState = FlowState.LOGIN_WAIT_NEXT_SCREEN; scheduleNextStep(750) }
                }
            }
            FlowState.LOGIN_WAIT_NEXT_SCREEN -> {
                if (getRawCookies().contains("auth_token=") || (wv.url ?: "").contains("/home")) {
                    log("🎉 Login successful!"); extractCookiesNow(); start2faFlow(appCtx, saved2faPassword); return
                }
                val sp = JSONObject.quote(savedPassword); val su = JSONObject.quote(savedUsername); val se = JSONObject.quote(savedEmail)
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p)){if(setReactVal(p,$sp)&&p.value.length>0)return{status:'pass'};return{status:'wait'};} var u=document.querySelector('#jf-input-username_or_email,input[autocomplete=\"username\"],input[name=\"text\"]'); if(u&&isVisible(u))return{status:'still_user'}; var ci=findCodeInput(); if(ci){var bt=allBodyText().toLowerCase(); if($isEmailLoginMode&&(bt.indexOf('phone')!==-1||bt.indexOf('username')!==-1)&&$su.length>0){setReactVal(ci,$su);setTimeout(function(){clickBtn(['next','continue']);},220);return{status:'chal'};} if(!$isEmailLoginMode&&bt.indexOf('email')!==-1&&bt.indexOf('code')===-1&&$se.length>0){setReactVal(ci,$se);setTimeout(function(){clickBtn(['next','continue']);},220);return{status:'chal'};} return{status:'code'};} if(clickSendCodeExact())return{status:'send'}; return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error."); stopAutomation(); notifyChanged() }
                        "pass" -> { log("🔑 Password filled."); currentState = FlowState.LOGIN_CLICK_SIGN_IN; loopTicks = 0; scheduleNextStep(220) }
                        "chal" -> { log("🛡️ Challenge filled."); loopTicks = 0; scheduleNextStep(900) }
                        "send" -> {
                            log("📨 Clicked Send code.")
                            if (codeScreenEnteredAtMs == 0L) codeScreenEnteredAtMs = System.currentTimeMillis()
                            loopTicks = 0; scheduleNextStep(1200)
                        }
                        "code" -> {
                            statusText = "● WAIT CODE"; log("⏳ Code requested!"); waitingFor2faCode = false; isRunning = false; notifyChanged()
                            triggerAutoExtraCodeIfEnabled()
                        }
                        "still_user" -> { currentState = FlowState.LOGIN_CLICK_NEXT; scheduleNextStep(400) }
                        else -> { heartbeatLog("⏳ Waiting next screen..."); scheduleNextStep(650) }
                    }
                }
            }
            FlowState.LOGIN_CLICK_SIGN_IN -> {
                val sp = JSONObject.quote(savedPassword)
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(!p||!isVisible(p))return{status:'adv'}; if(!p.value||p.value.length===0){setReactVal(p,$sp);return{status:'refill'};} var b=document.querySelector('[data-testid=\"LoginForm_Login_Button\"]'); var c=(b&&isVisible(b)&&!b.disabled&&b.getAttribute('aria-disabled')!=='true')?clickAction(b):clickBtn(['log in','sign in','continue','next','submit','লগ ইন']); if(!c){var s=document.querySelector('button[type=\"submit\"]:not([disabled])');if(s&&isVisible(s))c=clickAction(s);} if(!c){pressEnter(p);return{status:'enter'};} return{status:'clicked'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error."); stopAutomation(); notifyChanged() }
                        "adv" -> { currentState = FlowState.LOGIN_WAIT_HOME; loopTicks = 0; scheduleNextStep(250) }
                        "refill" -> { log("🔑 Refilling password..."); scheduleNextStep(350) }
                        "clicked" -> { heartbeatLog("🚀 Clicking Log in..."); currentState = FlowState.LOGIN_WAIT_HOME; scheduleNextStep(1000) }
                        else -> { heartbeatLog("⏳ Waiting Log in button..."); scheduleNextStep(550) }
                    }
                }
            }
            FlowState.LOGIN_WAIT_HOME -> {
                if (getRawCookies().contains("auth_token=") || (wv.url ?: "").contains("/home")) {
                    log("🎉 Login successful!"); extractCookiesNow(); start2faFlow(appCtx, saved2faPassword)
                } else {
                    evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var p=document.querySelector('input[name=\"password\"],input[type=\"password\"]'); if(p&&isVisible(p))return{status:'pass'}; var ci=findCodeInput(); if(ci){var t=allBodyText().toLowerCase(); if(t.indexOf('invalid')!==-1||t.indexOf('incorrect')!==-1||t.indexOf('wrong')!==-1||t.indexOf('expired')!==-1)return{status:'bad'}; if(!ci.value||ci.value.length===0)return{status:'code'}; return{status:'proc'};} if(clickSendCodeExact())return{status:'send'}; return{status:'wait'}; })();") { obj ->
                        when (obj?.optString("status")) {
                            "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error."); stopAutomation(); notifyChanged() }
                            "pass" -> { currentState = FlowState.LOGIN_CLICK_SIGN_IN; scheduleNextStep(450) }
                            "send" -> {
                                log("📨 Clicked Send code.")
                                if (codeScreenEnteredAtMs == 0L) codeScreenEnteredAtMs = System.currentTimeMillis()
                                scheduleNextStep(1200)
                            }
                            "bad" -> handleInvalidCodeResend(is2fa = false)
                            "code" -> {
                                statusText = "● WAIT CODE"; log("⏳ Code requested!"); waitingFor2faCode = false; isRunning = false; notifyChanged()
                                triggerAutoExtraCodeIfEnabled()
                            }
                            "proc" -> { heartbeatLog("⏳ Verifying code..."); scheduleNextStep(800) }
                            else -> { heartbeatLog("⏳ Waiting Login..."); scheduleNextStep(750) }
                        }
                    }
                }
            }

            FlowState.TFA_CLICK_AUTH_APP -> {
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; if(clickBtn(['get started']))return{status:'gs'}; if(hasCantScan()||extractQr(false).found)return{status:'qr'}; if(findCodeInput())return{status:'code'}; var p=document.querySelector('input[type=\"password\"],input[name=\"password\"],input[name=\"current_password\"]'); if(p&&isVisible(p))return{status:'pass'}; if(clickSendCodeExact())return{status:'send'}; var cb=document.querySelector('input[type=\"checkbox\"]'); if(cb&&cb.checked)return{status:'ok'}; if(clickSmallText(['authentication app']))return{status:'ok'}; return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error on 2FA."); stopAutomation(); notifyChanged() }
                        "ok" -> { log("✅ Clicked Authentication app."); currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(850) }
                        "send" -> {
                            log("📨 Clicked Send code.")
                            if (codeScreenEnteredAtMs == 0L) codeScreenEnteredAtMs = System.currentTimeMillis()
                            currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(1200)
                        }
                        "pass", "code" -> { currentState = FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED; loopTicks = 0; scheduleNextStep(250) }
                        "gs" -> { log("🚀 Clicked Get Started."); currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(950) }
                        "qr" -> { currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(350) }
                        else -> { heartbeatLog("⏳ Finding Authentication app..."); scheduleNextStep(850) }
                    }
                }
            }
            FlowState.TFA_WAIT_PASSWORD_OR_CODE_OR_STARTED -> {
                val sp = JSONObject.quote(saved2faPassword.ifEmpty { savedPassword })
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; if(clickBtn(['get started']))return{status:'gs'}; var p=document.querySelector('input[type=\"password\"],input[name=\"password\"],input[name=\"current_password\"]'); if(p&&isVisible(p)){if(!p.value||p.value.length===0){setReactVal(p,$sp);return{status:'pf'};} if(!clickBtn(['confirm','next','continue','verify','submit']))pressEnter(p); return{status:'ps'};} var ci=findCodeInput(); if(ci){var t=allBodyText().toLowerCase(); if(t.indexOf('invalid')!==-1||t.indexOf('incorrect')!==-1||t.indexOf('wrong')!==-1||t.indexOf('expired')!==-1)return{status:'bad'}; if(!ci.value||ci.value.length===0)return{status:'code'}; return{status:'proc'};} if(clickSendCodeExact())return{status:'send'}; if(hasCantScan()||extractQr(false).found)return{status:'qr'}; if(!document.querySelector('[role=\"dialog\"]'))clickSmallText(['authentication app']); return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error."); stopAutomation(); notifyChanged() }
                        "send" -> {
                            log("📨 Clicked Send code.")
                            if (codeScreenEnteredAtMs == 0L) codeScreenEnteredAtMs = System.currentTimeMillis()
                            loopTicks = 0; scheduleNextStep(1200)
                        }
                        "pf" -> { log("🔑 2FA password filled."); scheduleNextStep(250) }
                        "ps" -> { heartbeatLog("🔑 2FA password submitted..."); scheduleNextStep(750) }
                        "bad" -> handleInvalidCodeResend(is2fa = true)
                        "code" -> {
                            statusText = "● WAIT CODE"; log("⏳ 2FA Code requested!"); waitingFor2faCode = true; isRunning = false; notifyChanged()
                            triggerAutoExtraCodeIfEnabled()
                        }
                        "proc" -> { heartbeatLog("⏳ Submitting 2FA code..."); scheduleNextStep(800) }
                        "gs" -> { log("🚀 Clicked Get Started."); currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(950) }
                        "qr" -> { currentState = FlowState.TFA_WAIT_QR_OR_KEY; loopTicks = 0; scheduleNextStep(350) }
                        else -> { heartbeatLog("⏳ Waiting Password/Code/Get Started..."); scheduleNextStep(800) }
                    }
                }
            }
            FlowState.TFA_WAIT_QR_OR_KEY -> {
                evalJs("(function(){ $jsHelpers if(hasXError())return{status:'x_error'}; var o=qAll('a[href*=\"otpauth://\"]')[0]; if(o){var m=o.href.match(/secret=([A-Z2-7]{12,64})/i);if(m)return{status:'key',key:m[1].toUpperCase()};} if(!hasCantScan()){var c=qAll('span,div,code,p,strong,b');for(var i=0;i<c.length;i++){var cl=(c[i].innerText||'').trim().replace(/\\s+/g,'');if(/^[A-Z2-7]{16,32}$/.test(cl)&&c[i].children.length===0&&!/^(AUTHENTICAT|VERIFICAT|CONFIRM|PASSWOR|ACCOUNT|TWITTER|SETTING|SECURIT)/.test(cl))return{status:'key',key:cl};}} var q=extractQr(true); if(q.found)return{status:'qr',dataUrl:q.dataUrl}; if(hasCantScan()){clickSmallText([\"can't scan the qr code\",\"can’t scan the qr code\",\"can't scan qr\",\"can't scan\"]);return{status:'cs'};} clickBtn(['get started']); return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "x_error" -> { statusText = "● X ERROR"; log("⚠️ X Error on QR."); stopAutomation(); notifyChanged() }
                        "key" -> onSecretKeyFound(obj.optString("key"))
                        "qr" -> {
                            val du = obj.optString("dataUrl")
                            var sec = if (du.contains("base64,")) decodeSecretFromDataUrl(du) else ""
                            if (sec.isEmpty()) sec = decodeSecretFromWebViewScreen()
                            if (sec.isNotEmpty()) { log("📸 QR scanned!"); onSecretKeyFound(sec) }
                            else { heartbeatLog("📸 Scanning QR..."); scheduleNextStep(750) }
                        }
                        "cs" -> { heartbeatLog("🔗 Opening Secret Key..."); scheduleNextStep(750) }
                        else -> { heartbeatLog("⏳ Waiting QR/Key..."); scheduleNextStep(750) }
                    }
                }
            }
            FlowState.TFA_SUBMIT_TOTP -> {
                val totp = TotpHelper.generateTotp(extractedKey)
                if (totp.isEmpty()) { log("❌ Invalid Key."); stopAutomation(); notifyChanged(); return }
                val st = JSONObject.quote(totp)
                evalJs("(function(){ $jsHelpers if(clickBtn(['done','got it','finish']))return{status:'done'}; if(is2faDone())return{status:'done'}; var inp=findTotpInput(); if(!inp){clickBtn(['next','continue']);return{status:'wait'};} setReactVal(inp,$st); setTimeout(function(){if(!clickBtn(['confirm','verify','next','continue','done','submit']))pressEnter(inp);},200); return{status:'sub'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "sub" -> { log("⚡ Submitted TOTP: $totp"); currentState = FlowState.TFA_WAIT_DONE; loopTicks = 0; scheduleNextStep(1000) }
                        else -> { heartbeatLog("⏳ Waiting TOTP box..."); scheduleNextStep(650) }
                    }
                }
            }
            FlowState.TFA_WAIT_DONE -> {
                evalJs("(function(){ $jsHelpers if(clickBtn(['done','got it','finish','close']))return{status:'done'}; if(is2faDone())return{status:'done'}; var ti=findTotpInput(); if(ti){var d=document.querySelector('[role=\"dialog\"]');var dt=((d?d.innerText:allBodyText())||'').toLowerCase(); if(dt.indexOf('incorrect code')!==-1||dt.indexOf('invalid code')!==-1||dt.indexOf('wrong code')!==-1||dt.indexOf('please try again')!==-1||dt.indexOf('expired')!==-1)return{status:'retry'}; clickBtn(['confirm','verify','next','continue','submit']); return{status:'wait'};} return{status:'wait'}; })();") { obj ->
                    when (obj?.optString("status")) {
                        "done" -> finish2faAndCopyCookies()
                        "retry" -> { log("⚠️ TOTP retry..."); currentState = FlowState.TFA_SUBMIT_TOTP; scheduleNextStep(450) }
                        else -> { heartbeatLog("⏳ Waiting 2FA done..."); scheduleNextStep(700) }
                    }
                }
            }
            FlowState.IDLE -> stopAutomation()
        }
    }

    private fun resolveSheetUsername(cb: (String) -> Unit) {
        if (savedUsername.isNotBlank()) {
            cb(savedUsername.trim().removePrefix("@"))
            return
        }
        evalJs("(function(){var a=document.querySelector('a[data-testid=\"AppTabBar_Profile_Link\"]');if(a&&a.getAttribute('href')){var h=a.getAttribute('href').replace(/^\\//,'').split('/')[0];if(h&&h!=='home'&&h!=='explore')return{u:h};}return{u:''};})();") { obj ->
            val domU = obj?.optString("u")?.trim() ?: ""
            cb(domU.ifBlank { savedEmail })
        }
    }

    fun sendToSheetManual(ctx: Context) {
        ensureWebView(ctx)
        extractCookiesNow()
        if (extractedCookies.isEmpty() && extractedKey.isEmpty()) {
            ToolEngine.toast("Slot ${slotIndex + 1}: এখনো Cookie বা Key তৈরি হয়নি!")
            return
        }
        resolveSheetUsername { user ->
            SheetManager.sendRow(slotIndex, user, savedPassword, extractedKey, extractedCookies, isManual = true)
        }
    }

    fun copyFiveColumnsNow(ctx: Context) {
        ensureWebView(ctx)
        extractCookiesNow()
        val token = SheetManager.extractAuthToken(extractedCookies)
        val user = savedUsername.trim().removePrefix("@").ifBlank { savedEmail }
        val row = "$user\t$savedPassword\t$extractedKey\t$token\t$extractedCookies"
        ToolEngine.copyToClipboard("5-Col", row)
    }

    private fun finish2faAndCopyCookies() {
        completedCount++; statusText = "● COMPLETED"; log("🎉 2FA Setup Completed!"); extractCookiesNow()
        val doCopySequence = {
            if (extractedKey.isNotEmpty()) {
                ToolEngine.copyToClipboard("2FA Key", extractedKey)
                autoCopiedKey = true
                log("📋 2FA Key auto-copied!")
            }
            handler.postDelayed({
                extractCookiesNow()
                if (extractedCookies.isNotEmpty()) {
                    ToolEngine.copyToClipboard("X Cookies", extractedCookies)
                    autoCopiedCookies = true
                    log("📋 Cookies auto-copied!")
                }
            }, 450L)
        }
        if (extractedCookies.isEmpty()) {
            handler.postDelayed({ doCopySequence() }, 300L)
        } else {
            doCopySequence()
        }

        if (TgManager.isAutoEnabledForSlot(slotIndex) && SheetManager.autoSendBotEnd && (extractedKey.isNotEmpty() || extractedCookies.isNotEmpty())) {
            TgManager.sendKeyThenCookiesAndRegister(slotIndex, extractedKey, extractedCookies)
        }
        if (SheetManager.autoSendSheet) {
            resolveSheetUsername { user ->
                SheetManager.sendRow(slotIndex, user, savedPassword, extractedKey, extractedCookies, isManual = false)
            }
        }
        stopAutomation(); notifyChanged()
    }

    private fun onSecretKeyFound(key: String) {
        extractedKey = key; log("🔐 Secret Key: $key")
        if (!autoCopiedKey && key.isNotEmpty()) {
            ToolEngine.copyToClipboard("2FA Key", key); log("📋 2FA Key auto-copied!"); autoCopiedKey = true
        }
        notifyChanged()
        evalJs("(function(){ $jsHelpers clickBtn(['next','continue']); return{ok:true}; })();") {
            currentState = FlowState.TFA_SUBMIT_TOTP; loopTicks = 0; scheduleNextStep(650)
        }
    }

    private fun decodeSecretFromDataUrl(du: String): String = try { val b = Base64.decode(du.substringAfter("base64,"), Base64.DEFAULT); val bmp = BitmapFactory.decodeByteArray(b, 0, b.size) ?: return ""; extractSecretFromQrText(decodeQrFromBitmap(bmp) ?: "") } catch (_: Exception) { "" }
    private fun decodeSecretFromWebViewScreen(): String { val wv = webView ?: return ""; if (wv.width <= 20 || wv.height <= 20) return ""; return try { val bmp = Bitmap.createBitmap(wv.width, wv.height, Bitmap.Config.ARGB_8888); wv.draw(Canvas(bmp)); val qt = decodeQrFromBitmap(bmp) ?: ""; bmp.recycle(); if (qt.isNotEmpty()) extractSecretFromQrText(qt) else "" } catch (_: Exception) { "" } }
    private fun decodeQrFromBitmap(bmp: Bitmap): String? = try { val w = bmp.width; val h = bmp.height; if (w <= 0 || h <= 0) null else { val px = IntArray(w * h); bmp.getPixels(px, 0, w, 0, 0, w, h); val src = RGBLuminanceSource(w, h, px); val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply { put(DecodeHintType.TRY_HARDER, true) }; val rd = MultiFormatReader(); try { rd.decode(BinaryBitmap(HybridBinarizer(src)), hints) } catch (_: Exception) { rd.decode(BinaryBitmap(HybridBinarizer(src.invert())), hints) }?.text } } catch (_: Exception) { null }
    private fun extractSecretFromQrText(qt: String): String { try { if (qt.contains("otpauth://", ignoreCase = true)) { val s = Uri.parse(qt).getQueryParameter("secret"); if (!s.isNullOrBlank()) return s.trim().uppercase(Locale.US) } } catch (_: Exception) {}; Regex("secret=([A-Z2-7]{12,64})", RegexOption.IGNORE_CASE).find(qt)?.let { return it.groupValues[1].uppercase(Locale.US) }; val clean = qt.trim().uppercase(Locale.US); return if (Regex("^[A-Z2-7]{16,32}$").matches(clean)) clean else "" }
    private fun evalJs(script: String, cb: (JSONObject?) -> Unit) { val wv = webView ?: return cb(null); wv.evaluateJavascript(script) { raw -> if (raw == null || raw == "null") { cb(null); return@evaluateJavascript }; try { cb(if (raw.startsWith("\"")) JSONObject(JSONTokener(raw).nextValue().toString()) else JSONObject(raw)) } catch (_: Exception) { cb(null) } } }

    private fun getRawCookies(): String {
        val cookieMgr = cm()
        cookieMgr.flush()
        return cookieMgr.getCookie("https://x.com") ?: ""
    }

    fun extractCookiesNow(): String {
        val raw = getRawCookies(); if (raw.isEmpty()) return extractedCookies
        val map = LinkedHashMap<String, String>()
        for (p in raw.split(";")) {
            val t = p.trim(); val eq = t.indexOf('=')
            if (eq > 0) {
                val k = t.substring(0, eq).trim(); val v = t.substring(eq + 1).trim()
                if (!blockedCookies.contains(k) && v.isNotEmpty()) map[k] = v
            }
        }
        val fmt = map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        if (fmt.isNotEmpty()) { extractedCookies = fmt; log("🍪 Extracted ${map.size} unique cookies."); notifyChanged() }
        return extractedCookies
    }

    fun saveFilesToDownloads(ctx: Context, manualKey: String) {
        extractCookiesNow()
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var n = 0
        if (extractedCookies.isNotEmpty() && writeFile(ctx, "cookies_s${slotIndex + 1}_$ts.txt", extractedCookies)) n++
        val key = manualKey.trim().ifEmpty { extractedKey }
        if (key.isNotEmpty() && writeFile(ctx, "totp_key_s${slotIndex + 1}_$ts.txt", key)) n++
        if (n > 0) { log("💾 Saved $n file(s) to Download/SahadTool/"); ToolEngine.toast("Saved to Download/SahadTool/") }
        else ToolEngine.toast("Nothing to save yet!")
    }

    private fun writeFile(ctx: Context, name: String, content: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val v = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SahadTool")
            }
            ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v)?.let {
                ctx.contentResolver.openOutputStream(it)?.use { os -> os.write(content.toByteArray()) }; true
            } ?: false
        } else {
            @Suppress("DEPRECATION") val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SahadTool")
            if (!dir.exists()) dir.mkdirs(); FileOutputStream(File(dir, name)).use { it.write(content.toByteArray()) }; true
        }
    } catch (e: Exception) { log("❌ Save error: ${e.message}"); false }
}
