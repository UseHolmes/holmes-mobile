# Holmes for iOS and Android

Records your app's sessions for [Holmes](https://useholmes.com) Monitoring, which
shows where your users get stuck. It is a thin layer over PostHog's mobile SDKs:
it sends only recordings, to Holmes, and covers input fields before a picture
leaves the phone.

Your key (`hpk_…`) is in Holmes, under **Monitoring › Settings**. It can only send
recordings, so it may be in your app. The full guide is in the
[Holmes docs](https://useholmes.com/docs/monitoring#ios-and-android-apps).

## Android

For Android 8 and later. Add the repository to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://useholmes.github.io/holmes-mobile")
    }
}
```

Add the package to your app module's `build.gradle.kts`:

```kotlin
implementation("com.useholmes:sdk:0.1.0")
```

Start it when your app starts:

```kotlin
import com.useholmes.sdk.Holmes

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Holmes.start(this, key = "hpk_…")
    }
}
```

The package installs on Android 6 and 7 too, but records nothing there.

## iOS

For iOS 15 and later, built with Xcode 26 or later. In Xcode choose **File › Add
Package Dependencies**, enter `https://github.com/UseHolmes/holmes-mobile` and add
**Holmes** to your app. Start it when your app launches:

```swift
import Holmes

@main
struct MyApp: App {
    init() { Holmes.start(key: "hpk_…") }
}
```

## Personal data

**Watch a recording before you release.** Text is recorded as the screen shows it,
unless it is covered. Covering happens on the phone.

| | Covered by itself | Cover it yourself |
|---|---|---|
| Android views | Every `EditText`, images | `view.holmesMask()` |
| Jetpack Compose | Password fields, images | `Modifier.holmesMask()`, also on every other field |
| SwiftUI | Every field, photos | `.holmesMask()` |
| UIKit | Every field, photos | `view.holmesMask()` |

Cover names, addresses and other personal text. All inside a covered view is
covered too, and taps on it are not recorded.

**Consent.** If you ask for it, call `Holmes.start` once the user agrees.
`Holmes.stop()` stops recording for this user, also after a restart, until
`Holmes.resume()`.

## Not for every app

- Not for an app that uses PostHog itself: PostHog records for one client per app.
  Connect PostHog to Holmes instead.
- Not for React Native or Flutter.

## Try it

`android/sample` and `sample-ios` are a small checkout to record:

```
cd android && ./gradlew :sample:installDebug -PholmesKey=hpk_…
cd sample-ios && xcodegen   # then set HOLMES_KEY in the scheme and run
```

Questions: support@useholmes.com. MIT licence.
