import CoreLocation
import Combine
import Foundation

@MainActor
final class TrackerModel: ObservableObject {
    @Published private(set) var isTracking: Bool
    @Published private(set) var isStarting = false
    @Published private(set) var isStopping = false
    @Published private(set) var employeeName: String
    @Published private(set) var message: String?
    @Published private(set) var messageIsError = false
    @Published private(set) var locationSummary = "Waiting for first GPS fix…"

    private let locationTracker = LocationTracker()
    private let defaults = UserDefaults.standard
    private var pendingName: String?
    private var sessionID: Int?
    private var alwaysRequestIssued = false

    init() {
        isTracking = defaults.bool(forKey: "ios_tracking_active")
        employeeName = defaults.string(forKey: "ios_employee_name") ?? ""
        sessionID = defaults.object(forKey: "ios_session_id") as? Int
        if let timestamp = defaults.object(forKey: "ios_last_fix_time") as? Date {
            let formatter = DateFormatter()
            formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
            let latitude = defaults.double(forKey: "ios_last_latitude")
            let longitude = defaults.double(forKey: "ios_last_longitude")
            let accuracy = defaults.double(forKey: "ios_last_accuracy")
            locationSummary = "Last GPS fix: \(formatter.string(from: timestamp))\nAccuracy: ±\(Int(accuracy.rounded())) m\nLatitude: \(String(format: "%.6f", latitude))\nLongitude: \(String(format: "%.6f", longitude))"
        }
        locationTracker.onAuthorizationChange = { [weak self] status in self?.authorizationChanged(status) }
        locationTracker.onLocation = { [weak self] location in self?.received(location) }
        if isTracking && locationTracker.authorizationStatus == .authorizedAlways {
            locationTracker.start()
        }
    }

    func startTracking(name: String) {
        let cleanedName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanedName.isEmpty else { showError("Enter the employee name."); return }
        guard !isStarting else { return }
        pendingName = cleanedName
        isStarting = true
        alwaysRequestIssued = false
        message = nil
        switch locationTracker.authorizationStatus {
        case .notDetermined:
            locationTracker.requestWhenInUseAuthorization()
        case .authorizedWhenInUse:
            if alwaysRequestIssued {
                pendingName = nil
                isStarting = false
                showError(TrackerError.locationAlwaysRequired.localizedDescription)
            } else {
                alwaysRequestIssued = true
                locationTracker.requestAlwaysAuthorization()
            }
        case .authorizedAlways:
            Task { await registerAndStart(cleanedName) }
        case .denied, .restricted:
            isStarting = false
            pendingName = nil
            showError(TrackerError.locationPermission.localizedDescription)
        @unknown default:
            isStarting = false
            pendingName = nil
            showError(TrackerError.locationPermission.localizedDescription)
        }
    }

    func stopTracking() {
        guard !isStopping else { return }
        isStopping = true
        Task {
            do {
                try await APIClient.shared.stopTracking()
                locationTracker.stop()
                isTracking = false
                defaults.set(false, forKey: "ios_tracking_active")
                sessionID = nil
                defaults.removeObject(forKey: "ios_session_id")
                message = "Tracking stopped."
                messageIsError = false
            } catch {
                showError(error.localizedDescription)
            }
            isStopping = false
        }
    }

    private func authorizationChanged(_ status: CLAuthorizationStatus) {
        guard let name = pendingName else { return }
        switch status {
        case .authorizedWhenInUse:
            if alwaysRequestIssued {
                pendingName = nil
                isStarting = false
                showError(TrackerError.locationAlwaysRequired.localizedDescription)
            } else {
                alwaysRequestIssued = true
                locationTracker.requestAlwaysAuthorization()
            }
        case .authorizedAlways:
            Task { await registerAndStart(name) }
        case .denied, .restricted:
            pendingName = nil
            isStarting = false
            showError(TrackerError.locationPermission.localizedDescription)
        default:
            break
        }
    }

    private func registerAndStart(_ name: String) async {
        guard pendingName != nil else { return }
        do {
            let savedName = try await APIClient.shared.registerDevice(name: name)
            let newSessionID = try await APIClient.shared.startTracking()
            employeeName = savedName
            sessionID = newSessionID
            defaults.set(savedName, forKey: "ios_employee_name")
            defaults.set(newSessionID, forKey: "ios_session_id")
            defaults.set(true, forKey: "ios_tracking_active")
            isTracking = true
            isStarting = false
            pendingName = nil
            locationSummary = "Waiting for first GPS fix…"
            message = nil
            locationTracker.start()
        } catch {
            pendingName = nil
            isStarting = false
            showError(error.localizedDescription)
        }
    }

    private func received(_ location: CLLocation) {
        guard isTracking else { return }
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        let coordinate = location.coordinate
        locationSummary = "Last GPS fix: \(formatter.string(from: location.timestamp))\nAccuracy: ±\(Int(location.horizontalAccuracy.rounded())) m\nLatitude: \(String(format: "%.6f", coordinate.latitude))\nLongitude: \(String(format: "%.6f", coordinate.longitude))"
        defaults.set(location.timestamp, forKey: "ios_last_fix_time")
        defaults.set(coordinate.latitude, forKey: "ios_last_latitude")
        defaults.set(coordinate.longitude, forKey: "ios_last_longitude")
        defaults.set(location.horizontalAccuracy, forKey: "ios_last_accuracy")
        Task {
            do {
                try await APIClient.shared.sendLocation(location, sessionID: sessionID)
            } catch {
                showError("GPS fix received, but it could not reach the server: \(error.localizedDescription)")
            }
        }
    }

    private func showError(_ text: String) {
        message = text
        messageIsError = true
    }
}
