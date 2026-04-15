// utils/generateToken.js — Helper to create JWT tokens
const jwt = require('jsonwebtoken');

/**
 * Generates a signed JWT token
 * @param {string} userId  - MongoDB user _id
 * @param {string} email   - User's email
 * @returns {string}       - Signed JWT string
 */
const generateToken = (userId, email) => {
    return jwt.sign(
        { userId, email },              // Payload stored inside the token
        process.env.JWT_SECRET,          // Secret key from .env
        { expiresIn: process.env.JWT_EXPIRES_IN } // e.g. "1h"
    );
};

module.exports = generateToken;
