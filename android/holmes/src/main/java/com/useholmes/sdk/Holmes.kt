package com.useholmes.sdk

import android.content.Context
import android.content.pm.PackageManager
import com.posthog.PersonProfiles
import com.posthog.PostHog
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig
import com.posthog.android.replay.PostHogSessionReplayConfig

/**
 * Records the app's sessions for Holmes Monitoring.
 *
 * PostHog's SDK takes the pictures; this sets it up for Holmes and covers input
 * fields before a picture leaves the phone. PostHog records for one
 * client per app, so don't add Holmes to an app that uses PostHog itself.
 */
public object Holmes {
    private const val DEFAULT_HOST = "https://api.useholmes.com"
    private var started = false

    /**
     * Start recording. Call it once, from `Application.onCreate`.
     *
     * @param key the product's key, from Holmes > Monitoring (`hpk_…`).
     * @param host only for a Holmes that is not the usual one.
     */
    @JvmStatic
    @JvmOverloads
    public fun start(
        context: Context,
        key: String,
        host: String = DEFAULT_HOST,
    ): Unit =
        synchronized(this) {
            if (started) return
            // Before the recorder: its first picture has its fields covered.
            InputFields.cover()
            PostHogAndroid.setup(context, configOf(key, host, versionOf(context)))
            started = true
        }

    /**
     * Stop recording for this user, until [resume]: they withdrew consent. Kept
     * when the app restarts. Call it after [start]; before consent, don't start.
     */
    @JvmStatic
    public fun stop(): Unit = PostHog.optOut()

    /** Record again after [stop]. */
    @JvmStatic
    public fun resume(): Unit = PostHog.optIn()

    private fun versionOf(context: Context): String =
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        } catch (_: PackageManager.NameNotFoundException) {
            ""
        }

    /** Recordings only, with the app's version: everything else PostHog can collect is off. */
    internal fun configOf(
        key: String,
        host: String,
        version: String,
    ): PostHogAndroidConfig =
        PostHogAndroidConfig(
            projectToken = key,
            host = "${host.trimEnd('/')}/monitoring/app",
            captureApplicationLifecycleEvents = false,
            captureDeepLinks = false,
            captureScreenViews = false,
            capturePushNotificationSubscriptions = false,
            capturePushNotificationOpened = false,
            sessionReplayConfig =
                PostHogSessionReplayConfig(
                    // Holmes reads the screen's text; see [InputFields].
                    maskAllTextInputs = false,
                    maskAllImages = true,
                    // The app's log can hold anything.
                    captureLogcat = false,
                ),
        ).apply {
            sessionReplay = true
            surveys = false
            preloadFeatureFlags = false
            sendFeatureFlagEvent = false
            setDefaultPersonProperties = false
            personProfiles = PersonProfiles.NEVER
            // PostHog leaves it out of recordings.
            addBeforeSend { event -> event.apply { properties?.put("\$app_version", version) } }
        }
}
