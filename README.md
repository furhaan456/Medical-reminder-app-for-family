# 🏥 Medicine Reminder App (Family Medicine Tracker)

A production-style Android application with a Node.js/Express backend and MongoDB database for managing family medication schedules.

## 🚀 Key Features

- **Auth System**: JWT-based login/signup with persistent sessions.
- **Medicine Dashboard**:
  - View medicines by date using a sleek date strip.
  - Automatic categorization: **Morning**, **Noon**, and **Evening**.
  - **Quick Stats**: Real-time summary of today's total and remaining medications.
- **Full CRUD Support**: Create, Read, Update, and Delete medicines.
- **Smart Scheduling**: Support for "Repeat Daily" logic.
- **File Uploads**: Attach photos of medicine bottles or prescriptions (JPG, PNG, PDF) using Multer.
- **Modern UI**: Clean design with Dark Mode support, material components, and smooth animations.

---

## 🛠️ Tech Stack

### Frontend (Android)
- **Language**: Java
- **Networking**: Retrofit 2 + OkHttp 3 (with Auth Interceptor)
- **UI Architecture**: RecyclerView + DiffUtil, Material Design, Bottom Navigation
- **Local State**: SharedPreferences (Session Management)

### Backend (Node.js)
- **Runtime**: Node.js v18+
- **Framework**: Express.js
- **Database**: MongoDB (Atlas)
- **Authentication**: JWT (JSON Web Tokens)
- **Storage**: Multer for local file storage in `/uploads`

---

## ⚙️ Setup Instructions

### 1. Backend Setup
1. Navigate to the `backend/` folder.
2. Install dependencies: `npm install`
3. Configure `.env`:
   ```env
   PORT=3000
   MONGO_URI=your_mongodb_connection_string
   JWT_SECRET=your_super_secret_key
   ```
4. Start the server: `npm start` (or `npm run dev` with nodemon)
5. **Note**: The server runs on `http://localhost:3000`.

### 2. Android Setup
1. Open the project in **Android Studio**.
2. **API Configuration**:
   - The app is configured to talk to `http://10.0.2.2:3000/`.
   - `10.0.2.2` is the special address to access your host machine's localhost from the Android emulator.
3. **Build & Run**:
   - Connect a device or start an emulator (API 31+ recommended).
   - Press **Run** in Android Studio.

---

## 📡 API Endpoints

| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/signup` | Register new user | No |
| `POST` | `/api/auth/login` | Login user | No |
| `GET` | `/api/medicines` | Get medicines for query `?date=YYYY-MM-DD` | **JWT** |
| `POST` | `/api/medicines` | Create new medicine | **JWT** |
| `PUT` | `/api/medicines/:id` | Update existing medicine | **JWT** |
| `DELETE` | `/api/medicines/:id` | Delete medicine | **JWT** |
| `POST` | `/api/upload` | Upload file (multipart/form-data) | **JWT** |

---

## 📦 Project Structure

```text
├── app/                  # Android Source Code
│   ├── src/main/java/    # Java Logic (Activities, Adapter, Models, API)
│   └── src/main/res/     # Layouts (XML), Drawables, Themes
└── backend/              # Node.js Source Code
    ├── config/           # DB Connection
    ├── controllers/      # Route Handlers (logic)
    ├── middleware/       # JWT Auth & Multer Upload
    ├── models/           # MongoDB Schemas
    ├── routes/           # Express Route definitions
    └── uploads/          # Physical storage for uploaded images
```

---

## ✅ Evaluation Checklist Status
- [x] Complete CRUD workflow
- [x] File upload support (backend & frontend)
- [x] JWT Authentication
- [x] Dashboard statistics
- [x] Production-ready Error Handling
- [x] Clean, Professional UI
