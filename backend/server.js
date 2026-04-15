// server.js — Main entry point for the backend
// This file starts the Express server, connects to MongoDB, and sets up routes

const express = require('express');
const cors    = require('cors');
const dotenv  = require('dotenv');
const path    = require('path');
const connectDB      = require('./config/db');
const authRoutes     = require('./routes/authRoutes');
const medicineRoutes = require('./routes/medicineRoutes');

// Load environment variables from .env file
dotenv.config();

// Connect to MongoDB
connectDB();

// Create Express app
const app = express();

// --- Middleware -----------------------------------------------------------
// Allow requests from any origin (important for Android emulator communication)
app.use(cors());

// Parse incoming JSON request bodies
app.use(express.json());

// Serve uploaded files (images, PDFs) as static assets
// Android app can fetch them at: http://10.0.2.2:3000/uploads/<filename>
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// --- Routes --------------------------------------------------------------
app.use('/api/auth',      authRoutes);
app.use('/api/medicines', medicineRoutes);

// Upload route — POST /api/upload (multipart/form-data, field name = "file")
const upload         = require('./middleware/uploadMiddleware');
const { uploadFile } = require('./controllers/uploadController');
const { protect }    = require('./middleware/authMiddleware');
app.post('/api/upload', protect, upload.single('file'), uploadFile);

// Root health-check route
app.get('/', (req, res) => {
  res.json({ message: 'Medicine Reminder Backend is running!' });
});

// --- Start Server --------------------------------------------------------
const PORT = process.env.PORT || 3000;
app.listen(PORT, '0.0.0.0', () => {
  console.log(`✅ Server running on http://0.0.0.0:${PORT}`);
});
