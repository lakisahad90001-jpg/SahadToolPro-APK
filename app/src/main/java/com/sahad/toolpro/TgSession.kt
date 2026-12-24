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

data class ParsedBotCreds(
    val login: String,
    val password: String,
    val email: String,
    val name: String
)

data class LiveBotButton(
    val text: String,
    val isReplyKeyboard: Boolean,
    val chatId: Long,
    val messageId: Long,
    val callbackData: ByteArray?
)

data class BotScanResult(
    val latestText: String,
    val buttons: List<LiveBotButton>
)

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
    private var seqAfter2faKey: Long = 0L
    private var msgSeq: Long = 0L
    private val msgUpdatedSeq = ConcurrentHashMap<Long, Long>()

    private val stateListeners = Collections.synchronizedSet(LinkedHashSet<() -> Unit>())
    fun addListener(l: () -> Unit) { stateListeners.add(l) }
    fun removeListener(l: () -> Unit) { stateListeners.remove(l) }
    private fun notifyState() { main.post { for (l in stateListeners.toList()) l.invoke() } }

    fun init(ctx: Context) {
        if (!::appCtx.isInitialized) appCtx = ctx.applicationContext
        BotFlowStore.init(appCtx)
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
                if (botChatId == 0L || m.chatId == botChatId) recordMessage(m)
            }
            is TdApi.UpdateMessageEdited -> {
                if (botChatId == 0L || obj.chatId == botChatId) refreshMsg(obj.chatId, obj.messageId)
            }
            is TdApi.UpdateMessageContent -> {
                if (botChatId == 0L || obj.chatId == botChatId) refreshMsg(obj.chatId, obj.messageId)
            }
            is TdApi.UpdateChatReplyMarkup -> {
                if ((botChatId == 0L || obj.chatId == botChatId) && obj.replyMarkupMessage != null) {
                    obj.replyMarkupMessage?.let { recordMessage(it) }
                }
            }
        }
    }

    private fun replyBtnsKey(m: TdApi.Message): String {
        val rm = m.replyMarkup as? TdApi.ReplyMarkupShowKeyboard ?: return ""
        return rm.rows?.flatMap { it.toList() }?.joinToString("|") { it.text } ?: ""
    }

    private fun recordMessage(m: TdApi.Message) {
        val prev = messagesById[m.id]
        val prevText = prev?.let { extractText(it) } ?: ""
        val newText = extractText(m)
        val prevBtns = prev?.let { listInlineButtons(it).joinToString("|") { b -> b.text } } ?: ""
        val newBtns = listInlineButtons(m).joinToString("|") { b -> b.text }
        val prevR = prev?.let { replyBtnsKey(it) } ?: ""
        val newR = replyBtnsKey(m)
        if (prev == null || prevText != newText || prevBtns != newBtns || prevR != newR) {
            messagesById[m.id] = m
            msgSeq++
            msgUpdatedSeq[m.id] = msgSeq
        } else {
            messagesById[m.id] = m
        }
    }

    private fun refreshMsg(chatId: Long, msgId: Long) {
        val c = client ?: return
        c.send(TdApi.GetMessage().apply { this.chatId = chatId; this.messageId = msgId }) { res ->
            if (res is TdApi.Message) recordMessage(res)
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
                delay(700)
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

    private suspend fun refreshChatHistory(chatId: Long, limit: Int = 10) {
        val hist = sendTd(TdApi.GetChatHistory().apply {
            this.chatId = chatId; fromMessageId = 0L; offset = 0; this.limit = limit; onlyLocal = false
        })
        if (hist is TdApi.Messages) {
            hist.messages?.forEach { m -> recordMessage(m) }
        }
        val chatObj = sendTd(TdApi.GetChat().apply { this.chatId = chatId }) as? TdApi.Chat
        val rmId = chatObj?.replyMarkupMessageId ?: 0L
        if (rmId != 0L) {
            val rmMsg = sendTd(TdApi.GetMessage().apply { this.chatId = chatId; this.messageId = rmId }) as? TdApi.Message
            if (rmMsg != null) recordMessage(rmMsg)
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
            refreshChatHistory(botChatId, 20)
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

    private fun listReplyButtons(m: TdApi.Message): List<String> {
        val rm = m.replyMarkup as? TdApi.ReplyMarkupShowKeyboard ?: return emptyList()
        return rm.rows?.flatMap { it.toList() }?.map { it.text } ?: emptyList()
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

    private suspend fun clickInlineButtonOnce(
        m: TdApi.Message,
        btn: TdApi.InlineKeyboardButton,
        forceReclick: Boolean = false
    ): Boolean {
        val key = "${m.chatId}:${m.id}:${btn.text.trim()}"
        if (forceReclick) clickedButtonKeys.remove(key)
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

    private fun matchBtnText(actual: String, keyword: String): Boolean {
        val a = actual.trim()
        val k = keyword.trim()
        if (a.equals(k, ignoreCase = true) || a.contains(k, ignoreCase = true)) return true
        val kNoEmoji = k.replace(Regex("[^\\p{L}\\p{N}\\s().$]+"), "").trim()
        return kNoEmoji.length >= 3 && a.contains(kNoEmoji, ignoreCase = true)
    }

    private suspend fun waitAndTriggerAnyButton(
        chatId: Long,
        keyword: String,
        minSeq: Long,
        timeoutMs: Long = 20_000,
        allowActiveKeyboard: Boolean = false,
        forceReclick: Boolean = false,
        onLog: (String) -> Unit
    ): Pair<String, Long> {
        val deadline = System.currentTimeMillis() + timeoutMs
        var polls = 0
        refreshChatHistory(chatId, 10)

        while (System.currentTimeMillis() < deadline) {
            val msgs = latestBotMessages(chatId)

            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < minSeq) continue
                val btn = listInlineButtons(m).firstOrNull { matchBtnText(it.text, keyword) }
                if (btn != null) {
                    val key = "${m.chatId}:${m.id}:${btn.text.trim()}"
                    if (forceReclick || !clickedButtonKeys.contains(key)) {
                        val nextMinSeq = msgSeq + 1
                        if (clickInlineButtonOnce(m, btn, forceReclick)) {
                            onLog("🤖 [TG$index] Clicked '${btn.text.trim()}'")
                            return btn.text.trim() to nextMinSeq
                        }
                    }
                }
            }

            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < minSeq) continue
                val rBtn = listReplyButtons(m).firstOrNull { matchBtnText(it, keyword) }
                if (rBtn != null) {
                    val nextMinSeq = msgSeq + 1
                    sendBotText(chatId, rBtn)
                    onLog("🤖 [TG$index] Pressed '$rBtn'")
                    return rBtn to nextMinSeq
                }
            }

            if (allowActiveKeyboard) {
                val activeKb = msgs.firstOrNull { listReplyButtons(it).isNotEmpty() }
                val rBtn = activeKb?.let { listReplyButtons(it).firstOrNull { b -> matchBtnText(b, keyword) } }
                if (rBtn != null) {
                    val nextMinSeq = msgSeq + 1
                    sendBotText(chatId, rBtn)
                    onLog("🤖 [TG$index] Pressed '$rBtn'")
                    return rBtn to nextMinSeq
                }
            }

            polls++
            if (polls % 4 == 0) refreshChatHistory(chatId, 10)
            delay(250)
        }

        val latestMsgs = latestBotMessages(chatId).take(3)
        val inlineSeen = latestMsgs.flatMap { listInlineButtons(it) }.joinToString(", ") { it.text }
        val replySeen = latestMsgs.firstOrNull { listReplyButtons(it).isNotEmpty() }?.let { listReplyButtons(it) }?.joinToString(", ") ?: ""
        onLog("ℹ️ [TG$index] Seen Inline=[$inlineSeen] | KB=[$replySeen]")
        error("Button '$keyword' not found")
    }

    suspend fun scanLiveButtons(): BotScanResult = withContext(Dispatchers.IO) {
        val chatId = ensureBotChat()
        refreshChatHistory(chatId, 12)
        val result = mutableListOf<LiveBotButton>()
        val seen = HashSet<String>()

        val recent = latestBotMessages(chatId).take(6)
        val activeReply = recent.firstOrNull { listReplyButtons(it).isNotEmpty() }
        if (activeReply != null) {
            for (rk in listReplyButtons(activeReply)) {
                if (seen.add("R:$rk")) result.add(LiveBotButton(rk, true, chatId, 0L, null))
            }
        }
        for (m in recent) {
            for (btn in listInlineButtons(m)) {
                val cb = btn.type as? TdApi.InlineKeyboardButtonTypeCallback ?: continue
                val k = "I:${m.id}:${btn.text.trim()}"
                if (seen.add(k)) result.add(LiveBotButton(btn.text.trim(), false, m.chatId, m.id, cb.data))
            }
        }
        val latestTxt = recent.firstOrNull { extractText(it).isNotBlank() }?.let { extractText(it) } ?: "(No recent text)"
        BotScanResult(latestTxt, result)
    }

    suspend fun pressLiveButton(btn: LiveBotButton) = withContext(Dispatchers.IO) {
        val chatId = ensureBotChat()
        if (btn.isReplyKeyboard) {
            sendBotText(chatId, btn.text)
        } else if (btn.callbackData != null) {
            sendTd(TdApi.GetCallbackQueryAnswer().apply {
                this.chatId = btn.chatId
                this.messageId = btn.messageId
                this.payload = TdApi.CallbackQueryPayloadData().apply { data = btn.callbackData }
            })
        }
    }

    private fun generateAmericanName(): String {
        val firsts = listOf(
            "James", "Michael", "Daniel", "Matthew", "Ethan", "Logan", "Noah", "Lucas", "Mason", "Liam",
            "Jacob", "Ryan", "Tyler", "Brandon", "Austin", "Caleb", "Nathan", "Dylan", "Owen", "Hunter",
            "Olivia", "Emma", "Sophia", "Ava", "Mia", "Emily", "Chloe", "Grace", "Hannah", "Madison"
        )
        val lasts = listOf(
            "Carter", "Bennett", "Parker", "Cooper", "Morgan", "Reed", "Evans", "Collins", "Brooks", "Foster",
            "Miller", "Davis", "Wilson", "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin",
            "Walker", "Young", "Allen", "King", "Wright", "Scott", "Torres", "Hill", "Adams", "Baker"
        )
        return "${firsts.random()} ${lasts.random()}"
    }

    suspend fun runGetEmailFlow(onLog: (String) -> Unit): ParsedBotCreds = withContext(Dispatchers.IO) {
        val chatId = ensureBotChat()
        val steps = BotFlowStore.snapshotEmailSteps()
        if (steps.isEmpty()) error("No Get Email steps configured!")

        var currentMinSeq = 0L
        var lastClickedText = ""
        var seqBeforeLastClick = msgSeq + 1

        for ((idx, stepKw) in steps.withIndex()) {
            if (idx > 0 && lastClickedText.contains(stepKw, ignoreCase = true)) continue
            val res = waitAndTriggerAnyButton(
                chatId = chatId,
                keyword = stepKw,
                minSeq = if (idx == 0) 0L else currentMinSeq,
                timeoutMs = 20_000,
                allowActiveKeyboard = (idx == 0),
                onLog = onLog
            )
            lastClickedText = res.first
            seqBeforeLastClick = res.second
            currentMinSeq = res.second
            delay(150)
        }

        val deadline = System.currentTimeMillis() + 25_000
        var polls = 0
        while (System.currentTimeMillis() < deadline) {
            val msgs = latestBotMessages(chatId)
            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < seqBeforeLastClick) continue
                val txt = extractText(m)
                val login = Regex("(?im)^\\s*Login\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                val pass = Regex("(?im)^\\s*Password\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                val email = Regex("(?im)^\\s*Email\\s*:\\s*(\\S+)").find(txt)?.groupValues?.get(1)
                if (!login.isNullOrBlank() && !pass.isNullOrBlank() && !email.isNullOrBlank()) {
                    val botName = Regex("(?im)^\\s*Name\\s*:\\s*(.+)$").find(txt)?.groupValues?.get(1)?.trim()
                    val finalName = if (!botName.isNullOrBlank()) botName else generateAmericanName()
                    return@withContext ParsedBotCreds(login.trim(), pass.trim(), email.trim(), finalName)
                }
            }
            polls++
            if (polls % 4 == 0) refreshChatHistory(chatId, 8)
            delay(250)
        }
        error("Account credentials message timeout")
    }

    private fun extract6DigitCodeFromBotMessage(txt: String): String? {
        val clean = txt.replace(Regex("https?://\\S+"), " ")
            .replace(Regex("\\b\\d{2}:\\d{2}(:\\d{2})?\\b"), " ")
        Regex("(?i)(?:code|otp|pin|verification)[^\\d\\n]{0,16}(\\d{6})\\b").find(clean)?.let {
            return it.groupValues[1]
        }
        Regex("\\b(\\d{6})\\b").find(clean)?.let { return it.groupValues[1] }
        Regex("\\b(\\d{3})[-\\s](\\d{3})\\b").find(clean)?.let {
            return it.groupValues[1] + it.groupValues[2]
        }
        return null
    }

    private suspend fun executeCodeStepsAndRead6Digit(
        steps: List<String>,
        timeoutMs: Long,
        forceReclick: Boolean = false,
        onLog: (String) -> Unit
    ): String {
        val chatId = ensureBotChat()
        if (steps.isEmpty()) error("No Code steps configured!")

        var currentMinSeq = 0L
        var seqBeforeLast = msgSeq + 1
        var beforeMaxId = latestBotMessages(chatId).maxOfOrNull { it.id } ?: 0L

        for ((idx, kw) in steps.withIndex()) {
            beforeMaxId = latestBotMessages(chatId).maxOfOrNull { it.id } ?: 0L
            val res = waitAndTriggerAnyButton(
                chatId = chatId,
                keyword = kw,
                minSeq = if (idx == 0) 0L else currentMinSeq,
                timeoutMs = 20_000,
                allowActiveKeyboard = (idx == 0),
                forceReclick = forceReclick,
                onLog = onLog
            )
            seqBeforeLast = res.second
            currentMinSeq = res.second
            delay(150)
        }

        val deadline = System.currentTimeMillis() + timeoutMs
        var polls = 0
        val loggedReplies = HashSet<Long>()
        while (System.currentTimeMillis() < deadline) {
            val msgs = latestBotMessages(chatId)
            for (m in msgs) {
                val seq = msgUpdatedSeq[m.id] ?: 0L
                val isNewOrEdited = m.id > beforeMaxId || seq >= seqBeforeLast
                if (!isNewOrEdited) continue

                val txt = extractText(m).trim()
                if (txt.isEmpty()) continue
                if (loggedReplies.add(m.id)) {
                    onLog("📩 [TG$index] Bot: ${txt.replace("\n", " ").take(65)}")
                }
                val code = extract6DigitCodeFromBotMessage(txt)
                if (code != null) return code
            }
            polls++
            if (polls % 4 == 0) refreshChatHistory(chatId, 8)
            delay(250)
        }
        error("6-digit code timeout")
    }

    suspend fun runCustomFlow(steps: List<String>, readsCode: Boolean, onLog: (String) -> Unit): String? = withContext(Dispatchers.IO) {
        if (readsCode) {
            return@withContext executeCodeStepsAndRead6Digit(steps, 30_000, false, onLog)
        }
        val chatId = ensureBotChat()
        var currentMinSeq = 0L
        for ((idx, kw) in steps.withIndex()) {
            val res = waitAndTriggerAnyButton(
                chatId = chatId,
                keyword = kw,
                minSeq = if (idx == 0) 0L else currentMinSeq,
                timeoutMs = 20_000,
                allowActiveKeyboard = (idx == 0),
                onLog = onLog
            )
            currentMinSeq = res.second
            delay(150)
        }
        null
    }

    suspend fun runGetCodeFlow(onLog: (String) -> Unit): String = withContext(Dispatchers.IO) {
        executeCodeStepsAndRead6Digit(BotFlowStore.snapshotCodeSteps(), 30_000, false, onLog)
    }

    suspend fun runGetExtraEmailCodeFlow(forceReclick: Boolean = false, onLog: (String) -> Unit): String = withContext(Dispatchers.IO) {
        executeCodeStepsAndRead6Digit(BotFlowStore.snapshotExtraSteps(), 45_000, forceReclick, onLog)
    }

    suspend fun send2faKeyOnce(key: String, onLog: (String) -> Unit) = withContext(Dispatchers.IO) {
        val clean = key.trim()
        if (clean.isEmpty() || clean == lastSent2faKey) return@withContext
        val chatId = ensureBotChat()
        lastSent2faKey = clean
        seqAfter2faKey = msgSeq + 1
        sendBotText(chatId, clean)
        onLog("🤖 [TG$index] Sent 2FA Key to bot")
    }

    suspend fun waitCookiePromptSendAndRegister(cookies: String, onLog: (String) -> Unit) = withContext(Dispatchers.IO) {
        val clean = cookies.trim()
        if (clean.isEmpty() || clean == lastSentCookies) return@withContext
        val chatId = ensureBotChat()
        val promptKw = BotFlowStore.cookiePromptKeyword.lowercase()
        val regKw = BotFlowStore.registeredStep

        val deadline = System.currentTimeMillis() + 28_000
        var promptSeen = false
        while (System.currentTimeMillis() < deadline) {
            refreshChatHistory(chatId, 8)
            val found = latestBotMessages(chatId).take(6).any { m ->
                val seq = msgUpdatedSeq[m.id] ?: 0L
                if (seq < seqAfter2faKey) return@any false
                val t = extractText(m).lowercase()
                t.contains(promptKw) || t.contains("🍪") || (t.contains("send") && t.contains("cookie"))
            }
            if (found) { promptSeen = true; break }
            delay(400)
        }
        if (!promptSeen) onLog("⚠️ [TG$index] Cookie prompt wait timeout, sending anyway...")

        lastSentCookies = clean
        val seqBefore = msgSeq + 1
        sendBotText(chatId, clean)
        onLog("🍪 [TG$index] Sent X Cookies to bot")

        val reg = waitAndTriggerAnyButton(
            chatId = chatId,
            keyword = regKw,
            minSeq = seqBefore,
            timeoutMs = 30_000,
            allowActiveKeyboard = true,
            onLog = onLog
        )
        onLog("✅ [TG$index] Confirmed '${reg.first}'!")
    }

    fun resetTaskGuards() {
        lastSent2faKey = ""
        lastSentCookies = ""
        seqAfter2faKey = 0L
    }
}
