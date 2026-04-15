// models/User.js — Mongoose schema for the User collection
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');

// Define the User schema — this maps to a MongoDB collection called "users"
const userSchema = new mongoose.Schema(
    {
        name: {
            type: String,
            required: [true, 'Name is required'],
            trim: true,
        },
        email: {
            type: String,
            required: [true, 'Email is required'],
            unique: true,           // Enforce unique email at DB level
            lowercase: true,        // Store email in lowercase
            trim: true,
        },
        password: {
            type: String,
            required: [true, 'Password is required'],
            minlength: [6, 'Password must be at least 6 characters'],
        },
        role: {
            type: String,
            enum: ['user', 'admin'],
            default: 'user',        // Default role is regular user
        },
    },
    {
        timestamps: true, // Automatically adds createdAt and updatedAt fields
    }
);

// ─── Pre-save Hook: Hash password before saving ───────────────────────────────
// This runs automatically every time a user document is saved
userSchema.pre('save', async function (next) {
    // Only re-hash if the password field was modified
    if (!this.isModified('password')) return next();

    // Generate a salt (random data) and hash the password
    const salt = await bcrypt.genSalt(10);
    this.password = await bcrypt.hash(this.password, salt);
    next();
});

// ─── Method: Compare given password with stored hash ─────────────────────────
userSchema.methods.matchPassword = async function (enteredPassword) {
    return await bcrypt.compare(enteredPassword, this.password);
};

module.exports = mongoose.model('User', userSchema);
