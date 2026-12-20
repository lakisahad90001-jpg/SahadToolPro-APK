package com.sahad.toolpro

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class TelegramConnectActivity : AppCompatActivity() {

    private var activeTg = 1
    private lateinit var btnTg1: Button
    private lateinit var btnTg2: Button
    private lateinit var tvSubStatus: TextView
    private lateinit var tvBannerStatus: TextView
    private lateinit var tvStatusBox: TextView
    private lateinit var etApiId: EditText
    private lateinit var etApiHash: EditText
    private lateinit var etPhone: EditText
    private lateinit var etBotUser: EditText
    private lateinit var etOtpCode: EditText
    private lateinit var et2faPass: EditText

    private val listener: () -> Unit = { syncUi() }

    private fun boxBg(fill: String, stroke: String, radiusDp: Float = 10f): GradientDrawable {
        val dp = resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.parseColor(fill))
            setStroke((1 * dp).toInt(), Color.parseColor(stroke))
            cornerRadius = radiusDp * dp
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TgManager.init(this)
        activeTg = intent.getIntExtra("tg_index", 1).coerceIn(1, 2)
        buildUi()
        TgManager.tg1.addListener(listener)
        TgManager.tg2.addListener(listener)
        loadFieldsFromSession()
        syncUi()
    }

    private fun buildUi() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#060A14"))
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0B1120"))
            setPadding(d(10), d(8), d(10), d(8))
        }
        val btnBack = Button(this).apply {
            text = "← Back"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = boxBg("#1E293B", "#334155", 8f)
            setPadding(d(10), 0, d(10), 0)
            setOnClickListener { finish() }
        }
        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(10), 0, d(8), 0)
        }
        val tvTitle = TextView(this).apply {
            text = "TG Connect"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        tvSubStatus = TextView(this).apply {
            text = "TG 1"
            textSize = 11f
            setTextColor(Color.parseColor("#FBBF24"))
        }
        titleCol.addView(tvTitle)
        titleCol.addView(tvSubStatus)

        val btnBotCmds = Button(this).apply {
            text = "⚙️ Bot Cmds"
            isAllCaps = false
            textSize = 11.5f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            background = boxBg("#059669", "#10B981", 8f)
            setPadding(d(10), 0, d(10), 0)
            setOnClickListener {
                startActivity(Intent(this@TelegramConnectActivity, BotFlowActivity::class.java).apply {
                    putExtra("tg_index", activeTg)
                })
            }
        }
        header.addView(btnBack, LinearLayout.LayoutParams(-2, d(34)))
        header.addView(titleCol, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(btnBotCmds, LinearLayout.LayoutParams(-2, d(34)))
        root.addView(header)

        val tabRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(d(12), d(10), d(12), d(4))
        }
        btnTg1 = Button(this).apply {
            text = "● TG 1"
            isAllCaps = false
            textSize = 12f
            setOnClickListener { switchTab(1) }
        }
        btnTg2 = Button(this).apply {
            text = "● TG 2"
            isAllCaps = false
            textSize = 12f
            setOnClickListener { switchTab(2) }
        }
        tabRow.addView(btnTg1, LinearLayout.LayoutParams(0, d(38), 1f).apply { marginEnd = d(8) })
        tabRow.addView(btnTg2, LinearLayout.LayoutParams(0, d(38), 1f))
        root.addView(tabRow)

        tvBannerStatus = TextView(this).apply {
            text = "Status: Waiting"
            textSize = 11.5f
            setTextColor(Color.parseColor("#FBBF24"))
            setPadding(d(14), d(4), d(14), d(6))
        }
        root.addView(tvBannerStatus)

        val scroll = ScrollView(this)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = boxBg("#0F172A", "#1E293B", 14f)
            setPadding(d(14), d(14), d(14), d(14))
        }

        fun label(t: String) = TextView(this).apply {
            text = t
            textSize = 11f
            setTextColor(Color.parseColor("#CBD5E1"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, d(8), 0, d(4))
        }

        fun input(hint: String, type: Int = InputType.TYPE_CLASS_TEXT) = EditText(this).apply {
            this.hint = hint
            inputType = type
            textSize = 13f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            background = boxBg("#111827", "#334155", 9f)
            setPadding(d(12), d(8), d(12), d(8))
            isSingleLine = true
        }

        card.addView(TextView(this).apply {
            text = "Telegram API Login (OTP)"
            textSize = 15f
            setTextColor(Color.parseColor("#38BDF8"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        card.addView(TextView(this).apply {
            text = "Enter Telegram API ID & Hash (my.telegram.org), then login with Phone OTP."
            textSize = 11f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, d(2), 0, d(6))
        })

        card.addView(label("Telegram API ID"))
        etApiId = input("e.g. 12345678", InputType.TYPE_CLASS_NUMBER)
        card.addView(etApiId, LinearLayout.LayoutParams(-1, d(42)))

        card.addView(label("Telegram API Hash"))
        etApiHash = input("32-char API Hash")
        card.addView(etApiHash, LinearLayout.LayoutParams(-1, d(42)))

        card.addView(label("Phone Number (with country code)"))
        etPhone = input("+88017xxxxxxxx", InputType.TYPE_CLASS_PHONE)
        card.addView(etPhone, LinearLayout.LayoutParams(-1, d(42)))

        card.addView(label("Target Bot Username (without @)"))
        etBotUser = input("TakslyBot")
        card.addView(etBotUser, LinearLayout.LayoutParams(-1, d(42)))

        val btnSendOtp = Button(this).apply {
            text = "1. Send OTP Code"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            background = boxBg("#4F46E5", "#6366F1", 10f)
            setOnClickListener {
                val id = etApiId.text.toString().trim().toIntOrNull() ?: 0
                val hash = etApiHash.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val bot = etBotUser.text.toString().trim()
                if (id <= 0 || hash.isBlank() || phone.isBlank()) {
                    Toast.makeText(this@TelegramConnectActivity, "API ID, Hash ও Phone দিন!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                TgManager.session(activeTg).sendOtpCode(id, hash, phone, bot)
            }
        }
        card.addView(btnSendOtp, LinearLayout.LayoutParams(-1, d(44)).apply { topMargin = d(12) })

        card.addView(label("Telegram OTP Code"))
        etOtpCode = input("Enter 5-digit OTP from Telegram", InputType.TYPE_CLASS_NUMBER)
        card.addView(etOtpCode, LinearLayout.LayoutParams(-1, d(42)))

        card.addView(label("2FA Cloud Password (only if enabled on Telegram)"))
        et2faPass = input("Optional 2FA Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        card.addView(et2faPass, LinearLayout.LayoutParams(-1, d(42)))

        val btnVerify = Button(this).apply {
            text = "2. Verify OTP & Connect"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            background = boxBg("#0284C7", "#38BDF8", 10f)
            setOnClickListener {
                TgManager.session(activeTg).verifyOtpAndPassword(
                    etOtpCode.text.toString(),
                    et2faPass.text.toString()
                )
            }
        }
        card.addView(btnVerify, LinearLayout.LayoutParams(-1, d(44)).apply { topMargin = d(12) })

        tvStatusBox = TextView(this).apply {
            text = "Not Connected"
            textSize = 12f
            setTextColor(Color.parseColor("#FBBF24"))
            background = boxBg("#070B14", "#1E293B", 8f)
            setPadding(d(10), d(10), d(10), d(10))
        }
        card.addView(tvStatusBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(10) })

        val btnLogout = Button(this).apply {
            text = "Logout / Reset TG Session"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = boxBg("#991B1B", "#DC2626", 9f)
            setOnClickListener {
                TgManager.session(activeTg).logout()
                etOtpCode.setText("")
            }
        }
        card.addView(btnLogout, LinearLayout.LayoutParams(-1, d(38)).apply { topMargin = d(12) })

        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(12), d(4), d(12), d(18))
        }
        wrap.addView(card)
        scroll.addView(wrap)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun switchTab(idx: Int) {
        activeTg = idx
        loadFieldsFromSession()
        syncUi()
    }

    private fun loadFieldsFromSession() {
        val s = TgManager.session(activeTg)
        etApiId.setText(if (s.apiId > 0) s.apiId.toString() else "")
        etApiHash.setText(s.apiHash)
        etPhone.setText(s.phoneNumber)
        etBotUser.setText(s.botUsername)
        etOtpCode.setText("")
        et2faPass.setText("")
    }

    private fun syncUi() {
        val s1Ready = TgManager.isReady(1)
        val s2Ready = TgManager.isReady(2)
        btnTg1.text = if (s1Ready) "✓ TG 1" else "○ TG 1"
        btnTg2.text = if (s2Ready) "✓ TG 2" else "○ TG 2"
        btnTg1.background = boxBg(if (activeTg == 1) "#7C3AED" else "#1E293B", "#475569", 9f)
        btnTg2.background = boxBg(if (activeTg == 2) "#7C3AED" else "#1E293B", "#475569", 9f)
        btnTg1.setTextColor(Color.WHITE)
        btnTg2.setTextColor(Color.WHITE)

        val cur = TgManager.session(activeTg)
        tvSubStatus.text = cur.statusText
        tvBannerStatus.text = "TG $activeTg Status: ${cur.statusText}"
        tvStatusBox.text = cur.statusText

        val clr = when (cur.stage) {
            TgSession.AuthStage.READY -> "#34D399"
            TgSession.AuthStage.ERROR -> "#F87171"
            else -> "#FBBF24"
        }
        tvSubStatus.setTextColor(Color.parseColor(clr))
        tvBannerStatus.setTextColor(Color.parseColor(clr))
        tvStatusBox.setTextColor(Color.parseColor(clr))
    }

    override fun onDestroy() {
        TgManager.tg1.removeListener(listener)
        TgManager.tg2.removeListener(listener)
        super.onDestroy()
    }
}
