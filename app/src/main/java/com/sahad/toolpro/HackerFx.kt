package com.sahad.toolpro

import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VaultEntry(
    val time: String,
    val slot: Int,
    val user: String,
    val pass: String,
    val name: String,
    val key: String,
    val token: String,
    val cookie: String
)

object SessionVault {
    private const val PREF = "sahad_vault_prefs"
    private const val KEY_LIST = "vault_items"
    private var lastSignature = ""

    @Synchronized
    fun recordIfCompleted(ctx: Context, slotIdx: Int) {
        val s = ToolEngine.slot(slotIdx)
        if (!s.statusText.contains("COMPLETED")) return
        val user = s.savedUsername.trim().removePrefix("@").ifBlank { s.savedEmail }
        val token = SheetManager.extractAuthToken(s.extractedCookies)
        val sig = "$slotIdx|$user|${s.extractedKey}|$token"
        if (sig == lastSignature || (s.extractedKey.isBlank() && s.extractedCookies.isBlank())) return
        lastSignature = sig

        val appCtx = ctx.applicationContext
        val arr = loadJsonArray(appCtx)
        val now = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val obj = JSONObject().apply {
            put("time", now)
            put("slot", slotIdx + 1)
            put("user", user)
            put("pass", s.savedPassword)
            put("name", s.savedName)
            put("key", s.extractedKey)
            put("token", token)
            put("cookie", s.extractedCookies)
        }
        val next = JSONArray().apply { put(obj) }
        for (i in 0 until arr.length().coerceAtMost(19)) {
            next.put(arr.getJSONObject(i))
        }
        appCtx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY_LIST, next.toString()).apply()
    }

    @Synchronized
    fun list(ctx: Context): List<VaultEntry> {
        val arr = loadJsonArray(ctx.applicationContext)
        val out = ArrayList<VaultEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                VaultEntry(
                    time = o.optString("time"),
                    slot = o.optInt("slot", 1),
                    user = o.optString("user"),
                    pass = o.optString("pass"),
                    name = o.optString("name"),
                    key = o.optString("key"),
                    token = o.optString("token"),
                    cookie = o.optString("cookie")
                )
            )
        }
        return out
    }

    @Synchronized
    fun clear(ctx: Context) {
        lastSignature = ""
        ctx.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().remove(KEY_LIST).apply()
    }

    private fun loadJsonArray(ctx: Context): JSONArray {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_LIST, null) ?: return JSONArray()
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }
}

object HackerFx {

