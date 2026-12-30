import ObjectiveC
import PostHog
import SwiftUI
import UIKit

/// Covers every field someone can type in, as Holmes' script for web pages does.
///
/// It looks at a field each time the field is laid out, which is before it is
/// drawn. SwiftUI's `TextField` and `TextEditor` are such fields too.
@MainActor
enum InputFields {
    /// What PostHog's recorder looks for in a view's accessibility identifier.
    static let covered = "ph-no-capture"

    static func cover() {
        markOnLayout(UITextField.self)
        markOnLayout(UITextView.self)
    }

    private static func markOnLayout(_ type: UIView.Type) {
        typealias Layout = @convention(c) (UIView, Selector) -> Void
        let selector = #selector(UIView.layoutSubviews)
        guard let method = class_getInstanceMethod(type, selector) else { return }
        // The class's own, or the one it inherits: added to it, not to UIView.
        let original = unsafeBitCast(method_getImplementation(method), to: Layout.self)
        let marking: @convention(block) (UIView) -> Void = { view in
            original(view, selector)
            MainActor.assumeIsolated {
                if isInput(view) { mark(view) }
            }
        }
        class_replaceMethod(
            type, selector, imp_implementationWithBlock(marking), method_getTypeEncoding(method)
        )
    }

    /// A text view can also only show text.
    static func isInput(_ view: UIView) -> Bool {
        view is UITextField || (view as? UITextView)?.isEditable == true
    }

    /// Cover the view by its accessibility identifier, which VoiceOver does not
    /// read. One the app set stays as it is, for its UI tests: then a `Cover`
    /// lies over the view.
    static func mark(_ view: UIView) {
        if view.accessibilityIdentifier == covered { return }
        if (view.accessibilityIdentifier ?? "").isEmpty {
            view.accessibilityIdentifier = covered
            return
        }
        let cover = view.subviews.first { $0 is Cover } ?? Cover(over: view)
        cover.frame = view.bounds  // A text view's move as it scrolls.
    }
}

/// An invisible view whose place PostHog covers, with what is under it. An
/// invisible view with the identifier would not do: of such a view PostHog can
/// cover only what the view itself draws.
final class Cover: UIView {
    private let region: UIViewController = UIHostingController(
        rootView: Color.clear.postHogMask().ignoresSafeArea()
    )

    init(over view: UIView) {
        super.init(frame: view.bounds)
        isUserInteractionEnabled = false
        accessibilityElementsHidden = true
        autoresizingMask = [.flexibleWidth, .flexibleHeight]
        region.view.frame = bounds
        region.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        region.view.backgroundColor = .clear
        addSubview(region.view)
        view.addSubview(self)
    }

    @available(*, unavailable)
    required init?(coder _: NSCoder) { nil }
}
