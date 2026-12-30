import Holmes
import SwiftUI

/// A checkout with personal data on it, to see what a recording shows.
@main
struct SampleApp: App {
    init() {
        let told = ProcessInfo.processInfo.environment
        if let key = told["HOLMES_KEY"] {
            Holmes.start(key: key, host: told["HOLMES_HOST"] ?? "https://api.useholmes.com")
        }
    }

    var body: some Scene {
        WindowGroup { NavigationStack { Cart() } }
    }
}

/// The fields are covered without being asked, also the one with an identifier.
struct Cart: View {
    @State private var email = "jane.doe@example.com"
    @State private var phone = "+1 555 0100"
    @State private var code = "SUMMER10"
    @State private var declined = false
    @State private var paid = false

    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            Text("Your cart").font(.largeTitle)
            Text("Linen shirt")
            TextField("Email", text: $email).keyboardType(.emailAddress)
            TextField("Phone", text: $phone).accessibilityIdentifier("phone")
            TextField("Code", text: $code)
            Text("Hello Jane Doe").holmesMask()
            Button("Place order") { declined = true }.buttonStyle(.borderedProminent)
            Spacer()
        }
        .padding(24)
        .alert("Payment failed", isPresented: $declined) {
            Button("Try again") { paid = true }
        } message: {
            Text("Your card was declined")
        }
        .navigationDestination(isPresented: $paid) { Thanks() }
    }
}

struct Thanks: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            Text("Thank you").font(.largeTitle)
            Text("Order confirmed")
            Text("Jane Doe, Main Street 1").holmesMask()
            Button("Stop recording") { Holmes.stop() }
            Button("Record again") { Holmes.resume() }
            Spacer()
        }
        .padding(24)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
