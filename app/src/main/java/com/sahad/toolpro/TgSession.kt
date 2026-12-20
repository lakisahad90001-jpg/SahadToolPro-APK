package com.sahad.toolpro

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.*
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

data class ParsedBotCreds(val login: String, val password: String, val email: String)

class TgSession(val index: Int) {
    enum class AuthStage {
        IDLE, WAIT_PARAMS, WAIT_PHONE, WAIT_CODE, WAIT_PASSWORD, READY, LOGGING_OUT, CLOSED, ERROR
    }

    private lateinit var appCtx: Context
    private var client: Client? = null
    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Volatile var stage: AuthStage = AuthStage.IDLE
        private set
    @Volatile var statusText: String = "Not Connected"
        private set
    @Volatile var connectedUser: String = ""
        private set

    var apiId: Int = 0
    var apiHash: String = ""
    var phoneNumber: String = ""
    var botUsername: String = "TakslyBot"

    private var botChatId: Long = 0L
    private val messagesById = ConcurrentHashMap<Long, TdApi.Message>()
    private val clickedButtonKeys = Collections.synchronizedSet(HashSet<String>())
    private var lastSent2faKey: String = ""
    private var lastSentCookies: String = ""
    private var msgSeq: Long = 0L
    private val msgUpdatedSeq = ConcurrentHashMap<Long, Long>()

    private val stateListeners = Collections.synchronizedSet(LinkedHashSet<() -> Unit>())
    fun addListener(l: () -> Unit) { stateListeners.add(l) }
    fun removeListener(l: () -> Unit) { stateListeners.remove(l) }
    private fun notifyState() { main.post { for (l in stateListeners.toList()) l.invoke() } }

    fun init(ctx: Context) {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        val prefs = appCtx.getSharedPreferences("tg_prefs_$index", Context.MODE_PRIVATE)
        if (apiId == 0) apiId = prefs.getInt("api_id", 0)
        if (apiHash.isBlank()) apiHash = prefs.getString("api_hash", "") ?: ""
        if (phoneNumber.isBlank()) phoneNumber = prefs.getString("phone", "") ?: ""
        botUsername = prefs.getString("bot", botUsername) ?: botUsername
        if (client == null && apiId > 0 && apiHash.isNotBlank()) {
            ensureClient()
        }
    }

    fun saveConfig(id: Int, hash: String, phone: String, bot: String) {
        apiId = id
        apiHash = hash.trim()
        phoneNumber = phone.trim()
        botUsername = bot.trim().removePrefix("@").ifBlank { "TakslyBot" }
        botChatId = 0L
        if (::appCtx.isInitialized) {
            appCtx.getSharedPreferences("tg_prefs_$index", Context.MODE_PRIVATE).edit()
                .putInt("api_id", apiId)
                .putString("api_hash", apiHash)
                .putString("phone", phoneNumber)
                .putString("bot", botUsername)
                .apply()
        }
    }

    @Synchronized
    fun ensureClient() {
        if (client != null) return
        try {
            Client.execute(TdApi.SetLogVerbosityLevel().apply { newVerbosityLevel = 0 })
        } catch (_: Throwable) {}
        stage = AuthStage.WAIT_PARAMS
        statusText = "TG $index: Initializing..."
        notifyState()
        client = Client.create(
            { obj -> handleUpdate(obj) },
            { err -> statusText = "TG $index Err: ${err.message}"; notifyState() },
            { err -> statusText = "TG $index Err: ${err.message}"; notifyState() }
        )
    }

    private fun handleUpdate(obj: TdApi.Object?) {
        when (obj) {
            is TdApi.UpdateAuthorizationState -> onAuthState(obj.authorizationState)
            is TdApi.UpdateNewMessage -> {
                val m = obj.message
                if (botChatId == 0L || m.chatId == botChatId) {
                    messagesById[m.id] = m
                    msgSeq++
                    msgUpdatedSeq[m.id] = msgSeq
                }
            }
            is TdApi.UpdateMessageEdited -> {
                if (botChatId == 0L || obj.chatId == botChatId) refreshMsg(obj.chatId, obj.messageId)
            }
            is TdApi.UpdateMessageContent -> {
                if (botChatId == 0L || obj.chatId == botChatId) refreshMsg(obj.chatId, obj.messageId)
            }
            is TdApi.UpdateChatReplyMarkup -> {
                if ((botChatId == 0L || obj.chatId == botChatId) && obj.replyMarkupMessage != null) {
                    obj.replyMarkupMessage?.let { m -> messagesById[m.id] = m; msgSeq++; msgUpdatedSeq[m.id] = msgSeq }
                }
            }
        }
    }

