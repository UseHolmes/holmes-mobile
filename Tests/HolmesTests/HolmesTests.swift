@testable import Holmes
import UIKit
import XCTest

@MainActor
final class HolmesTests: XCTestCase {
    private func laidOut<View: UIView>(_ view: View) -> View {
        view.frame = CGRect(x: 0, y: 0, width: 200, height: 40)
        view.setNeedsLayout()
        view.layoutIfNeeded()
        return view
    }

    func testEveryFieldIsCoveredOnceLaidOutAndOtherTextIsNot() {
        InputFields.cover()
        let shown = UITextView()
        shown.isEditable = false
        XCTAssertEqual(laidOut(UITextField()).accessibilityIdentifier, InputFields.covered)
        XCTAssertEqual(laidOut(UITextView()).accessibilityIdentifier, InputFields.covered)
        XCTAssertNil(laidOut(shown).accessibilityIdentifier)
        XCTAssertNil(laidOut(UILabel()).accessibilityIdentifier)
    }

    func testAFieldWithTheAppsIdentifierKeepsItAndGetsOneCover() {
        let around = UIView()
        let email = UITextField(frame: CGRect(x: 0, y: 0, width: 200, height: 40))
        email.accessibilityIdentifier = "email"
        around.addSubview(email)
        email.holmesMask()
        email.holmesMask()
        XCTAssertEqual(email.accessibilityIdentifier, "email")
        XCTAssertNil(around.accessibilityIdentifier)
        XCTAssertEqual(email.subviews.filter { $0 is Cover }.map(\.frame), [email.bounds])
    }

    func testOnlyRecordingsAreSentToHolmes() {
        let config = Holmes.config(key: "hpk_key", host: "https://api.example.com/", version: "2.4.1")
        XCTAssertEqual(config.host.absoluteString, "https://api.example.com/monitoring/app")
        XCTAssertEqual(config.projectToken, "hpk_key")
        XCTAssertTrue(config.sessionReplay)
        XCTAssertFalse(config.sessionReplayConfig.maskAllTextInputs)
        XCTAssertTrue(config.sessionReplayConfig.maskAllImages)
        XCTAssertFalse(config.captureScreenViews)
    }
}
