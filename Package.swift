// swift-tools-version:6.2
import PackageDescription

let package = Package(
    name: "Holmes",
    platforms: [.iOS(.v15)],
    products: [.library(name: "Holmes", targets: ["Holmes"])],
    dependencies: [
        // One exact version, the one Holmes is tested with, and its recorder only:
        // no crash reporting and no surveys.
        .package(
            url: "https://github.com/PostHog/posthog-ios.git",
            exact: "4.8.0",
            traits: ["SessionReplay"]
        ),
    ],
    targets: [
        .target(
            name: "Holmes",
            dependencies: [.product(name: "PostHog", package: "posthog-ios")]
        ),
        .testTarget(
            name: "HolmesTests",
            dependencies: ["Holmes", .product(name: "PostHog", package: "posthog-ios")]
        ),
    ],
    swiftLanguageModes: [.v5]
)
