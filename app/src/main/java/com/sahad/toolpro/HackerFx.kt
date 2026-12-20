package com.sahad.toolpro

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button

object HackerFx {

    @SuppressLint("ClickableViewAccessibility")
    fun attachPressAnim(v: View) {
        if (v.getTag(0x7F010001) == true) return
        v.setTag(0x7F010001, true)
        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    view.animate().cancel()
                    view.animate().scaleX(0.94f).scaleY(0.94f).alpha(0.85f).setDuration(75).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.animate().cancel()
                    view.animate().scaleX(1f).scaleY(1f).alpha(1f)
                        .setDuration(150).setInterpolator(OvershootInterpolator(2.0f)).start()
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
            .setInterpolator(OvershootInterpolator(1.3f))
            .start()
    }
}
