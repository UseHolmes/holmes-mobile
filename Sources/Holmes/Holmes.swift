import Foundation
import PostHog

/// Records the app's sessions for Holmes Monitoring.
///
/// PostHog's SDK takes the pictures; this sets it up for Holmes and covers input
/// fields before a picture leaves the phone. Don't add Holmes to an
/// app that uses PostHog itself: both would share one client.
@MainActor
public enum Holmes {
    private static var started = false

    /// Start recording. Call it once, when the app launches.
    ///
    /// - Parameters:
    ///   - key: the product's key, from Holmes > Monitoring (`hpk_…`).
    ///   - host: only for a Holmes that is not the usual one.
    public static func start(key: String, host: String = "https://api.useholmes.com") {
        guard !started else { return }
        started = true
        // Before the recorder: its first picture has its fields covered.
        InputFields.cover()
        PostHogSDK.shared.setup(config(key: key, host: host, version: version))
    }

    /// Stop recording for this user, until ``resume()``: they withdrew consent.
    /// Kept when the app restarts. Call it after ``start(key:host:)``; before
    /// consent, don't start. What was not sent yet can be dropped.
    public static func stop() {
        PostHogSDK.shared.optOut()
    }

    /// Record again after ``stop()``.
    public static func resume() {
        PostHogSDK.shared.optIn()
    }

    private static var version: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
    }

    /// Recordings only, with the app's version: everything else PostHog can
    /// collect is off.
    static func config(key: String, host: String, version: String) -> PostHogConfig {
        let base = host.hasSuffix("/") ? String(host.dropLast()) : host
        let config = PostHogConfig(projectToken: key, host: "\(base)/monitoring/app")
        config.captureApplicationLifecycleEvents = false
        config.captureScreenViews = false
        config.capturePushNotificationSubscriptions = false
        config.capturePushNotificationOpened = false
        config.preloadFeatureFlags = false
        config.sendFeatureFlagEvent = false
        config.setDefaultPersonProperties = false
        config.personProfiles = .never
        config.sessionReplay = true
        // Holmes reads the screen's text; see ``InputFields``.
        config.sessionReplayConfig.maskAllTextInputs = false
        config.sessionReplayConfig.maskAllImages = true
        // The app's log can hold anything.
        config.sessionReplayConfig.captureLogs = false
        // PostHog leaves it out of recordings.
        config.setBeforeSend { event in
            event.properties["$app_version"] = version
            return event
        }
        return config
    }
}
