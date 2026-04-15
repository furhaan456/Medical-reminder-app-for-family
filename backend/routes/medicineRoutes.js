// routes/medicineRoutes.js — Medicine API routes
// All routes are JWT-protected via the existing 'protect' middleware

const express = require('express');
const router  = express.Router();

const {
  addMedicine,
  getMedicines,
  deleteMedicine,
  updateMedicine,
} = require('../controllers/medicineController');

const { protect } = require('../middleware/authMiddleware');

// POST /api/medicines — Add a new medicine
router.post('/', protect, addMedicine);

// GET /api/medicines?date=YYYY-MM-DD — Get medicines for a specific date
router.get('/', protect, getMedicines);

// PUT /api/medicines/:id — Update a specific medicine by ID
router.put('/:id', protect, updateMedicine);

// DELETE /api/medicines/:id — Delete a specific medicine by ID
router.delete('/:id', protect, deleteMedicine);

module.exports = router;