    private fun refreshMsg(chatId: Long, msgId: Long) {
        val c = client ?: return
        c.send(TdApi.GetMessage().apply { this.chatId = chatId; this.messageId = msgId }) { res ->
            if (res is TdApi.Message) {
                messagesById[res.id] = res
                msgSeq++
                msgUpdatedSeq[res.id] = msgSeq
            }
        }
    }

    private fun onAuthState(auth: TdApi.AuthorizationState?) {
        if (auth == null) return
        when (auth.constructor) {
            TdApi.AuthorizationStateWaitTdlibParameters.CONSTRUCTOR -> {
                stage = AuthStage.WAIT_PARAMS
                if (apiId > 0 && apiHash.isNotBlank()) {
                    val baseDir = File(appCtx.filesDir, "tdlib_tg_$index")
                    val dbDir = File(baseDir, "db").apply { mkdirs() }
                    val fDir = File(baseDir, "files").apply { mkdirs() }
                    val req = TdApi.SetTdlibParameters().apply {
                        databaseDirectory = dbDir.absolutePath
                        filesDirectory = fDir.absolutePath
                        useFileDatabase = true
                        useChatInfoDatabase = true
                        useMessageDatabase = true
                        useSecretChats = false
                        apiId = this@TgSession.apiId
                        apiHash = this@TgSession.apiHash
                        systemLanguageCode = "en"
                        deviceModel = Build.MODEL ?: "Android"
                        systemVersion = Build.VERSION.RELEASE ?: "13"
                        applicationVersion = "1.0"
                    }
                    client?.send(req) { res ->
                        if (res is TdApi.Error) {
                            stage = AuthStage.ERROR
                            statusText = "Params Error: ${res.message}"
                            notifyState()
                        }
                    }
                } else {
                    statusText = "TG $index: Enter API ID & Hash"
                    notifyState()
                }
            }
            TdApi.AuthorizationStateWaitPhoneNumber.CONSTRUCTOR -> {
                stage = AuthStage.WAIT_PHONE
                statusText = "TG $index: Ready to Send OTP"
                notifyState()
            }
            TdApi.AuthorizationStateWaitCode.CONSTRUCTOR -> {
                stage = AuthStage.WAIT_CODE
                statusText = "TG $index: OTP Sent! Enter 5-digit Code"
                notifyState()
            }
            TdApi.AuthorizationStateWaitPassword.CONSTRUCTOR -> {
                stage = AuthStage.WAIT_PASSWORD
                statusText = "TG $index: 2FA Password Required"
                notifyState()
            }
            TdApi.AuthorizationStateReady.CONSTRUCTOR -> {
                stage = AuthStage.READY
                statusText = "TG $index Connected ✓"
                client?.send(TdApi.GetMe()) { res ->
                    if (res is TdApi.User) {
                        val un = res.usernames?.activeUsernames?.firstOrNull() ?: ""
                        connectedUser = if (un.isNotBlank()) "@$un" else res.firstName
                        statusText = "TG $index Connected ✓ ($connectedUser)"
                        notifyState()
                    }
                }
                notifyState()
            }
            TdApi.AuthorizationStateLoggingOut.CONSTRUCTOR -> {
                stage = AuthStage.LOGGING_OUT
                statusText = "TG $index: Logging out..."
                notifyState()
            }
            TdApi.AuthorizationStateClosed.CONSTRUCTOR -> {
                client = null
                stage = AuthStage.CLOSED
                connectedUser = ""
                statusText = "TG $index: Disconnected"
                notifyState()
            }
        }
    }

