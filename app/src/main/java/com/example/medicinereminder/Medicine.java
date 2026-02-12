package com.example.medicinereminder;

public class Medicine {
    private int id;
    private String name;
    private String dosage;
    private int hour;
    private int minute;
    private boolean enabled;
    private boolean isDaily;
    private boolean takenToday; // Helper field for UI

    public Medicine() {
    }

    public Medicine(int id, String name, String dosage, int hour, int minute, boolean enabled) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.hour = hour;
        this.minute = minute;
        this.enabled = enabled;
        this.isDaily = true; // Default to true for backward compatibility or new simple constructor
    }

    public Medicine(int id, String name, String dosage, int hour, int minute, boolean enabled, boolean isDaily) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.hour = hour;
        this.minute = minute;
        this.enabled = enabled;
        this.isDaily = isDaily;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isTakenToday() {
        return takenToday;
    }

    public void setTakenToday(boolean takenToday) {
        this.takenToday = takenToday;
    }

    public boolean isDaily() {
        return isDaily;
    }

    public void setDaily(boolean daily) {
        isDaily = daily;
    }
}
