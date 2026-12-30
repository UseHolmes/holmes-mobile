package com.useholmes.sdk

import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.EditText
import curtains.Curtains
import curtains.OnRootViewAddedListener

/**
 * Covers every field someone can type in, as Holmes' script for web pages does.
 *
 * It looks when a window is laid out, which is before the window is drawn, so
 * before a picture is taken of a field that is new. Compose has no views to
 * look at: PostHog covers its passwords, and any other field there is covered
 * with `Modifier.holmesMask()`.
 */
internal object InputFields {
    /** What PostHog's recorder looks for in a view's tag. */
    internal const val COVERED = "ph-no-capture"

    fun cover() {
        Curtains.rootViews.forEach(::watch)
        Curtains.onRootViewsChangedListeners += OnRootViewAddedListener(::watch)
    }

    private fun watch(root: View) {
        markIn(root)
        root.viewTreeObserver.addOnGlobalLayoutListener(
            ViewTreeObserver.OnGlobalLayoutListener { markIn(root) },
        )
    }

    internal fun markIn(view: View) {
        if (view is EditText) mark(view)
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) markIn(view.getChildAt(index))
        }
    }

    /**
     * Cover the view by its tag. A tag the app set stays as it is: then the
     * nearest view around it without one is covered instead.
     */
    fun mark(view: View) {
        var at: View? = view
        while (at != null) {
            if (at.tag == COVERED) return
            if (at.tag == null) {
                at.tag = COVERED
                return
            }
            at = at.parent as? View
        }
    }
}
