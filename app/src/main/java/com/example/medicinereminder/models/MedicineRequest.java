package com.example.medicinereminder.models;

/**
 * MedicineRequest.java — Request body for POST /api/medicines
 *
 * Gson serializes this object to JSON automatically.
 *
 * Example JSON sent to backend:
 * {
 *   "name":        "Dolo",
 *   "dosage":      "1 tablet",
 *   "date":        "2026-03-12",
 *   "time":        "13:00",
 *   "repeatDaily": false
 * }
 */
public class MedicineRequest {
    private String name;
    private String dosage;
    private String date;        // "YYYY-MM-DD"
    private String time;        // "HH:MM" 24-hour
    private boolean repeatDaily;
    private String imageUrl;    // optional uploaded image URL

    public MedicineRequest(String name, String dosage, String date, String time, boolean repeatDaily, String imageUrl) {
        this.name        = name;
        this.dosage      = dosage;
        this.date        = date;
        this.time        = time;
        this.repeatDaily = repeatDaily;
        this.imageUrl    = imageUrl;
    }

    // Getters (needed by Gson)
    public String  getName()        { return name;        }
    public String  getDosage()      { return dosage;      }
    public String  getDate()        { return date;        }
    public String  getTime()        { return time;        }
    public boolean isRepeatDaily()  { return repeatDaily; }
    public String  getImageUrl()    { return imageUrl;    }
}

