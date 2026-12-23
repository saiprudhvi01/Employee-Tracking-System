import SwiftUI

@main
struct EmployeeTrackerApp: App {
    @StateObject private var tracker = TrackerModel()

    var body: some Scene {
        WindowGroup {
            ContentView(tracker: tracker)
        }
    }
}