    @SuppressLint("ClickableViewAccessibility")
    fun attachPressAnim(v: View) {
        if (v.getTag(0x7F010001) == true) return
        v.setTag(0x7F010001, true)
        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    try { view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) } catch (_: Exception) {}
                    view.animate().cancel()
                    view.animate().scaleX(0.93f).scaleY(0.93f).alpha(0.84f).setDuration(65).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.animate().cancel()
                    view.animate().scaleX(1f).scaleY(1f).alpha(1f)
                        .setDuration(185).setInterpolator(OvershootInterpolator(2.1f)).start()
                }
            }
            false
        }
    }

    fun applyPressAnimToButtons(root: View?) {
        if (root == null) return
        if (root is Button) {
            attachPressAnim(root)
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                applyPressAnimToButtons(root.getChildAt(i))
            }
        }
    }

    fun styleProButton(
        btn: Button,
        startHex: String,
        endHex: String,
        strokeHex: String,
        radiusDp: Float = 10f,
        textHex: String = "#FFFFFF"
    ) {
        val dp = btn.resources.displayMetrics.density
        val pl = btn.paddingLeft; val pt = btn.paddingTop; val pr = btn.paddingRight; val pb = btn.paddingBottom
        val gd = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor(startHex), Color.parseColor(endHex))
        ).apply {
            cornerRadius = radiusDp * dp
            setStroke((1.1f * dp).toInt().coerceAtLeast(1), Color.parseColor(strokeHex))
        }
        btn.background = gd
        btn.setPadding(pl, pt, pr, pb)
        btn.setTextColor(Color.parseColor(textHex))
        btn.setTypeface(null, Typeface.BOLD)
        btn.elevation = 3f * dp
        btn.setTag(0x7F010003, true)
        attachPressAnim(btn)
    }

    fun upgradeLegacyButtons(root: View?) {
        if (root == null) return
        if (root is Button) {
            if (root.getTag(0x7F010003) == true) return
            val t = (root.text?.toString() ?: "").lowercase()
            when {
                t.contains("start") || t.contains("submit") || t.contains("paste") || t.contains("connect") || t.contains("gen") ->
                    styleProButton(root, "#2563EB", "#0284C7", "#38BDF8", 10f, "#FFFFFF")
                t.contains("email") || t.contains("save") || t.contains("cookie") || t.contains("sheet") ->
                    styleProButton(root, "#059669", "#0D9488", "#10B981", 10f, "#FFFFFF")
                t.contains("stop") || t.contains("2fa") || t.contains("key") ->
                    styleProButton(root, "#B45309", "#92400E", "#F59E0B", 10f, "#FEF3C7")
                t.contains("close") || t.contains("reset") || t.contains("clear") ->
                    styleProButton(root, "#7F1D1D", "#991B1B", "#EF4444", 10f, "#FEE2E2")
                else ->
                    styleProButton(root, "#111827", "#1E293B", "#334155", 10f, "#E2E8F0")
            }
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                upgradeLegacyButtons(root.getChildAt(i))
            }
        }
    }

    fun styleGlassSurface(v: View, fillA: String = "#0B1324", fillB: String = "#080E1C", strokeHex: String = "#1E293B", radiusDp: Float = 11f) {
        val dp = v.resources.displayMetrics.density
        val pl = v.paddingLeft; val pt = v.paddingTop; val pr = v.paddingRight; val pb = v.paddingBottom
        v.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor(fillA), Color.parseColor(fillB))
        ).apply {
            cornerRadius = radiusDp * dp
            setStroke((1.1f * dp).toInt().coerceAtLeast(1), Color.parseColor(strokeHex))
        }
        v.setPadding(pl, pt, pr, pb)
    }

    fun attachFocusGlow(et: EditText, fillHex: String = "#070D19", idleHex: String = "#273549", focusHex: String = "#00FF9C") {
        if (et.getTag(0x7F010002) == true) return
        et.setTag(0x7F010002, true)
        val dp = et.resources.displayMetrics.density
        val pl = et.paddingLeft; val pt = et.paddingTop; val pr = et.paddingRight; val pb = et.paddingBottom
        val gd = GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = 10f * dp
            setStroke((1.2f * dp).toInt().coerceAtLeast(1), Color.parseColor(idleHex))
        }
        et.background = gd
        et.setPadding(pl, pt, pr, pb)
        val cIdle = Color.parseColor(idleHex)
        val cFocus = Color.parseColor(focusHex)
        et.setOnFocusChangeListener { _, hasFocus ->
            ValueAnimator.ofObject(ArgbEvaluator(), if (hasFocus) cIdle else cFocus, if (hasFocus) cFocus else cIdle).apply {
                duration = 200L
                addUpdateListener { va ->
                    gd.setStroke(((if (hasFocus) 1.8f else 1.2f) * dp).toInt().coerceAtLeast(1), va.animatedValue as Int)
                }
                start()
            }
        }
    }

    fun applyFocusGlowToInputs(root: View?) {
        if (root == null) return
        if (root is EditText) {
            attachFocusGlow(root)
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                applyFocusGlowToInputs(root.getChildAt(i))
            }
        }
    }

    fun makeCircular(v: View) {
        v.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        v.clipToOutline = true
    }

    fun createNeonBar(ctx: Context, heightDp: Float = 2.5f): Pair<View, ValueAnimator> {
        val dp = ctx.resources.displayMetrics.density
        val bar = View(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (heightDp * dp).toInt().coerceAtLeast(2))
        }
        val palette = intArrayOf(
            Color.parseColor("#00FF9C"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F43F5E"),
            Color.parseColor("#00FF9C")
        )
        val gd = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(palette[0], palette[1]))
        bar.background = gd
        val eval = ArgbEvaluator()
        val anim = ValueAnimator.ofFloat(0f, (palette.size - 1).toFloat()).apply {
            duration = 3200L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { va ->
                val p = va.animatedValue as Float
                val i1 = p.toInt().coerceIn(0, palette.size - 2)
                val f = p - i1
                val c1 = eval.evaluate(f, palette[i1], palette[i1 + 1]) as Int
                val i2 = (i1 + 1).coerceIn(0, palette.size - 2)
                val c2 = eval.evaluate(f, palette[i2], palette[i2 + 1]) as Int
                gd.colors = intArrayOf(c1, c2)
            }
            start()
        }
        return bar to anim
    }

    fun pulseGlow(v: View, minAlpha: Float = 0.72f, maxScale: Float = 1.07f, durationMs: Long = 1400L): ObjectAnimator {
        val sx = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.96f, maxScale)
        val sy = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.96f, maxScale)
        val al = PropertyValuesHolder.ofFloat(View.ALPHA, minAlpha, 1.0f)
        return ObjectAnimator.ofPropertyValuesHolder(v, sx, sy, al).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    fun animateGradientText(tv: TextView): ValueAnimator {
        val colors = intArrayOf(
            Color.parseColor("#00FF9C"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F43F5E"),
            Color.parseColor("#00FF9C")
        )
        val matrix = Matrix()
        val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        tv.post {
            val w = tv.paint.measureText(tv.text.toString()).coerceAtLeast(180f)
            val shader = LinearGradient(0f, 0f, w * 2f, 0f, colors, null, Shader.TileMode.REPEAT)
            tv.paint.shader = shader
            anim.addUpdateListener { va ->
                val frac = va.animatedValue as Float
                matrix.setTranslate(frac * w * 2f, 0f)
                shader.setLocalMatrix(matrix)
                tv.invalidate()
            }
            anim.start()
        }
        return anim
    }

    fun animateBorderColor(
        v: View,
        fillHex: String,
        strokeA: String,
        strokeB: String,
        radiusDp: Float = 12f,
        strokeDp: Float = 1.6f,
        durationMs: Long = 2000L
    ): ValueAnimator {
        val dp = v.resources.displayMetrics.density
        val pl = v.paddingLeft; val pt = v.paddingTop; val pr = v.paddingRight; val pb = v.paddingBottom
        val gd = GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = radiusDp * dp
            setStroke((strokeDp * dp).toInt().coerceAtLeast(1), Color.parseColor(strokeA))
        }
        v.background = gd
        v.setPadding(pl, pt, pr, pb)
        val cA = Color.parseColor(strokeA)
        val cB = Color.parseColor(strokeB)
        return ValueAnimator.ofObject(ArgbEvaluator(), cA, cB).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { va ->
                gd.setStroke((strokeDp * dp).toInt().coerceAtLeast(1), va.animatedValue as Int)
            }
            start()
        }
    }

    fun animateNeonCycle(
        v: View,
        fillHex: String = "#0B1221",
        radiusDp: Float = 14f,
        strokeDp: Float = 1.8f,
        durationMs: Long = 3600L
    ): ValueAnimator {
        val dp = v.resources.displayMetrics.density
        val pl = v.paddingLeft; val pt = v.paddingTop; val pr = v.paddingRight; val pb = v.paddingBottom
        val palette = intArrayOf(
            Color.parseColor("#00FF9C"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F43F5E"),
            Color.parseColor("#00FF9C")
        )
        val gd = GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = radiusDp * dp
            setStroke((strokeDp * dp).toInt().coerceAtLeast(1), palette[0])
        }
        v.background = gd
        v.setPadding(pl, pt, pr, pb)
        val eval = ArgbEvaluator()
        return ValueAnimator.ofFloat(0f, (palette.size - 1).toFloat()).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { va ->
                val pos = va.animatedValue as Float
                val idx = pos.toInt().coerceIn(0, palette.size - 2)
                val frac = pos - idx
                val col = eval.evaluate(frac, palette[idx], palette[idx + 1]) as Int
                gd.setStroke((strokeDp * dp).toInt().coerceAtLeast(1), col)
            }
            start()
        }
    }

    fun entranceCascade(vararg views: View, startDelayMs: Long = 35L) {
        val dp = views.firstOrNull()?.resources?.displayMetrics?.density ?: 2.5f
        views.forEachIndexed { idx, v ->
            v.alpha = 0f
            v.translationY = 18f * dp
            v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(idx * startDelayMs)
                .setDuration(280L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    fun popShow(v: View) {
        v.alpha = 0f
        v.scaleX = 0.94f
        v.scaleY = 0.94f
        v.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(220L)
            .setInterpolator(OvershootInterpolator(1.35f))
            .start()
    }
}