    private suspend fun sendTd(fn: TdApi.Function<*>): TdApi.Object? =
        suspendCancellableCoroutine { cont ->
            val c = client
            if (c == null) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }
            c.send(fn) { res ->
                if (cont.isActive) cont.resume(res)
            }
        }

    fun sendOtpCode(id: Int, hash: String, phone: String, bot: String) {
        saveConfig(id, hash, phone, bot)
        ensureClient()
        scope.launch {
            var tries = 0
            while (stage == AuthStage.WAIT_PARAMS && tries < 25) {
                delay(250); tries++
            }
            if (stage == AuthStage.READY) {
                statusText = "TG $index Already Connected ✓"
                notifyState()
                return@launch
            }
            val cleanPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+$phoneNumber"
            statusText = "TG $index: Sending OTP to $cleanPhone..."
            notifyState()
            val res = sendTd(TdApi.SetAuthenticationPhoneNumber().apply {
                this.phoneNumber = cleanPhone
                this.settings = null
            })
            if (res is TdApi.Error) {
                statusText = "Send OTP failed: ${res.message}"
                notifyState()
            }
        }
    }

    fun verifyOtpAndPassword(otp: String, twoFaPass: String) {
        scope.launch {
            val cleanOtp = otp.trim()
            if (stage == AuthStage.WAIT_CODE) {
                if (cleanOtp.isEmpty()) {
                    statusText = "Enter 5-digit OTP Code!"
                    notifyState(); return@launch
                }
                val res = sendTd(TdApi.CheckAuthenticationCode().apply { code = cleanOtp })
                if (res is TdApi.Error) {
                    statusText = "OTP verification failed: ${res.message}"
                    notifyState(); return@launch
                }
                delay(800)
            }
            if (stage == AuthStage.WAIT_PASSWORD) {
                if (twoFaPass.isEmpty()) {
                    statusText = "Enter 2FA Cloud Password!"
                    notifyState(); return@launch
                }
                val res = sendTd(TdApi.CheckAuthenticationPassword().apply { password = twoFaPass })
                if (res is TdApi.Error) {
                    statusText = "2FA Password failed: ${res.message}"
                    notifyState(); return@launch
                }
            }
        }
    }

    fun logout() {
        scope.launch {
            botChatId = 0L
            messagesById.clear()
            clickedButtonKeys.clear()
            sendTd(TdApi.LogOut())
            delay(1000)
            File(appCtx.filesDir, "tdlib_tg_$index").deleteRecursively()
        }
    }

    private suspend fun ensureBotChat(): Long {
        if (stage != AuthStage.READY) error("TG $index not connected")
        if (botChatId != 0L) return botChatId
        val cleanBot = botUsername.trim().removePrefix("@").ifBlank { "TakslyBot" }
        val res = sendTd(TdApi.SearchPublicChat().apply { username = cleanBot })
        if (res is TdApi.Chat) {
            botChatId = res.id
            sendTd(TdApi.OpenChat().apply { chatId = botChatId })
            val hist = sendTd(TdApi.GetChatHistory().apply {
                chatId = botChatId; fromMessageId = 0L; offset = 0; limit = 20; onlyLocal = false
            })
            if (hist is TdApi.Messages) {
                hist.messages?.forEach { m ->
                    messagesById[m.id] = m
                    msgSeq++
                    msgUpdatedSeq[m.id] = msgSeq
                }
            }
            return botChatId
        }
        error("Bot @$cleanBot not found")
    }

    private fun extractText(m: TdApi.Message): String {
        val c = m.content
        return if (c is TdApi.MessageText) c.text?.text ?: "" else ""
    }

    private fun listInlineButtons(m: TdApi.Message): List<TdApi.InlineKeyboardButton> {
        val rm = m.replyMarkup as? TdApi.ReplyMarkupInlineKeyboard ?: return emptyList()
        return rm.rows?.flatMap { it.toList() } ?: emptyList()
    }

    private suspend fun findReplyKeyboardButtonText(chatId: Long, keyword: String): String? {
        val fromMsgs = latestBotMessages(chatId)
            .mapNotNull { it.replyMarkup as? TdApi.ReplyMarkupShowKeyboard }
            .flatMap { it.rows?.flatMap { r -> r.toList() } ?: emptyList() }
            .firstOrNull { it.text.contains(keyword, ignoreCase = true) }
            ?.text
        if (!fromMsgs.isNullOrBlank()) return fromMsgs

        val chatObj = sendTd(TdApi.GetChat().apply { this.chatId = chatId }) as? TdApi.Chat
        val rmId = chatObj?.replyMarkupMessageId ?: 0L
        if (rmId != 0L) {
            val rmMsg = sendTd(TdApi.GetMessage().apply { this.chatId = chatId; this.messageId = rmId }) as? TdApi.Message
            val rm = rmMsg?.replyMarkup as? TdApi.ReplyMarkupShowKeyboard
            val btn = rm?.rows?.flatMap { it.toList() }?.firstOrNull { it.text.contains(keyword, ignoreCase = true) }
            if (btn != null) return btn.text
        }
        return null
    }

    private suspend fun sendBotText(chatId: Long, text: String) {
        val content = TdApi.InputMessageText().apply {
            this.text = TdApi.FormattedText().apply { this.text = text }
        }
        sendTd(TdApi.SendMessage().apply {
            this.chatId = chatId
            this.inputMessageContent = content
        })
    }

    private suspend fun clickInlineButtonOnce(m: TdApi.Message, btn: TdApi.InlineKeyboardButton): Boolean {
        val key = "${m.chatId}:${m.id}:${btn.text.trim()}"
        if (!clickedButtonKeys.add(key)) return false
        val cb = btn.type as? TdApi.InlineKeyboardButtonTypeCallback ?: return false
        val res = sendTd(TdApi.GetCallbackQueryAnswer().apply {
            chatId = m.chatId
            messageId = m.id
            payload = TdApi.CallbackQueryPayloadData().apply { data = cb.data }
        })
        return res !is TdApi.Error
    }

    private fun latestBotMessages(chatId: Long): List<TdApi.Message> =
        messagesById.values
            .filter { it.chatId == chatId && !it.isOutgoing }
            .sortedByDescending { it.id }

    private suspend fun waitAndClickInlineButton(
        chatId: Long,
        minSeq: Long,
        timeoutMs: Long = 18_000,
        matcher: (String) -> Boolean
    ): Pair<TdApi.Message, String>? {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val msgs = latestBotMessages(chatId)
            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < minSeq) continue
                val btn = listInlineButtons(m).firstOrNull { matcher(it.text.trim()) }
                if (btn != null) {
                    val key = "${m.chatId}:${m.id}:${btn.text.trim()}"
                    if (!clickedButtonKeys.contains(key) && clickInlineButtonOnce(m, btn)) {
                        return m to btn.text.trim()
                    }
                }
            }
            delay(350)
        }
        return null
    }

    suspend fun runGetEmailFlow(onLog: (String) -> Unit): ParsedBotCreds = withContext(Dispatchers.IO) {
        val chatId = ensureBotChat()
        val tasksText = findReplyKeyboardButtonText(chatId, "tasks") ?: "📋 Tasks"
        val seq0 = msgSeq + 1
        onLog("🤖 [TG$index] Pressing '$tasksText'...")
        sendBotText(chatId, tasksText)

        // ১) ($0.0350) অথবা সরাসরি Create Twitter (2FA) ($0.0350) বাটনে ১ বার ক্লিক
        val step1 = waitAndClickInlineButton(chatId, seq0, 18_000) { t ->
            t.contains("0.0350")
        } ?: error("($0.0350) button not found")
        onLog("🤖 [TG$index] Clicked '${step1.second}'")

        // ২) যদি প্রথমটি Create Twitter না হয়ে থাকে, তবে Create Twitter (2FA) ($0.0350) বাটনে ১ বার ক্লিক
        if (!step1.second.contains("create twitter", ignoreCase = true)) {
            val seq2 = msgSeq + 1
            val step2 = waitAndClickInlineButton(chatId, minOf(seq0, seq2), 18_000) { t ->
                (t.contains("create twitter", ignoreCase = true) || t.contains("twitter", ignoreCase = true)) && t.contains("0.0350")
            } ?: error("Create Twitter (2FA) ($0.0350) button not found")
            onLog("🤖 [TG$index] Clicked '${step2.second}'")
        }

        // ৩) Start বাটনে ১ বার ক্লিক
        val seqBeforeStart = msgSeq + 1
        val step3 = waitAndClickInlineButton(chatId, seq0, 18_000) { t ->
            t.equals("Start", ignoreCase = true) || (t.contains("Start", ignoreCase = true) && !t.contains("Restart", ignoreCase = true))
        } ?: error("Start button not found")
        onLog("🤖 [TG$index] Clicked '${step3.second}'")

        // ৪) Login / Password / Email মেসেজ পার্স করা
        val deadline = System.currentTimeMillis() + 25_000
        while (System.currentTimeMillis() < deadline) {
            val msgs = latestBotMessages(chatId)
            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < seqBeforeStart) continue
                val txt = extractText(m)
                val login = Regex("(?im)^\\s*Login\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                val pass = Regex("(?im)^\\s*Password\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                val email = Regex("(?im)^\\s*Email\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                if (!login.isNullOrBlank() && !pass.isNullOrBlank() && !email.isNullOrBlank()) {
                    return@withContext ParsedBotCreds(login.trim(), pass.trim(), email.trim())
                }
            }
            delay(400)
        }
        error("Account credentials message timeout")
    }

    private suspend fun clickLatestButtonAndRead6DigitCode(
        timeoutMs: Long,
        onLog: (String) -> Unit,
        matcher: (String) -> Boolean
    ): String {
        val chatId = ensureBotChat()
        val beforeMaxId = latestBotMessages(chatId).maxOfOrNull { it.id } ?: 0L
        val targetMsg = latestBotMessages(chatId).firstOrNull { m ->
            listInlineButtons(m).any { matcher(it.text.trim()) }
        } ?: error("Target bot button not found in recent messages")

        val btn = listInlineButtons(targetMsg).first { matcher(it.text.trim()) }
        val clicked = clickInlineButtonOnce(targetMsg, btn)
        if (!clicked) error("Button '${btn.text}' already clicked once")
        onLog("🤖 [TG$index] Clicked '${btn.text}'")

        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val newMsgs = latestBotMessages(chatId).filter { it.id > beforeMaxId }
            for (m in newMsgs) {
                val txt = extractText(m).trim()
                if (txt.isEmpty()) continue
                val lower = txt.lowercase()
                if (lower.contains("please wait") || lower.contains("checking") || lower.contains("fetching") || lower.contains("totp")) continue
                val clean = txt.replace(Regex("https?://\\S+"), " ")
                val code = Regex("\\b(\\d{6})\\b").find(clean)?.groupValues?.get(1)
                if (code != null) return code
            }
            delay(450)
        }
        error("6-digit code timeout")
    }

    suspend fun runGetCodeFlow(onLog: (String) -> Unit): String = withContext(Dispatchers.IO) {
        clickLatestButtonAndRead6DigitCode(30_000, onLog) { t ->
            t.contains("get code", ignoreCase = true)
        }
    }

    suspend fun runGetExtraEmailCodeFlow(onLog: (String) -> Unit): String = withContext(Dispatchers.IO) {
        clickLatestButtonAndRead6DigitCode(45_000, onLog) { t ->
            (t.contains("extra", ignoreCase = true) && t.contains("email", ignoreCase = true)) ||
                t.contains("get extra 2fa", ignoreCase = true)
        }
    }

    suspend fun send2faKeyOnce(key: String, onLog: (String) -> Unit) = withContext(Dispatchers.IO) {
        val clean = key.trim()
        if (clean.isEmpty() || clean == lastSent2faKey) return@withContext
        val chatId = ensureBotChat()
        lastSent2faKey = clean
        sendBotText(chatId, clean)
        onLog("🤖 [TG$index] Sent 2FA Key to bot")
    }

    suspend fun waitCookiePromptSendAndRegister(cookies: String, onLog: (String) -> Unit) = withContext(Dispatchers.IO) {
        val clean = cookies.trim()
        if (clean.isEmpty() || clean == lastSentCookies) return@withContext
        val chatId = ensureBotChat()

        val deadline = System.currentTimeMillis() + 25_000
        var promptSeen = false
        while (System.currentTimeMillis() < deadline) {
            val found = latestBotMessages(chatId).take(5).any { m ->
                val t = extractText(m).lowercase()
                t.contains("send the account") || t.contains("🍪") || t.contains("cookie")
            }
            if (found) { promptSeen = true; break }
            delay(500)
        }
        if (!promptSeen) onLog("⚠️ [TG$index] Cookie prompt wait timeout, sending anyway...")

        lastSentCookies = clean
        val seqBefore = msgSeq + 1
        sendBotText(chatId, clean)
        onLog("🍪 [TG$index] Sent X Cookies to bot")

        val reg = waitAndClickInlineButton(chatId, seqBefore, 25_000) { t ->
            t.contains("account registered", ignoreCase = true) || t.contains("registered", ignoreCase = true)
        }
        if (reg != null) onLog("✅ [TG$index] Clicked '${reg.second}'!")
        else onLog("⚠️ [TG$index] 'Account Registered' button not seen")
    }

    fun resetTaskGuards() {
        lastSent2faKey = ""
        lastSentCookies = ""
    }
}
