// controllers/uploadController.js — Handles file upload requests
// Route: POST /api/upload
// Expects: multipart/form-data with field name "file"
// Returns: { url: "/uploads/filename.jpg" }
//
// The Android app calls this FIRST, gets the URL, then includes it
// in the medicine creation request body as imageUrl.

const uploadFile = (req, res) => {
  try {
    // Multer runs before this function and saves the file.
    // If no file was sent, req.file will be undefined.
    if (!req.file) {
      return res.status(400).json({ message: 'No file uploaded' });
    }

    // Build a relative URL path the client can use to fetch the image
    // e.g.  GET http://10.0.2.2:3000/uploads/1709999999-123456789.jpg
    const fileUrl = `/uploads/${req.file.filename}`;

    res.status(201).json({
      message: 'File uploaded successfully',
      url: fileUrl,
      filename: req.file.filename,
      size: req.file.size,
    });
  } catch (error) {
    console.error('uploadFile error:', error.message);
    res.status(500).json({ message: 'Server error during upload', error: error.message });
  }
};

module.exports = { uploadFile };
