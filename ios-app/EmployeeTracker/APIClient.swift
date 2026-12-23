import Foundation
import CoreLocation

struct DeviceRegistrationRequest: Encodable {
    let device_id: String
    let full_name: String
}

struct TokenResponse: Decodable {
    let access_token: String
    let refresh_token: String
    let name: String
}

struct TrackingStartResponse: Decodable {
    let session_id: Int
    let status: String
}

struct TrackingStopResponse: Decodable {
    let status: String
}

struct LocationPointRequest: Encodable {
    let client_point_id: String
    let session_id: Int?
    let latitude: Double
    let longitude: Double
    let accuracy: Double
    let speed: Double?
    let bearing: Double?
    let altitude: Double?
    let battery_pct: Int? = nil
    let connectivity_status = "ONLINE"
    let permission_status = "GRANTED"
    let device_status = "TRACKING_ACTIVE"
    let recorded_at: String
}

@MainActor
final class APIClient {
    static let shared = APIClient()
    private let baseURL = URL(string: "https://employee-tracking-system-5pqs.onrender.com")!
    private let defaults = UserDefaults.standard
    private let session = URLSession.shared

    private init() {}

    func registerDevice(name: String) async throws -> String {
        let request = try await send("/api/device/register", body: DeviceRegistrationRequest(
            device_id: stableDeviceID(), full_name: name
        ), authenticated: false, responseType: TokenResponse.self)
        defaults.set(request.access_token, forKey: "ios_access_token")
        defaults.set(request.refresh_token, forKey: "ios_refresh_token")
        defaults.set(request.name, forKey: "ios_employee_name")
        return request.name
    }

    func startTracking() async throws -> Int {
        let response = try await send("/api/tracking/start", body: EmptyRequest(), responseType: TrackingStartResponse.self)
        return response.session_id
    }

    func stopTracking() async throws {
        let _: TrackingStopResponse = try await send("/api/tracking/stop?reason=SHIFT_END", body: EmptyRequest(), responseType: TrackingStopResponse.self)
    }

    func sendLocation(_ location: CLLocation, sessionID: Int?) async throws {
        let point = LocationPointRequest(
            client_point_id: UUID().uuidString,
            session_id: sessionID,
            latitude: location.coordinate.latitude,
            longitude: location.coordinate.longitude,
            accuracy: location.horizontalAccuracy,
            speed: location.speed >= 0 ? location.speed : nil,
            bearing: location.course >= 0 ? location.course : nil,
            altitude: location.altitude,
            recorded_at: ISO8601DateFormatter().string(from: location.timestamp)
        )
        let _: Acknowledgement = try await send("/api/location/update", body: point, responseType: Acknowledgement.self)
    }

    private func send<Body: Encodable, Response: Decodable>(
        _ path: String,
        body: Body,
        authenticated: Bool = true,
        responseType: Response.Type
    ) async throws -> Response {
        guard let url = URL(string: path, relativeTo: baseURL)?.absoluteURL else { throw TrackerError.invalidURL }
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        if authenticated, let token = defaults.string(forKey: "ios_access_token") {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        request.httpBody = try JSONEncoder().encode(body)
        let (data, response) = try await session.data(for: request)
        guard let http = response as? HTTPURLResponse else { throw TrackerError.invalidResponse }
        guard (200..<300).contains(http.statusCode) else {
            let detail = String(data: data, encoding: .utf8) ?? "HTTP \(http.statusCode)"
            throw TrackerError.server(detail)
        }
        return try JSONDecoder().decode(Response.self, from: data)
    }

    private func stableDeviceID() -> String {
        let key = "ios_device_id"
        if let existing = defaults.string(forKey: key) { return existing }
        let newID = UUID().uuidString
        defaults.set(newID, forKey: key)
        return newID
    }
}

private struct EmptyRequest: Encodable {}
private struct Acknowledgement: Decodable { let status: String; let ack_id: String }

enum TrackerError: LocalizedError {
    case invalidURL
    case invalidResponse
    case server(String)
    case locationPermission
    case locationAlwaysRequired

    var errorDescription: String? {
        switch self {
        case .invalidURL: return "The tracking server URL is invalid."
        case .invalidResponse: return "The tracking server returned an invalid response."
        case .server(let detail): return "Tracking server error: \(detail)"
        case .locationPermission: return "Allow location access to start tracking."
        case .locationAlwaysRequired: return "Set Location access to Always to keep tracking in the background."
        }
    }
}
