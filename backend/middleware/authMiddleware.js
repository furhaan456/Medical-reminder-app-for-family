// middleware/authMiddleware.js — Protect routes by verifying JWT
const jwt = require('jsonwebtoken');
const User = require('../models/User');

/**
 * authMiddleware: reads the Bearer token from the Authorization header,
 * verifies it, and attaches the user object to req.user.
 * If invalid or missing, responds with 401 Unauthorized.
 */
const protect = async (req, res, next) => {
    let token;

    // Check if Authorization header exists and starts with "Bearer"
    if (req.headers.authorization && req.headers.authorization.startsWith('Bearer')) {
        try {
            // Extract the token part: "Bearer <token>" → "<token>"
            token = req.headers.authorization.split(' ')[1];

            // Verify the token using the secret key
            const decoded = jwt.verify(token, process.env.JWT_SECRET);

            // Fetch the user from DB using the ID stored in the token
            // .select('-password') means: return all fields EXCEPT password
            req.user = await User.findById(decoded.userId).select('-password');

            if (!req.user) {
                return res.status(401).json({ message: 'User not found' });
            }

            // Token is valid — proceed to the next handler (the actual route)
            next();

        } catch (error) {
            // Token was tampered with or expired
            console.error('JWT Error:', error.message);
            return res.status(401).json({ message: 'Invalid or expired token' });
        }
    }

    if (!token) {
        return res.status(401).json({ message: 'No token provided. Access denied.' });
    }
};

module.exports = { protect };
