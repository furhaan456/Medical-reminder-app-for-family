package com.example.medicinereminder.models;

import com.google.gson.annotations.SerializedName;

/**
 * UploadResponse.java — Response body from POST /api/upload
 *
 * Example JSON:
 * {
 *   "message": "File uploaded successfully",
 *   "url":      "/uploads/1709999999-123456789.jpg",
 *   "filename": "1709999999-123456789.jpg",
 *   "size":     204800
 * }
 *
 * Usage: store response.getUrl() as the imageUrl on the Medicine object.
 */
public class UploadResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("url")
    private String url;

    @SerializedName("filename")
    private String filename;

    @SerializedName("size")
    private long size;

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getMessage()  { return message; }
    public String getUrl()      { return url; }
    public String getFilename() { return filename; }
    public long   getSize()     { return size; }
}
