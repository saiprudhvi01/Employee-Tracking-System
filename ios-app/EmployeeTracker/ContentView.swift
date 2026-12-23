import SwiftUI

struct ContentView: View {
    @ObservedObject var tracker: TrackerModel
    @State private var employeeName = ""

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 22) {
                Text("Employee Location Sharing")
                    .font(.largeTitle.bold())
                    .fixedSize(horizontal: false, vertical: true)

                if tracker.isTracking {
                    activeTrackingView
                } else {
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Share your live location with your employer while tracking is active. Location access must be set to Always so updates continue when the app is in the background.")
                            .foregroundStyle(.secondary)
                        TextField("Employee name", text: $employeeName)
                            .textContentType(.name)
                            .textInputAutocapitalization(.words)
                            .autocorrectionDisabled()
                            .textFieldStyle(.roundedBorder)
                        Button {
                            tracker.startTracking(name: employeeName)
                        } label: {
                            Text("Save Name / Start Tracking")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.borderedProminent)
                        .disabled(tracker.isStarting)
                    }
                }

                if let message = tracker.message {
                    Text(message)
                        .font(.footnote)
                        .foregroundColor(tracker.messageIsError ? .red : .secondary)
                }
                Spacer(minLength: 0)
            }
            .padding(24)
            .navigationBarTitleDisplayMode(.inline)
        }
        .onAppear {
            if employeeName.isEmpty { employeeName = tracker.employeeName }
        }
    }

    private var activeTrackingView: some View {
        VStack(alignment: .leading, spacing: 18) {
            Label("Tracking Active", systemImage: "record.circle.fill")
                .font(.title3.bold())
                .foregroundStyle(.green)
            Text("Employee: \(tracker.employeeName)")
                .font(.headline)
            Text(tracker.locationSummary)
                .font(.body.monospacedDigit())
                .textSelection(.enabled)
            Button(role: .destructive) {
                tracker.stopTracking()
            } label: {
                Text("Stop Tracking")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
            .disabled(tracker.isStopping)
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(uiColor: .secondarySystemBackground), in: RoundedRectangle(cornerRadius: 16))
    }
}
