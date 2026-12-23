# Employee Live Location Tracking System

Production-ready employee live location tracking system designed for ~50 concurrent employees.

## Components
1. **Backend (`backend/`)** — FastAPI, PostgreSQL, SQLAlchemy, JWT auth, WebSockets (`/ws/admin/live`), rate limiting.
2. **Android App (`android-app/`)** — Kotlin, Material 3, Fused Location Provider, Foreground Service, Room offline queue.
3. **Admin Dashboard (`admin-dashboard/`)** — Responsive HTML/CSS/JS with Leaflet.js, OpenStreetMap, and live WebSocket updates.
4. **Deployment (`render.yaml`)** — Ready-to-deploy Render Blueprint.

## Quick Start (Backend)
```bash
cd backend
python -m venv .venv
source .venv/bin/activate  # On Windows: .venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env
uvicorn app.main:app --reload
```

## Android Build
Open `android-app/` in Android Studio, configure the backend API base URL in `BuildConfig` or network config, and build a signed release APK:
```bash
./gradlew assembleRelease
```

## Platform Limitations (Android OS)
Background location tracking via Foreground Service works when minimized, switching apps, or with the screen locked. It cannot be guaranteed after a user force-stops the app, shuts down the phone, revokes permissions, disables GPS, or triggers aggressive OEM battery restrictions.
"# Employee-Tracking-System" 
