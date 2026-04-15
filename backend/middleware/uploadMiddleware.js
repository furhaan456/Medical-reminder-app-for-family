// middleware/uploadMiddleware.js — Multer configuration for file uploads
// Supports JPG, PNG, PDF up to 5MB
// Files are saved to backend/uploads/ with a unique timestamp-based name

const multer = require('multer');
const path   = require('path');
const fs     = require('fs');

// ── Ensure uploads/ directory exists ──────────────────────────────────────────
const uploadDir = path.join(__dirname, '..', 'uploads');
if (!fs.existsSync(uploadDir)) {
  fs.mkdirSync(uploadDir, { recursive: true });
}

// ── Disk storage: save files with a unique name ────────────────────────────────
const storage = multer.diskStorage({
  // Where to save uploaded files
  destination: (req, file, cb) => {
    cb(null, uploadDir);
  },
  // Rename file: timestamp + original extension (avoids name collisions)
  filename: (req, file, cb) => {
    const ext      = path.extname(file.originalname).toLowerCase();
    const safeName = Date.now() + '-' + Math.round(Math.random() * 1e9) + ext;
    cb(null, safeName);
  },
});

// ── File type filter: only allow JPG, PNG, PDF ────────────────────────────────
const fileFilter = (req, file, cb) => {
  const allowedMimes = ['image/jpeg', 'image/png', 'application/pdf'];
  if (allowedMimes.includes(file.mimetype)) {
    cb(null, true);  // Accept the file
  } else {
    cb(new Error('Only JPG, PNG, and PDF files are allowed'), false);
  }
};

// ── Export configured multer instance ─────────────────────────────────────────
// multer({ storage, fileFilter, limits }) creates the upload middleware.
// Usage in routes: upload.single('file')  →  expects field name "file"
const upload = multer({
  storage,
  fileFilter,
  limits: {
    fileSize: 5 * 1024 * 1024, // 5 MB max
  },
});

module.exports = upload;
