# 🏛️ SmartCity v3 — Professional Civic Complaint Portal & Heatmap

A robust, professional, light-themed full-stack platform designed for modern citizen-to-government interaction. Citizens can report civic issues with precise GPS locations, interactive maps, and file uploads. Administrators can track, filter, upvote, and resolve complaints using a dynamic dashboard with real-time analytics, status logs, and immediate critical audio notifications.

---

## 🛠️ Technology Stack

### Frontend
* **Core:** React 18 (Vite, Javascript)
* **Styling:** Tailwind CSS (Plus Jakarta Sans typography, clean light-themed UI)
* **Maps & Geolocation:** Leaflet & React-Leaflet
* **Analytics:** Recharts
* **State & Network:** Axios, React Router Dom (v6)
* **Notifications:** React Hot Toast & Lucide Icons

### Backend
* **Core Framework:** Spring Boot 4.1.0 (Java 21)
* **Security:** Spring Security & JSON Web Tokens (JWT)
* **Database:** MongoDB (via Spring Data MongoDB)
* **Storage:** Cloudinary HTTP client (for secure media uploads)
* **Validation:** Spring Boot Starter Validation (Hibernate Validator)
* **Utilities:** Lombok

---

## ✨ Key Features & Enhancements

### 🛡️ Authentication & Authorization
* **Dual Roles:** Secure separation of Citizen and Admin workflows.
* **Admin Registration:** Dedicated `/admin-register` portal requiring a unique **Invite Code**, Department name, and Employee ID.
* **Secure Profile Management:** Update personal details (name, phone) and change passwords with full security controls.

### 🗺️ Precision Location & Geocoding
* **Live GPS Geolocation:** Click "Use Live GPS" to request browser location permissions for a high-accuracy coordinate fix.
* **Map Click Placement:** Interactively drop a pin anywhere on the Leaflet map to auto-fill address details.
* **Pincode Search:** Search for any 6-digit Indian PIN code to fly the map to the location and auto-fill city, district, and state details.
* **Nominatim Reverse Geocoding:** Auto-fills comprehensive address, city, state, pincode, and landmarks using OpenStreetMap.
* **Landmarks Field:** Free-text field (e.g., *"Near Apollo Hospital"*) for precise on-the-ground location.

### 🚨 Real-time Alerts & Monitoring
* **Critical Issue Beep Alert:** Play a distinct 3-tone audio alert immediately when a new Critical-priority complaint is detected.
* **Notification Bell:** Live bell notification dropdown with 30-second background polling to list new complaints.

### 📊 Admin Control Center & Workflow
* **Real Dashboard Analytics:** Visualizes today/weekly/monthly stats and the average resolution time fetched dynamically from MongoDB.
* **Dynamic Resolution Workflow:** Transition complaints through four statuses (*Pending*, *In Progress*, *Resolved*, *Rejected*) via a specialized status-modal.
* **Required Admin Comments:** Enforces mandatory comments for status changes to preserve action history.
* **User Management Tab:** Enables admins to manage citizens and administrators in separate tabs and toggle their active/inactive status.

### 🔒 Rigorous Data Validation
* **Email Validation:** Advanced regex validator with instant visual feedback.
* **Phone Validation:** Strict Indian mobile number validations (10-digits, starts with 6–9) handled on both client and server side.
* **Password Strength:** Real-time visual indicator verifying 8+ characters, uppercase, lowercase, and numeric components.

---

## 👥 Demo Credentials & Codes

Use these default credentials to test the features:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin 1** | `admin@smartcity.gov.in` | `Admin@123` |
| **Admin 2** | `priya.admin@smartcity.gov.in` | `Admin@123` |
| **Citizen 1** | `ravi@gmail.com` | `Citizen@123` |
| **Citizen 2** | `anitha@gmail.com` | `Citizen@123` |

🔑 **Admin Invite Code:** `ADMIN2024` (Required for `/admin-register`)

