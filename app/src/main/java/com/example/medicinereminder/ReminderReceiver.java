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

import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;


import java.util.Calendar;
import java.util.Locale;

/**
 * ReminderReceiver — handles medicine reminder alarms and notifications.
 *
 * Updated for the MongoDB backend migration:
 *  - Medicine IDs are now Strings (_id from MongoDB).
 *  - hashCode() of the String ID is used as the int PendingIntent request code.
 *  - DatabaseHelper is no longer used; "mark as taken" now calls DELETE /api/medicines/{id}.
 *  - isRepeatDaily() replaces the old isDaily().
 */
public class ReminderReceiver extends BroadcastReceiver {

    // Bump version when changing sound/vibration config to bypass Android caching
    private static final String CHANNEL_ID         = "medicine_reminder_channel_v10";
    static final String EXTRA_MEDICINE_NAME = "medicine_name";
    static final String EXTRA_MEDICINE_ID   = "medicine_id";   // String MongoDB _id
    static final String EXTRA_MEDICINE_TIME = "medicine_time"; // "HH:MM"

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || 
            "android.intent.action.QUICKBOOT_POWERON".equals(action)) {
            // ✅ Reschedule all alarms on boot
            rescheduleAllAlarms(context);

        } else if ("SNOOZE_ALARM".equals(action)) {
            String medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME);
            String medicineId   = intent.getStringExtra(EXTRA_MEDICINE_ID);
            showNotification(context, medicineName, medicineId);

        } else {
            // Regular alarm trigger
            String medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME);
            String medicineId   = intent.getStringExtra(EXTRA_MEDICINE_ID);
            showNotification(context, medicineName, medicineId);
        }
    }

    private void rescheduleAllAlarms(Context context) {
        SessionManager sessionManager = new SessionManager(context);
        if (!sessionManager.isLoggedIn()) return;

        Calendar cal = Calendar.getInstance();
        String today = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));

        ApiService api = ApiClient.getClient(sessionManager, context).create(ApiService.class);
        api.getMedicines(today).enqueue(new retrofit2.Callback<java.util.List<Medicine>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<Medicine>> call, retrofit2.Response<java.util.List<Medicine>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Medicine m : response.body()) {
                        scheduleAlarm(context, m);
                    }
                }
            }
            @Override
            public void onFailure(retrofit2.Call<java.util.List<Medicine>> call, Throwable t) {}
        });
    }

    // ── Show notification ──────────────────────────────────────────────────────────

    private void showNotification(Context context, String medicineName, String medicineId) {
        createNotificationChannel(context);

        int notifId = idToInt(medicineId);

        Intent openAppIntent = new Intent(context, MainActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, notifId,
                openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏰ Medicine Reminder")
                .setContentText("Time to take: " + medicineName)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setVibrate(new long[]{0, 1000, 500, 1000, 500, 1000})
                .setLights(0xFF0000FF, 300, 1000)
                .setOngoing(false);

        if (ActivityCompat.checkSelfPermission(context,
                android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(notifId, builder.build());
        }
    }

    // ── Notification channel ───────────────────────────────────────────────────────

    private void createNotificationChannel(Context context) {
        CharSequence name = "Medicine Reminders";
        String description = "Notifications for medicine reminder alarms";
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(description);
        channel.enableVibration(true);
        channel.setVibrationPattern(new long[]{0, 1000, 500, 1000});

        Uri defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        if (defaultSound != null) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .build();
            channel.setSound(defaultSound, audioAttributes);
        }

        channel.setBypassDnd(true);
        channel.enableLights(true);

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(channel);
    }

    // ── Schedule / cancel alarms ───────────────────────────────────────────────────

    /**
     * Schedule a one-time exact alarm for a medicine.
     * Called from AddMedicineActivity after successfully saving to the backend.
     *
     * @param medicine Medicine with time "HH:MM" and repeatDaily flag.
     */
    public static void scheduleAlarm(Context context, Medicine medicine) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        String id   = medicine.getId();
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND); // ✅ High priority broadcast
        intent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        intent.putExtra(EXTRA_MEDICINE_ID,   id);
        intent.putExtra(EXTRA_MEDICINE_TIME, medicine.getTime());

        int reqCode = idToInt(id);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, reqCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // ✅ IMPORTANT: Parse the medicine date and time
        // date = "YYYY-MM-DD", time = "HH:MM"
        String dateStr = medicine.getDate();
        int hour = medicine.getHour();
        int min  = medicine.getMinute();

        Calendar calendar = Calendar.getInstance();
        if (dateStr != null && dateStr.contains("-")) {
            String[] parts = dateStr.split("-");
            calendar.set(Calendar.YEAR, Integer.parseInt(parts[0]));
            calendar.set(Calendar.MONTH, Integer.parseInt(parts[1]) - 1); // 0-indexed
            calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(parts[2]));
        }
        
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, min);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long triggerTime = calendar.getTimeInMillis();
        long now = System.currentTimeMillis();
        
        // If the date is strictly in the past, we need to handle repeat correctly
        if (triggerTime <= now) {
            if (medicine.isRepeatDaily()) {
                // If it repeats daily, advance to today's date
                Calendar todayCal = Calendar.getInstance();
                calendar.set(Calendar.YEAR, todayCal.get(Calendar.YEAR));
                calendar.set(Calendar.MONTH, todayCal.get(Calendar.MONTH));
                calendar.set(Calendar.DAY_OF_MONTH, todayCal.get(Calendar.DAY_OF_MONTH));
                
                // If it's *still* in the past after advancing to today, push to tomorrow
                if (calendar.getTimeInMillis() <= now) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
                }
                triggerTime = calendar.getTimeInMillis();
            } else {
                // Not repeating and time passed? Don't schedule.
                return;
            }
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    /** Cancel a scheduled alarm by medicine String ID. */
    public static void cancelAlarm(Context context, String medicineId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, idToInt(medicineId), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }

    /** Dismiss an active notification for a medicine. */
    public static void cancelNotification(Context context, String medicineId) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.cancel(idToInt(medicineId));
        }
    }

    /** Schedule a snooze alarm N minutes from now. */
    public static void scheduleSnoozeAlarm(Context context, Medicine medicine, int delayMinutes) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        String id = medicine.getId();
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction("SNOOZE_ALARM");
        intent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        intent.putExtra(EXTRA_MEDICINE_ID, id);

        int snoozeCode = idToInt(id) + 20000;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, snoozeCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long triggerTime = System.currentTimeMillis() + ((long) delayMinutes * 60 * 1000);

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

    /** Convert a String MongoDB ID to a stable int for use as PendingIntent request codes. */
    private static int idToInt(String id) {
        return (id != null) ? Math.abs(id.hashCode()) : 0;
    }
}
