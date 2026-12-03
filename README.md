# AgriCycle – Smart Agriculture Crops and Waste Trading Platform

AgriCycle is a full-stack digital marketplace connecting **Farmers**, **Agricultural Industries**, **Logistics Providers**, and **Admins** for crop trading and agricultural waste recycling, powered by **Spring Boot**, **MySQL**, **Leaflet.js GIS**, **STOMP WebSockets**, and **Spring AI (Google Gemini)**.

---

## Tech Stack
- **Backend:** Java 17, Spring Boot 3.4.1, Spring Web, Spring Data JPA, Spring Security (JWT + BCrypt), Spring WebSocket (STOMP), Spring AI 1.1.2 (`spring-ai-starter-model-google-genai`)
- **Database:** MySQL (`agricyle_db`)
- **Frontend:** HTML5, CSS3, Vanilla ES6 JavaScript, Leaflet.js + OpenStreetMap, SockJS + STOMP.js, Font Awesome
- **Messaging:** WhatsApp click-to-chat links from order and delivery contacts (`wa.me`; no API key required)

---

## Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+ running on `localhost:3306` (`root` / `root123`)
- Google Gemini API Key (from Google AI Studio)

---

## Setup & Run Instructions

1. **Set Gemini API Key** (optional; fallback DB-backed AI responses work even without a key):
   ```powershell
   $env:GEMINI_API_KEY="<your-gemini-api-key>"
   ```

2. **Database Configuration** (`src/main/resources/application.properties`):
   - Database `agricyle_db` is auto-created (`createDatabaseIfNotExist=true`).
   - Credentials: `root` / `root123`.
   - On first startup, `DataInitializer` automatically seeds:
     - 6 Crop Categories (`Rice`, `Sugarcane`, `Wheat`, `Coconut`, `Groundnut`, `Maize`)
     - 6 Waste Categories (`Sugarcane Bagasse`, `Rice Husk`, `Wheat Straw`, `Coconut Husk`, `Groundnut Shells`, `Wheat Husk`)
     - 1 Admin, 10 Farmers, 5 Industries, 5 Logistics Providers, 10 Trucks, 20 Crop Listings, 20 Waste Listings across Tamil Nadu.
     - A sample in-transit rice delivery assigned to the first logistics provider, so its fleet, delivery list, and order details are populated. On existing databases, this is added only when no orders or delivery assignments exist.
     - Three completed sample trades with matching order IDs and completed transaction references (`AGC-DEMO-2026-001` through `AGC-DEMO-2026-003`). These are added to existing databases when missing and are not duplicated on later startups.

3. **Build & Run**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access Application**:
   Open `http://localhost:8080` in your browser.

---

## Sample Credentials (Seeded)
| Role | Email | Password |
|---|---|---|
| Farmer | `ajith@farm.com` | `farmer123` |
| Industry | `ricemills@industry.com` | `industry123` |
| Logistics | `transport1@logistics.com` | `logistics123` |
| Admin | `admin@agricycle.com` | `admin123` |

---

## Key REST API Endpoints
- **Auth:** `POST /api/auth/register/farmer`, `POST /api/auth/register/industry`, `POST /api/auth/register/logistics`, `POST /api/auth/login`, `GET /api/auth/profile`
- **Crops:** `GET/POST /api/crops`, `GET /api/crops/nearby`, `GET /api/crops/search`, `GET /api/crops/my`
- **Waste:** `GET/POST /api/waste`, `GET /api/waste/nearby`, `GET /api/waste/search`, `GET /api/waste/my`
- **Trading:** `POST /api/purchase-requests`, `GET /api/purchase-requests/my`, `GET /api/purchase-requests/received`, `PUT /api/purchase-requests/{id}/accept`, `PUT /api/purchase-requests/{id}/reject`
- **Orders:** `GET /api/orders`, `PUT /api/orders/{id}/confirm-delivery`, `PUT /api/orders/{id}/cancel`, `GET /api/transactions`
- **Logistics:** `POST /api/trucks`, `GET /api/trucks`, `POST /api/logistics/assign`, `PUT /api/logistics/{id}/status`
- **GIS Map:** `GET /api/map/farmers`, `GET /api/map/industries`, `GET /api/map/crops`, `GET /api/map/waste`, `GET /api/map/nearby`
- **AI:** `POST /api/ai/chat`, `POST /api/ai/recommendations`, `POST /api/ai/smart-match`