---

## 🔌 API Documentation

### Authentication Routes
```http
POST /api/auth/register          --> Register a new citizen
POST /api/auth/register-admin    --> Register a new admin (requires inviteCode)
POST /api/auth/login             --> Authenticate user & return JWT token
GET  /api/auth/me                --> Get current user's profile details
PUT  /api/auth/profile           --> Update name and phone number
PUT  /api/auth/change-password   --> Securely change account password
```

### Complaint Management
```http
GET  /api/complaints/heatmap     --> Public endpoint for Leaflet heatmap coordinates
GET  /api/complaints             --> Retrieve authenticated citizen's complaints
POST /api/complaints             --> Submit a new complaint (multipart/form-data with image)
GET  /api/complaints/:id         --> Fetch detailed information for a single complaint
DELETE /api/complaints/:id       --> Delete a specific complaint
POST /api/complaints/:id/upvote  --> Toggle upvote on a complaint
```

### Admin Operations
```http
GET  /api/admin/stats             --> Fetch dashboard metrics (counts, resolution times)
GET  /api/admin/alerts            --> Fetch all pending Critical/High-priority complaints
GET  /api/admin/complaints        --> Filtered/paginated search for all complaints
PUT  /api/admin/complaints/:id/status --> Update status & record required admin comment
GET  /api/admin/users?role=user   --> Fetch list of registered citizens
GET  /api/admin/users?role=admin  --> Fetch list of system administrators
PUT  /api/admin/users/:id/toggle  --> Activate/deactivate a user account
```

### Geocoding Utility
```http
GET  /api/geo/reverse?lat={lat}&lng={lng} --> Nominatim reverse geocode to address
GET  /api/geo/pincode?code={pincode}      --> Fetch coordinates from a 6-digit Indian PIN
```

---

## 🚀 Setup & Installation

### Prerequisites
* **Java Development Kit (JDK) 21**
* **Node.js 18.x** or higher & **npm**
* **MongoDB** instance (Local or Atlas)
* **Cloudinary Account** (For image upload support)

### 1. Backend Setup
1. Navigate to the backend directory:
   ```bash
   cd backend-sb
   ```
2. Configure application properties in [application.properties](file:///d:/Projects/Smartcity-HeatMap/backend-sb/src/main/resources/application.properties):
   ```properties
   spring.mongodb.uri=your_mongodb_connection_uri
   jwt.secret=your_super_secret_jwt_key_at_least_256_bits
   cloudinary.cloud-name=your_cloudinary_cloud_name
   cloudinary.api-key=your_cloudinary_api_key
   cloudinary.api-secret=your_cloudinary_api_secret
   ```
3. Run the backend server:
   * **Windows:**
     ```cmd
     .\mvnw.cmd spring-boot:run
     ```
   * **macOS/Linux:**
     ```bash
     chmod +x mvnw
     ./mvnw spring-boot:run
     ```

### 2. Frontend Setup
1. Navigate to the frontend directory:
   ```bash
   cd ../frontend
   ```
2. Install the node modules:
   ```bash
   npm install
   ```
3. Start the Vite development server:
   ```bash
   npm run dev
   ```
4. Access the web app in your browser at: **`http://localhost:5173`**

---

## 📦 Deployment Guide

### Backend Production Build
1. Build the production `.jar` file skipping tests:
   ```bash
   ./mvnw clean package -DskipTests
   ```
2. Start the packaged application:
   ```bash
   java -jar target/smartcity-0.0.1-SNAPSHOT.jar
   ```

### Frontend Production Build
1. Compile and optimize the React assets:
   ```bash
   npm run build
   ```
2. Upload the `dist/` directory to platforms like **Vercel**, **Netlify**, or **Render**.
3. For SPAs on Vercel, include the following `vercel.json` routing configuration:
   ```json
   {
     "rewrites": [
       { "source": "/(.*)", "destination": "/index.html" }
     ]
   }
   ```
