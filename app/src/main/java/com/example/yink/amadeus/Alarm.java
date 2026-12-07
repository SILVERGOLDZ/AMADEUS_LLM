package com.example.yink.amadeus;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.PowerManager;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.util.Log;

class Alarm {

    private static MediaPlayer m;
    private static SharedPreferences settings;
    private static Vibrator v;

    static final int ALARM_ID = 104859;
    static final int ALARM_NOTIFICATION_ID = 102434;
    static final String ALARM_CHANNEL_ID = "amadeus_alarm";
    static final String GENERAL_CHANNEL_ID = "amadeus_general";

    /** PendingIntent that fires {@link AlarmReceiver}; same identity everywhere so it can be cancelled. */
    static PendingIntent alarmPendingIntent(Context context) {
        Intent alarmIntent = new Intent(context, AlarmReceiver.class);
        return PendingIntent.getBroadcast(context, ALARM_ID, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Schedules the alarm, falling back to an inexact alarm if exact alarms are not permitted. */
    static void schedule(Context context, long triggerAtMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pendingIntent = alarmPendingIntent(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    /** Creates the notification channels used by the app (no-op before Android 8). */
    static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel alarm = new NotificationChannel(ALARM_CHANNEL_ID,
                context.getString(R.string.pref_alarm_settings), NotificationManager.IMPORTANCE_HIGH);
        alarm.setSound(null, null);
        nm.createNotificationChannel(alarm);
        nm.createNotificationChannel(new NotificationChannel(GENERAL_CHANNEL_ID,
                context.getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW));
    }

    private static final String TAG = "Alarm";
    private static boolean isPlaying = false;
    private static PowerManager.WakeLock sCpuWakeLock;

    static void start(Context context, int ringtone) {

        acquireCpuWakeLock(context);

        settings = PreferenceManager.getDefaultSharedPreferences(context);

        if (settings.getBoolean("vibrate", false)) {
            v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            long[] pattern = {500, 2000};
            v.vibrate(pattern, 0);
        }

        m = MediaPlayer.create(context, ringtone);

        m.setLooping(true);
        m.start();

        if (m.isPlaying()) {
            isPlaying = true;
        }

        Log.d(TAG, "Start");

    }

    static void cancel(Context context) {

        if (isPlaying) {
            settings = PreferenceManager.getDefaultSharedPreferences(context);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            final PendingIntent pendingIntent = alarmPendingIntent(context);
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            SharedPreferences.Editor editor = settings.edit();
            editor.putBoolean("alarm_toggle", false);
            editor.apply();
            m.release();
            notificationManager.cancel(ALARM_NOTIFICATION_ID);
            alarmManager.cancel(pendingIntent);
            releaseCpuLock();
            isPlaying = false;
            if (v != null) {
                v.cancel();
            }
            Log.d(TAG, "Cancel");
        }

    }

    static boolean isPlaying() {
        return isPlaying;
    }

    private static void acquireCpuWakeLock(Context context) {
        if (sCpuWakeLock != null) {
            return;
        }

        PowerManager pm =
                (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        sCpuWakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK |
                        PowerManager.ACQUIRE_CAUSES_WAKEUP |
                        PowerManager.ON_AFTER_RELEASE, "Amadeus:Alarm");
        sCpuWakeLock.acquire();
    }

    private static void releaseCpuLock() {
        if (sCpuWakeLock != null) {
            sCpuWakeLock.release();
            sCpuWakeLock = null;
        }
    }

}
