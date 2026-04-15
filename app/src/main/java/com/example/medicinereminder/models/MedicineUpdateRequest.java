package com.example.medicinereminder.models;

import com.google.gson.annotations.SerializedName;

/**
 * MedicineUpdateRequest.java — Request body for PUT /api/medicines/{id}
 *
 * All fields are optional — only send the ones you want to change.
 * 'date' is intentionally excluded (start date is immutable after creation).
 */
public class MedicineUpdateRequest {

    @SerializedName("name")
    private String name;

    @SerializedName("dosage")
    private String dosage;

    @SerializedName("time")
    private String time;

    @SerializedName("repeatDaily")
    private Boolean repeatDaily;

    @SerializedName("imageUrl")
    private String imageUrl;

    // ── Constructors ──────────────────────────────────────────────────────────

    /** Full constructor — pass null for fields you don't want to update. */
    public MedicineUpdateRequest(String name, String dosage, String time,
                                  Boolean repeatDaily, String imageUrl) {
        this.name        = name;
        this.dosage      = dosage;
        this.time        = time;
        this.repeatDaily = repeatDaily;
        this.imageUrl    = imageUrl;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getName()        { return name; }
    public void setName(String v)  { this.name = v; }

    public String getDosage()       { return dosage; }
    public void setDosage(String v) { this.dosage = v; }

    public String getTime()        { return time; }
    public void setTime(String v)  { this.time = v; }

    public Boolean getRepeatDaily()         { return repeatDaily; }
    public void setRepeatDaily(Boolean v)   { this.repeatDaily = v; }

    public String getImageUrl()       { return imageUrl; }
    public void setImageUrl(String v) { this.imageUrl = v; }
}
