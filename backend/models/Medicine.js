// models/Medicine.js — Mongoose schema for medicine reminders
// Each medicine belongs to a user and has a specific date + time

const mongoose = require('mongoose');

const medicineSchema = new mongoose.Schema(
  {
    userId: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'User',
      required: true,
    },
    name: {
      type: String,
      required: [true, 'Medicine name is required'],
      trim: true,
    },
    dosage: {
      type: String,
      default: '',
      trim: true,
    },
    // Stored as "YYYY-MM-DD" string for easy date-based filtering
    date: {
      type: String,
      required: [true, 'Date is required'],
      match: [/^\d{4}-\d{2}-\d{2}$/, 'Date must be in YYYY-MM-DD format'],
    },
    // Stored as "HH:MM" (24-hour) for display and grouping
    time: {
      type: String,
      required: [true, 'Time is required'],
      match: [/^\d{2}:\d{2}$/, 'Time must be in HH:MM format'],
    },
    // If true, the medicine repeats every day from its start date onwards
    repeatDaily: {
      type: Boolean,
      default: false,
    },
    // Optional URL of uploaded prescription/medicine image (set after file upload)
    imageUrl: {
      type: String,
      default: '',
    },
  },
  {
    timestamps: true, // adds createdAt and updatedAt automatically
  }
);

module.exports = mongoose.model('Medicine', medicineSchema);
