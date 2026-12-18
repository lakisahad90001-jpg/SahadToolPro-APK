package com.sahad.toolpro

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.ScrollView

class NoJumpScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ScrollView(context, attrs) {

    override fun requestChildFocus(child: View?, focused: View?) {
        // Freeze scroll: never auto-jump when child views gain focus or update text
    }

    override fun onRequestFocusInDescendants(direction: Int, previouslyFocusedRect: Rect?): Boolean {
        return false
    }
}
