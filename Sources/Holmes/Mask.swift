import PostHog
import SwiftUI
import UIKit

public extension View {
    /// Cover this view, and all in it, in Holmes' recordings.
    func holmesMask() -> some View {
        postHogMask()
    }
}

public extension UIView {
    /// Cover this view, and all in it, in Holmes' recordings.
    func holmesMask() {
        InputFields.mark(self)
    }
}
