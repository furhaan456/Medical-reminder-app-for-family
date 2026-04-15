package com.example.medicinereminder;

/**
 * Medicine.java — Data model matching the MongoDB API response.
 *
 * Fields returned by GET /api/medicines:
 *  _id         → id  (MongoDB ObjectId as String)
 *  name        → name
 *  dosage      → dosage
 *  date        → date  (YYYY-MM-DD)
 *  time        → time  (HH:MM, 24-hour)
 *  repeatDaily → repeatDaily
 *
 * Helper methods getHour() / getMinute() parse the time string for grouping.
 */
public class Medicine {

    // Gson maps "_id" JSON field to this variable via @SerializedName in GsonBuilder
    // or we use a custom deserialiser; we annotate with SerializedName below.
    private String _id;   // MongoDB ObjectId
    private String id;    // fallback / duplicate
    private String name;
    private String dosage;
    private String date;        // "YYYY-MM-DD"
    private String time;        // "HH:MM" 24-hour
    private boolean repeatDaily;
    private String imageUrl;    // optional uploaded image URL

    public Medicine() {}

    // ── Getters ───────────────────────────────────────────────────────────────

    /** Returns the MongoDB _id (used for DELETE/PUT requests). */
    public String getId() {
        return (_id != null && !_id.isEmpty()) ? _id : id;
    }

    public String getName()        { return name;       }
    public String getDosage()      { return dosage;     }
    public String getDate()        { return date;       }
    public String getTime()        { return time;       }
    public boolean isRepeatDaily() { return repeatDaily; }
    public String getImageUrl()    { return imageUrl;   }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(String id)                    { this._id = id; this.id = id; }
    public void setName(String name)                { this.name = name; }
    public void setDosage(String dosage)            { this.dosage = dosage; }
    public void setDate(String date)                { this.date = date; }
    public void setTime(String time)                { this.time = time; }
    public void setRepeatDaily(boolean repeatDaily) { this.repeatDaily = repeatDaily; }
    public void setImageUrl(String imageUrl)        { this.imageUrl = imageUrl; }


    // ── Time helpers for Morning / Noon / Night grouping ──────────────────────

    /**
     * Parses the "HH:MM" time string and returns the hour (0–23).
     * Returns 0 if time is null or malformed.
     */
    public int getHour() {
        if (time == null || !time.contains(":")) return 0;
        try { return Integer.parseInt(time.split(":")[0]); }
        catch (NumberFormatException e) { return 0; }
    }

    /**
     * Parses the "HH:MM" time string and returns the minute (0–59).
     * Returns 0 if time is null or malformed.
     */
    public int getMinute() {
        if (time == null || !time.contains(":")) return 0;
        try { return Integer.parseInt(time.split(":")[1]); }
        catch (NumberFormatException e) { return 0; }
    }
}
