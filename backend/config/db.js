// config/db.js — MongoDB connection using Mongoose
const mongoose = require('mongoose');

const connectDB = async () => {
    try {
        // Connect using the MONGO_URI from .env
        const conn = await mongoose.connect(process.env.MONGO_URI);
        console.log(`✅ MongoDB Connected: ${conn.connection.host}`);
    } catch (error) {
        console.error(`❌ MongoDB connection error: ${error.message}`);
        process.exit(1); // Exit process if DB connection fails
    }
};

module.exports = connectDB;
