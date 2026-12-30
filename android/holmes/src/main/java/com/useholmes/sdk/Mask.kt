package com.useholmes.sdk

import android.view.View
import androidx.compose.ui.Modifier
import com.posthog.android.replay.PostHogMaskModifier.postHogMask

/** Cover this element, and all in it, in Holmes' recordings. */
public fun Modifier.holmesMask(): Modifier = postHogMask()

/** Cover this view, and all in it, in Holmes' recordings. */
public fun View.holmesMask(): Unit = InputFields.mark(this)
