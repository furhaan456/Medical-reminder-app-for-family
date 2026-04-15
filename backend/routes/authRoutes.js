// routes/authRoutes.js — Defines all authentication API endpoints

const express = require('express');
const router = express.Router();

const { signup, login, getProfile } = require('../controllers/authController');
const { protect } = require('../middleware/authMiddleware');

// POST /api/auth/signup — Register a new user (Public)
router.post('/signup', signup);

// POST /api/auth/login — Login and receive JWT token (Public)
router.post('/login', login);

// GET /api/auth/profile — Get logged-in user profile (Protected)
// The 'protect' middleware runs first, verifies JWT, then getProfile runs
router.get('/profile', protect, getProfile);

module.exports = router;
