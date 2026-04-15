// controllers/medicineController.js — Handles medicine CRUD operations
// All routes are protected — req.user is set by authMiddleware

const Medicine = require('../models/Medicine');

// -----------------------------------------------------------------------------
// POST /api/medicines
// Add a new medicine for the logged-in user
// Body: { name, dosage, date, time, repeatDaily, imageUrl? }
// -----------------------------------------------------------------------------
const addMedicine = async (req, res) => {
  try {
    const { name, dosage, date, time, repeatDaily, imageUrl } = req.body;

    if (!name || !date || !time) {
      return res.status(400).json({ message: 'name, date, and time are required' });
    }

    if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) {
      return res.status(400).json({ message: 'date must be in YYYY-MM-DD format' });
    }

    if (!/^\d{2}:\d{2}$/.test(time)) {
      return res.status(400).json({ message: 'time must be in HH:MM format' });
    }

    const medicine = await Medicine.create({
      userId: req.user._id,
      name,
      dosage: dosage || '',
      date,
      time,
      repeatDaily: repeatDaily === true || repeatDaily === 'true',
      imageUrl: imageUrl || '',
    });

    res.status(201).json(medicine);
  } catch (error) {
    console.error('addMedicine error:', error.message);
    res.status(500).json({ message: 'Server error', error: error.message });
  }
};

// -----------------------------------------------------------------------------
// GET /api/medicines?date=YYYY-MM-DD
// Return medicines for the logged-in user on a given date.
// Includes medicines with repeatDaily=true if their start date <= requested date.
// -----------------------------------------------------------------------------
const getMedicines = async (req, res) => {
  try {
    const { date } = req.query;

    if (!date || !/^\d{4}-\d{2}-\d{2}$/.test(date)) {
      return res.status(400).json({ message: 'date query param must be in YYYY-MM-DD format' });
    }

    // Find medicines that either (a) match the exact date, or
    // (b) are set to repeat daily and started on or before requested date
    const medicines = await Medicine.find({
      userId: req.user._id,
      $or: [
        { date: date },
        { repeatDaily: true, date: { $lte: date } },
      ],
    }).sort({ time: 1 });

    res.json(medicines);
  } catch (error) {
    console.error('getMedicines error:', error.message);
    res.status(500).json({ message: 'Server error', error: error.message });
  }
};

// -----------------------------------------------------------------------------
// PUT /api/medicines/:id
// Update an existing medicine (only if it belongs to the logged-in user)
// Body: { name?, dosage?, time?, repeatDaily?, imageUrl? }
// Note: 'date' is intentionally NOT updatable (start date is fixed)
// -----------------------------------------------------------------------------
const updateMedicine = async (req, res) => {
  try {
    const medicine = await Medicine.findById(req.params.id);

    if (!medicine) {
      return res.status(404).json({ message: 'Medicine not found' });
    }

    if (medicine.userId.toString() !== req.user._id.toString()) {
      return res.status(403).json({ message: 'Not authorized to update this medicine' });
    }

    const { name, dosage, time, repeatDaily, imageUrl } = req.body;

    if (time && !/^\d{2}:\d{2}$/.test(time)) {
      return res.status(400).json({ message: 'time must be in HH:MM format' });
    }

    // Only update fields that were explicitly sent
    if (name        !== undefined) medicine.name        = name;
    if (dosage      !== undefined) medicine.dosage      = dosage;
    if (time        !== undefined) medicine.time        = time;
    if (repeatDaily !== undefined) medicine.repeatDaily = repeatDaily === true || repeatDaily === 'true';
    if (imageUrl    !== undefined) medicine.imageUrl    = imageUrl;

    const updated = await medicine.save();
    res.json(updated);
  } catch (error) {
    console.error('updateMedicine error:', error.message);
    res.status(500).json({ message: 'Server error', error: error.message });
  }
};

// -----------------------------------------------------------------------------
// DELETE /api/medicines/:id
// Delete a medicine (only if it belongs to the logged-in user)
// -----------------------------------------------------------------------------
const deleteMedicine = async (req, res) => {
  try {
    const medicine = await Medicine.findById(req.params.id);

    if (!medicine) {
      return res.status(404).json({ message: 'Medicine not found' });
    }

    if (medicine.userId.toString() !== req.user._id.toString()) {
      return res.status(403).json({ message: 'Not authorized to delete this medicine' });
    }

    await medicine.deleteOne();
    res.json({ message: 'Medicine deleted successfully' });
  } catch (error) {
    console.error('deleteMedicine error:', error.message);
    res.status(500).json({ message: 'Server error', error: error.message });
  }
};

module.exports = { addMedicine, getMedicines, updateMedicine, deleteMedicine };
