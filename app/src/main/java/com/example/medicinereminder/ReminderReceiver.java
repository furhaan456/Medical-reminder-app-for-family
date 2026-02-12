package com.example.medicinereminder;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.util.Calendar;
import java.util.List;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "medicine_reminder_channel";
    private static final String EXTRA_MEDICINE_NAME = "medicine_name";
    private static final String EXTRA_MEDICINE_ID = "medicine_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            rescheduleAllAlarms(context);
        } else if ("MARK_TAKEN".equals(action)) {
            // Handle "Mark as Taken" action from notification
            int medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1);
            if (medicineId != -1) {
                DatabaseHelper db = new DatabaseHelper(context);
                db.markTaken(medicineId);

                // Send broadcast to update MainActivity
                Intent updateIntent = new Intent("com.example.medicinereminder.MEDICINE_TAKEN");
                context.sendBroadcast(updateIntent);

                // Cancel the notification
                NotificationManagerCompat.from(context).cancel(medicineId);

                // Cancel snooze alarm
                cancelSnoozeAlarm(context, medicineId);

                // Reschedule for next day ONLY if daily
                Medicine medicine = db.getMedicine(medicineId);
                if (medicine != null && medicine.isDaily()) {
                    rescheduleMedicine(context, medicineId);
                }
            }
        } else if ("SNOOZE_ALARM".equals(action)) {
            // Handle snooze alarm (repeat notification)
            String medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME);
            int medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1);

            // Check if already taken today
            DatabaseHelper db = new DatabaseHelper(context);
            if (!db.isTakenToday(medicineId)) {
                // Show notification again
                showNotification(context, medicineName, medicineId);

                // Schedule next snooze (5 minutes)
                Medicine medicine = db.getMedicine(medicineId);
                if (medicine != null) {
                    scheduleSnoozeAlarm(context, medicine, 5);
                }
            }
        } else {
            // Regular alarm trigger
            String medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME);
            int medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1);
            showNotification(context, medicineName, medicineId);

            // Schedule first snooze (5 minutes)
            DatabaseHelper db = new DatabaseHelper(context);
            Medicine medicine = db.getMedicine(medicineId);
            if (medicine != null) {
                scheduleSnoozeAlarm(context, medicine, 5);
            }

            // Re-schedule for next day ONLY if daily
            if (medicine != null && medicine.isDaily()) {
                rescheduleMedicine(context, medicineId);
            }
        }
    }

    private void showNotification(Context context, String medicineName, int medicineId) {
        createNotificationChannel(context);

        // Full-screen intent for alarm-like behavior
        Intent fullScreenIntent = new Intent(context, MainActivity.class);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, medicineId,
                fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Regular tap intent
        Intent openAppIntent = new Intent(context, MainActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, medicineId + 5000, openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Create "Mark as Taken" action
        Intent markTakenIntent = new Intent(context, ReminderReceiver.class);
        markTakenIntent.setAction("MARK_TAKEN");
        markTakenIntent.putExtra(EXTRA_MEDICINE_ID, medicineId);
        PendingIntent markTakenPendingIntent = PendingIntent.getBroadcast(context, medicineId + 10000, markTakenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Get alarm sound URI
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmSound == null) {
            alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏰ Medicine Reminder")
                .setContentText("Time to take: " + medicineName)
                .setPriority(NotificationCompat.PRIORITY_MAX) // MAX priority for alarm
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true) // Full-screen for alarm
                .setAutoCancel(true)
                .setOngoing(false)
                .setVibrate(new long[] { 0, 1000, 500, 1000 }) // Longer vibration
                .setSound(alarmSound) // Use ALARM ringtone
                .setDefaults(NotificationCompat.DEFAULT_LIGHTS)
                .addAction(android.R.drawable.ic_menu_save, "Mark as Taken", markTakenPendingIntent);

        if (ActivityCompat.checkSelfPermission(context,
                android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(medicineId, builder.build());
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Medicine Reminders";
            String description = "Notifications for medicine reminder alarms";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[] { 0, 1000, 500, 1000 });

            // Use alarm sound
            Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmSound == null) {
                alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();

            channel.setSound(alarmSound, audioAttributes);
            channel.setBypassDnd(true); // Bypass Do Not Disturb
            channel.enableLights(true);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void rescheduleAllAlarms(Context context) {
        DatabaseHelper db = new DatabaseHelper(context);
        List<Medicine> medicines = db.getAllMedicines();
        for (Medicine m : medicines) {
            if (m.isEnabled()) {
                scheduleAlarm(context, m);
            }
        }
    }

    // Helper to reschedule a specific medicine for the next day/occurrence
    private void rescheduleMedicine(Context context, int medicineId) {
        DatabaseHelper db = new DatabaseHelper(context);
        Medicine m = db.getMedicine(medicineId);
        if (m != null && m.isEnabled()) {
            scheduleAlarm(context, m);
        }
    }

    public static void scheduleAlarm(Context context, Medicine medicine) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        intent.putExtra(EXTRA_MEDICINE_ID, medicine.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medicine.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, medicine.getHour());
        calendar.set(Calendar.MINUTE, medicine.getMinute());
        calendar.set(Calendar.SECOND, 0);

        // If time has passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                        pendingIntent);
            } else {
                // Fallback for when permission is not granted
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    public static void cancelAlarm(Context context, int medicineId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medicineId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }

    // Schedule snooze alarm to repeat notification after specified minutes
    public static void scheduleSnoozeAlarm(Context context, Medicine medicine, int delayMinutes) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction("SNOOZE_ALARM");
        intent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        intent.putExtra(EXTRA_MEDICINE_ID, medicine.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medicine.getId() + 20000, // Different request code for snooze
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long triggerTime = System.currentTimeMillis() + (delayMinutes * 60 * 1000);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    // Cancel snooze alarm when medicine is marked as taken
    public static void cancelSnoozeAlarm(Context context, int medicineId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction("SNOOZE_ALARM");
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medicineId + 20000, // Same request code as snooze
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }
}
