package com.sahad.toolpro

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*

class BotFlowActivity : AppCompatActivity() {

    private var activeTg = 1
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private lateinit var btnTgSwitch: Button
    private lateinit var btnScan: Button
    private lateinit var tvBotMsg: TextView
    private lateinit var liveButtonsBox: LinearLayout
    private lateinit var emailStepsBox: LinearLayout
    private lateinit var codeStepsBox: LinearLayout
    private lateinit var customButtonsBox: LinearLayout
    private lateinit var etAddEmail: EditText
    private lateinit var etAddCode: EditText
    private lateinit var etExtraBtn: EditText
    private lateinit var etRegBtn: EditText
    private lateinit var etCookiePrompt: EditText
    private lateinit var etCustomName: EditText
    private lateinit var etCustomSteps: EditText
    private lateinit var cbCustomReadsCode: CheckBox

    private fun bg(fill: String, stroke: String, r: Float = 9f): GradientDrawable {
        val dp = resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.parseColor(fill))
            setStroke((1 * dp).toInt(), Color.parseColor(stroke))
            cornerRadius = r * dp
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TgManager.init(this)
        BotFlowStore.init(this)
        activeTg = intent.getIntExtra("tg_index", TgManager.slot1TgIndex).coerceIn(1, 2)
        buildUi()
        renderSavedFlows()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun buildUi() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#020617"))
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#090F1D"))
            setPadding(d(10), d(8), d(10), d(8))
        }
        val btnBack = Button(this).apply {
            text = "← Back"; isAllCaps = false; textSize = 12f; setTextColor(Color.WHITE)
            background = bg("#1E293B", "#334155"); setPadding(d(10), 0, d(10), 0)
            setOnClickListener { finish() }
        }
        val ivMask = ImageView(this).apply {
            setImageResource(R.drawable.ic_hacker_mask)
            setPadding(d(8), 0, 0, 0)
        }
        val tvTitle = TextView(this).apply {
            text = "Bot Setup"; textSize = 14f; setTextColor(Color.parseColor("#00FF9C"))
            setTypeface(null, Typeface.BOLD); setPadding(d(6), 0, d(6), 0); isSingleLine = true
        }
        btnTgSwitch = Button(this).apply {
            text = "TG $activeTg"; isAllCaps = false; textSize = 11f; setTextColor(Color.parseColor("#38BDF8"))
            background = bg("#1E293B", "#38BDF8"); setPadding(d(8), 0, d(8), 0)
            setOnClickListener { activeTg = if (activeTg == 1) 2 else 1; text = "TG $activeTg" }
        }
        val btnReset = Button(this).apply {
            text = "Reset"; isAllCaps = false; textSize = 11f; setTextColor(Color.WHITE)
            background = bg("#991B1B", "#DC2626"); setPadding(d(8), 0, d(8), 0)
            setOnClickListener {
                BotFlowStore.resetDefaults()
                renderSavedFlows()
                Toast.makeText(this@BotFlowActivity, "Default buttons restored!", Toast.LENGTH_SHORT).show()
            }
        }
        header.addView(btnBack, LinearLayout.LayoutParams(-2, d(34)))
        header.addView(ivMask, LinearLayout.LayoutParams(d(32), d(28)))
        header.addView(tvTitle, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(btnTgSwitch, LinearLayout.LayoutParams(-2, d(32)).apply { marginEnd = d(6) })
        header.addView(btnReset, LinearLayout.LayoutParams(-2, d(32)))
        root.addView(header)
        HackerFx.pulseGlow(ivMask, 0.78f, 1.08f, 1500L)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(12), d(10), d(12), d(24))
        }

        fun secTitle(t: String, clr: String = "#38BDF8") = TextView(this).apply {
            text = t; textSize = 13f; setTextColor(Color.parseColor(clr))
            setTypeface(null, Typeface.BOLD); setPadding(0, d(4), 0, d(6))
        }

        fun mkInput(hint: String) = EditText(this).apply {
            this.hint = hint; textSize = 12f; setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            background = bg("#090E1A", "#334155"); setPadding(d(10), 0, d(10), 0); isSingleLine = true
        }

        // Card 1: Live Button Scanner
        val scanCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg("#0B1221", "#1E293B", 12f)
            setPadding(d(12), d(12), d(12), d(12))
        }
        scanCard.addView(secTitle("🔍 Live Bot Button Scanner", "#00FF9C"))
        scanCard.addView(TextView(this).apply {
            text = "বটের সামনে থাকা বাটনগুলো দেখে +Email / +Code / +Btn চাপুন অথবা ▶ চেপে পরের পেজ আনুন।"
            textSize = 11f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, 0, 0, d(8))
        })

        btnScan = Button(this).apply {
            text = "🔍 বটের বাটন দেখুন (Scan Live)"; isAllCaps = false; textSize = 12.5f
            setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
            background = bg("#2563EB", "#38BDF8")
            setOnClickListener { performScan() }
        }
        scanCard.addView(btnScan, LinearLayout.LayoutParams(-1, d(40)).apply { bottomMargin = d(8) })

        tvBotMsg = TextView(this).apply {
            text = "বটের সর্বশেষ মেসেজ এখানে দেখাবে..."
            textSize = 11f; setTextColor(Color.parseColor("#A7F3D0"))
            background = bg("#050811", "#1E293B"); setPadding(d(10), d(8), d(10), d(8))
        }
        scanCard.addView(tvBotMsg, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) })

        liveButtonsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scanCard.addView(liveButtonsBox)
        body.addView(scanCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) })

        // Card 2: + Add Custom Button
        val customCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg("#0B1221", "#00FF9C", 12f)
            setPadding(d(12), d(12), d(12), d(12))
        }
        customCard.addView(secTitle("➕ Add Custom Button (নতুন বাটন বানান)", "#00FF9C"))
        customButtonsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        customCard.addView(customButtonsBox)

        etCustomName = mkInput("বাটনের নাম দিন (যেমন: 💰 Balance বা 🔄 Refresh)")
        customCard.addView(etCustomName, LinearLayout.LayoutParams(-1, d(38)).apply { topMargin = d(6); bottomMargin = d(6) })

        etCustomSteps = mkInput("বটের বাটনগুলো কমা দিয়ে লিখুন (যেমন: Tasks, 0.0350)")
        customCard.addView(etCustomSteps, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(6) })

        cbCustomReadsCode = CheckBox(this).apply {
            text = "এই বাটনে চাপ দিলে ৬ ডিজিটের কোড আসবে ও অটো কপি হবে"
            textSize = 11f; setTextColor(Color.parseColor("#CBD5E1"))
        }
        customCard.addView(cbCustomReadsCode, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) })

        val btnAddCustom = Button(this).apply {
            text = "➕ Add Button to Home & Bubble"; isAllCaps = false; textSize = 12f
            setTextColor(Color.parseColor("#020617")); setTypeface(null, Typeface.BOLD)
            background = bg("#00FF9C", "#34D399")
            setOnClickListener {
                val nm = etCustomName.text.toString().trim()
                val st = etCustomSteps.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
                if (nm.isEmpty() || st.isEmpty()) {
                    Toast.makeText(this@BotFlowActivity, "বাটনের নাম এবং বটের বাটন লিখুন!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                BotFlowStore.addCustomButton(nm, st, cbCustomReadsCode.isChecked)
                etCustomName.setText(""); etCustomSteps.setText(""); cbCustomReadsCode.isChecked = false
                renderSavedFlows()
                Toast.makeText(this@BotFlowActivity, "✅ বাটন '$nm' যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
            }
        }
        customCard.addView(btnAddCustom, LinearLayout.LayoutParams(-1, d(40)))
        body.addView(customCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) })

        // Card 3: Get Email Flow
        val emailCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg("#0B1221", "#1E293B", 12f)
            setPadding(d(12), d(12), d(12), d(12))
        }
        emailCard.addView(secTitle("📧 Get Email বাটন সিকোয়েন্স", "#34D399"))
        emailStepsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        emailCard.addView(emailStepsBox)

        val addEmailRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, d(6), 0, 0) }
        etAddEmail = mkInput("যেমন: Tasks বা 0.0350 বা Start")
        val btnAddEmail = Button(this).apply {
            text = "+ Add"; isAllCaps = false; textSize = 11.5f; setTextColor(Color.WHITE)
            background = bg("#059669", "#10B981"); setPadding(0, 0, 0, 0)
            setOnClickListener {
                val txt = etAddEmail.text.toString().trim()
                if (txt.isNotEmpty()) {
                    BotFlowStore.emailSteps.add(txt); BotFlowStore.save()
                    etAddEmail.setText(""); renderSavedFlows()
                }
            }
        }
        addEmailRow.addView(etAddEmail, LinearLayout.LayoutParams(0, d(38), 1f).apply { marginEnd = d(6) })
        addEmailRow.addView(btnAddEmail, LinearLayout.LayoutParams(d(72), d(38)))
        emailCard.addView(addEmailRow)
        body.addView(emailCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) })

        // Card 4: Get Code Flow
        val codeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg("#0B1221", "#1E293B", 12f)
            setPadding(d(12), d(12), d(12), d(12))
        }
        codeCard.addView(secTitle("🔢 Get Code বাটন সিকোয়েন্স", "#60A5FA"))
        codeStepsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        codeCard.addView(codeStepsBox)

        val addCodeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, d(6), 0, 0) }
        etAddCode = mkInput("যেমন: Get Code")
        val btnAddCode = Button(this).apply {
            text = "+ Add"; isAllCaps = false; textSize = 11.5f; setTextColor(Color.WHITE)
            background = bg("#2563EB", "#3B82F6"); setPadding(0, 0, 0, 0)
            setOnClickListener {
                val txt = etAddCode.text.toString().trim()
                if (txt.isNotEmpty()) {
                    BotFlowStore.codeSteps.add(txt); BotFlowStore.save()
                    etAddCode.setText(""); renderSavedFlows()
                }
            }
        }
        addCodeRow.addView(etAddCode, LinearLayout.LayoutParams(0, d(38), 1f).apply { marginEnd = d(6) })
        addCodeRow.addView(btnAddCode, LinearLayout.LayoutParams(d(72), d(38)))
        codeCard.addView(addCodeRow)
        body.addView(codeCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) })

        // Card 5: Extra Code & Account Registered
        val extraCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = bg("#0B1221", "#1E293B", 12f)
            setPadding(d(12), d(12), d(12), d(12))
        }
        extraCard.addView(secTitle("🤖 Extra Email Code ও Confirm বাটন", "#FBBF24"))
        extraCard.addView(TextView(this).apply { text = "Extra Email Code বাটন:"; textSize = 11f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, d(2), 0, d(4)) })
        etExtraBtn = mkInput("Get extra 2FA code from email")
        extraCard.addView(etExtraBtn, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(8) })

        extraCard.addView(TextView(this).apply { text = "Cookie দেওয়ার পরের কনফার্ম বাটন:"; textSize = 11f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, d(2), 0, d(4)) })
        etRegBtn = mkInput("Account Registered")
        extraCard.addView(etRegBtn, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(8) })

        extraCard.addView(TextView(this).apply { text = "Cookie চাওয়ার মেসেজ শব্দ:"; textSize = 11f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, d(2), 0, d(4)) })
        etCookiePrompt = mkInput("send the account")
        extraCard.addView(etCookiePrompt, LinearLayout.LayoutParams(-1, d(38)).apply { bottomMargin = d(10) })

        val btnSaveTexts = Button(this).apply {
            text = "💾 Save Settings"; isAllCaps = false; textSize = 12.5f
            setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
            background = bg("#059669", "#10B981")
            setOnClickListener {
                val ex = etExtraBtn.text.toString().trim()
                if (ex.isNotEmpty()) {
                    BotFlowStore.extraEmailSteps.clear()
                    BotFlowStore.extraEmailSteps.add(ex)
                }
                val rg = etRegBtn.text.toString().trim()
                if (rg.isNotEmpty()) BotFlowStore.registeredStep = rg
                val cp = etCookiePrompt.text.toString().trim()
                if (cp.isNotEmpty()) BotFlowStore.cookiePromptKeyword = cp
                BotFlowStore.save()
                Toast.makeText(this@BotFlowActivity, "✅ Saved!", Toast.LENGTH_SHORT).show()
            }
        }
        extraCard.addView(btnSaveTexts, LinearLayout.LayoutParams(-1, d(40)))
        body.addView(extraCard)

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        HackerFx.applyPressAnimToButtons(root)
        HackerFx.entranceCascade(scanCard, customCard, emailCard, codeCard, extraCard, startDelayMs = 50L)
    }

    private fun performScan() {
        val s = TgManager.session(activeTg)
        if (s.stage != TgSession.AuthStage.READY) {
            Toast.makeText(this, "TG $activeTg কানেক্ট করা নেই! আগে TG Connect করুন।", Toast.LENGTH_SHORT).show()
            return
        }
        btnScan.text = "⏳ Scanning TG $activeTg..."
        btnScan.isEnabled = false
        scope.launch {
            try {
                val res = s.scanLiveButtons()
                tvBotMsg.text = res.latestText.take(280)
                renderLiveButtons(res.buttons)
            } catch (e: Exception) {
                tvBotMsg.text = "Scan Error: ${e.message}"
                liveButtonsBox.removeAllViews()
            } finally {
                btnScan.text = "🔍 বটের বাটন দেখুন (Scan Live)"
                btnScan.isEnabled = true
            }
        }
    }

    private fun renderLiveButtons(buttons: List<LiveBotButton>) {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()
        liveButtonsBox.removeAllViews()

        if (buttons.isEmpty()) {
            liveButtonsBox.addView(TextView(this).apply {
                text = "কোনো বাটন পাওয়া যায়নি।"
                textSize = 11.5f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, d(6), 0, d(6))
            })
            return
        }

        for (b in buttons) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = bg("#090E1A", "#334155", 8f)
                setPadding(d(8), d(8), d(8), d(8))
            }
            val tag = if (b.isReplyKeyboard) "[KB]" else "[Inline]"
            row.addView(TextView(this).apply {
                text = "$tag  ${b.text}"
                textSize = 12f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, d(6))
            })

            val btns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            fun miniBtn(lbl: String, fill: String, stroke: String, w: Float, onClick: () -> Unit): Button =
                Button(this).apply {
                    text = lbl; isAllCaps = false; textSize = 9.5f; setTextColor(Color.WHITE)
                    background = bg(fill, stroke, 7f); setPadding(0, 0, 0, 0)
                    layoutParams = LinearLayout.LayoutParams(0, d(30), w).apply { marginEnd = d(3) }
                    HackerFx.attachPressAnim(this)
                    setOnClickListener { onClick() }
                }

            btns.addView(miniBtn("▶ চাপুন", "#4F46E5", "#6366F1", 1f) {
                scope.launch {
                    btnScan.isEnabled = false
                    btnScan.text = "⏳ Pressing..."
                    try {
                        TgManager.session(activeTg).pressLiveButton(b)
                        delay(1300)
                        performScan()
                    } catch (e: Exception) {
                        Toast.makeText(this@BotFlowActivity, "Press err: ${e.message}", Toast.LENGTH_SHORT).show()
                        btnScan.isEnabled = true
                        btnScan.text = "🔍 বটের বাটন দেখুন (Scan Live)"
                    }
                }
            })
            btns.addView(miniBtn("+Email", "#059669", "#10B981", 0.85f) {
                BotFlowStore.emailSteps.add(b.text); BotFlowStore.save()
                renderSavedFlows()
                Toast.makeText(this, "Added to Get Email: ${b.text}", Toast.LENGTH_SHORT).show()
            })
            btns.addView(miniBtn("+Code", "#2563EB", "#3B82F6", 0.8f) {
                BotFlowStore.codeSteps.add(b.text); BotFlowStore.save()
                renderSavedFlows()
                Toast.makeText(this, "Added to Get Code: ${b.text}", Toast.LENGTH_SHORT).show()
            })
            btns.addView(miniBtn("+Btn", "#0D9488", "#14B8A6", 0.75f) {
                val cur = etCustomSteps.text.toString().trim()
                etCustomSteps.setText(if (cur.isEmpty()) b.text else "$cur, ${b.text}")
                if (etCustomName.text.isNullOrBlank()) {
                    val et = EditText(this).apply { setText(b.text); setTextColor(Color.BLACK) }
                    AlertDialog.Builder(this)
                        .setTitle("নতুন বাটনের নাম দিন")
                        .setView(et)
                        .setPositiveButton("Add") { _, _ ->
                            val nm = et.text.toString().trim().ifEmpty { b.text }
                            val st = etCustomSteps.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            BotFlowStore.addCustomButton(nm, st, false)
                            etCustomSteps.setText("")
                            renderSavedFlows()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            })
            btns.addView(miniBtn("Reg", "#7C3AED", "#8B5CF6", 0.65f) {
                BotFlowStore.registeredStep = b.text; BotFlowStore.save()
                renderSavedFlows()
                Toast.makeText(this, "Registered button set!", Toast.LENGTH_SHORT).show()
            }.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = 0 })

            row.addView(btns)
            HackerFx.popShow(row)
            liveButtonsBox.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) })
        }
    }

    private fun renderSavedFlows() {
        val dp = resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        fun populateList(box: LinearLayout, list: MutableList<String>) {
            box.removeAllViews()
            if (list.isEmpty()) {
                box.addView(TextView(this).apply { text = "(খালি)"; textSize = 11f; setTextColor(Color.parseColor("#64748B")) })
                return
            }
            list.forEachIndexed { idx, step ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                    background = bg("#090E1A", "#334155", 7f); setPadding(d(8), d(4), d(4), d(4))
                }
                row.addView(TextView(this).apply {
                    text = "${idx + 1}. $step"; textSize = 12f; setTextColor(Color.WHITE)
                }, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(Button(this).apply {
                    text = "✖"; textSize = 10f; setTextColor(Color.WHITE)
                    background = bg("#991B1B", "#DC2626", 6f); setPadding(0, 0, 0, 0)
                    HackerFx.attachPressAnim(this)
                    setOnClickListener { list.removeAt(idx); BotFlowStore.save(); renderSavedFlows() }
                }, LinearLayout.LayoutParams(d(32), d(28)))
                box.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(4) })
            }
        }

        customButtonsBox.removeAllViews()
        val customs = BotFlowStore.snapshotCustomButtons()
        if (customs.isEmpty()) {
            customButtonsBox.addView(TextView(this).apply { text = "এখনো কোনো কাস্টম বাটন যুক্ত করা হয়নি।"; textSize = 11f; setTextColor(Color.parseColor("#64748B")) })
        } else {
            customs.forEachIndexed { idx, cb ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                    background = bg("#090E1A", "#00FF9C", 7f); setPadding(d(8), d(6), d(4), d(6))
                }
                row.addView(TextView(this).apply {
                    text = "${cb.label}  →  [${cb.steps.joinToString(" → ")}]" + if (cb.readsCode) " (Code)" else ""
                    textSize = 11.5f; setTextColor(Color.parseColor("#A7F3D0"))
                }, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(Button(this).apply {
                    text = "✖"; textSize = 10f; setTextColor(Color.WHITE)
                    background = bg("#991B1B", "#DC2626", 6f); setPadding(0, 0, 0, 0)
                    HackerFx.attachPressAnim(this)
                    setOnClickListener { BotFlowStore.removeCustomButton(idx); renderSavedFlows() }
                }, LinearLayout.LayoutParams(d(32), d(28)))
                customButtonsBox.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(4) })
            }
        }

        populateList(emailStepsBox, BotFlowStore.emailSteps)
        populateList(codeStepsBox, BotFlowStore.codeSteps)
        etExtraBtn.setText(BotFlowStore.extraEmailSteps.firstOrNull() ?: "")
        etRegBtn.setText(BotFlowStore.registeredStep)
        etCookiePrompt.setText(BotFlowStore.cookiePromptKeyword)
    }
}
