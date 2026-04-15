// controllers/authController.js — Handles signup, login, and profile

const User = require('../models/User');
const generateToken = require('../utils/generateToken');

// ─────────────────────────────────────────────────────────────────────────────
// @route   POST /api/auth/signup
// @desc    Register a new user
// @access  Public
// ─────────────────────────────────────────────────────────────────────────────
const signup = async (req, res) => {
    const { name, email, password } = req.body;

    // --- Input Validation ---
    if (!name || !email || !password) {
        return res.status(400).json({ message: 'Please provide name, email, and password' });
    }

    if (password.length < 6) {
        return res.status(400).json({ message: 'Password must be at least 6 characters' });
    }

    try {
        // Check if email already exists in the database
        const existingUser = await User.findOne({ email });
        if (existingUser) {
            return res.status(400).json({ message: 'Email already registered. Please login.' });
        }

        // Create new user — password gets hashed automatically via pre-save hook in User.js
        const user = await User.create({ name, email, password });

        // Generate JWT token after successful signup
        const token = generateToken(user._id, user.email);

        // Return the token and user info (never return the password!)
        res.status(201).json({
            message: 'Signup successful',
            token,
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                role: user.role,
            },
        });

    } catch (error) {
        console.error('Signup error:', error.message);
        res.status(500).json({ message: 'Server error during signup' });
    }
};

// ─────────────────────────────────────────────────────────────────────────────
// @route   POST /api/auth/login
// @desc    Authenticate user and return JWT token
// @access  Public
// ─────────────────────────────────────────────────────────────────────────────
const login = async (req, res) => {
    const { email, password } = req.body;

    // --- Input Validation ---
    if (!email || !password) {
        return res.status(400).json({ message: 'Please provide email and password' });
    }

    try {
        // Find user by email (ensure we get the password field which is excluded by default)
        const user = await User.findOne({ email }).select('+password');

        if (!user) {
            return res.status(401).json({ message: 'Invalid email or password' });
        }

        // Compare entered password with hashed password in DB using bcrypt.compare()
        const isMatch = await user.matchPassword(password);
        if (!isMatch) {
            return res.status(401).json({ message: 'Invalid email or password' });
        }

        // Generate JWT token on successful login
        const token = generateToken(user._id, user.email);

        res.status(200).json({
            message: 'Login successful',
            token,
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                role: user.role,
            },
        });

    } catch (error) {
        console.error('Login error:', error.message);
        res.status(500).json({ message: 'Server error during login' });
    }
};

// ─────────────────────────────────────────────────────────────────────────────
// @route   GET /api/auth/profile
// @desc    Get the currently logged-in user's profile
// @access  Protected (requires valid JWT via authMiddleware)
// ─────────────────────────────────────────────────────────────────────────────
const getProfile = async (req, res) => {
    // req.user is populated by the authMiddleware after verifying the JWT
    const user = req.user;

    res.status(200).json({
        id: user._id,
        name: user.name,
        email: user.email,
        role: user.role,
        createdAt: user.createdAt,
    });
};

module.exports = { signup, login, getProfile };
