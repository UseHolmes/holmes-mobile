package com.useholmes.sdk

import android.app.Activity
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.posthog.PostHogEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HolmesTest {
    private val activity: Activity = Robolectric.buildActivity(Activity::class.java).setup().get()

    @Test
    fun `every field in the page is covered and what is beside them is not`() {
        val code = EditText(activity)
        val search = AutoCompleteTextView(activity)
        val label = TextView(activity)
        val form = LinearLayout(activity).apply { addView(code); addView(search) }
        InputFields.markIn(LinearLayout(activity).apply { addView(label); addView(form) })
        assertEquals(InputFields.COVERED, code.tag)
        assertEquals(InputFields.COVERED, search.tag)
        assertNull(label.tag)
        assertNull(form.tag)
    }

    @Test
    fun `an app's own tag stays and the view around it is covered`() {
        val email = EditText(activity).apply { tag = 7 }
        val around = LinearLayout(activity).apply { addView(email) }
        email.holmesMask()
        assertEquals(7, email.tag)
        assertEquals(InputFields.COVERED, around.tag)
    }

    @Test
    fun `only recordings are sent, to Holmes`() {
        val config = Holmes.configOf("hpk_key", "https://api.example.com/", "2.4.1")
        assertEquals("https://api.example.com/monitoring/app", config.host)
        assertEquals("hpk_key", config.projectToken)
        assertTrue(config.sessionReplay && config.sessionReplayConfig.maskAllImages)
        assertFalse(config.sessionReplayConfig.maskAllTextInputs || config.sessionReplayConfig.captureLogcat)
    }

    @Test
    fun `a recording says the app's version`() {
        val config = Holmes.configOf("hpk_key", "https://api.example.com", "2.4.1")
        val event = PostHogEvent("\$snapshot", "user", mutableMapOf("\$session_id" to "s"))
        val sent = config.beforeSendList.single().run(event)
        assertEquals("2.4.1", sent?.properties?.get("\$app_version"))
    }
}
