package com.example.yink.amadeus;

import android.app.Activity;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class AlarmReceiver extends BroadcastReceiver {

    private final String TAG = "AlarmReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {

        Log.d(TAG, "Broadcast received!");

        int[] ringtones = {
                R.raw.ringtone_gate_of_steiner, R.raw.ringtone_village,
                R.raw.ringtone_beginning_of_fight, R.raw.ringtone_easygoingness,
                R.raw.ringtone_reunion, R.raw.ringtone_precaution,
                R.raw.ringtone_over_the_sky
        };

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        int index = Integer.parseInt(settings.getString("ringtone", "0"));

        Log.d(TAG, "Starting alarm...");

        Alarm.start(context, ringtones[index]);

        showIncomingCall(context);
        setResultCode(Activity.RESULT_OK);
    }

    /**
     * Shows the "incoming call" notification. On modern Android, activities cannot be started
     * from the background, so a full-screen intent is used to bring up LaunchActivity.
     */
    private void showIncomingCall(Context context) {
        Alarm.createNotificationChannels(context);

        Intent launch = new Intent(context, LaunchActivity.class);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, launch,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String msg = context.getString(R.string.incoming_call);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Alarm.ALARM_CHANNEL_ID)
                .setContentTitle(context.getString(R.string.app_name))
                .setSmallIcon(R.drawable.incoming_call)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                .setContentText(msg)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(contentIntent)
                .setFullScreenIntent(contentIntent, true);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(Alarm.ALARM_NOTIFICATION_ID, builder.build());

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // Background activity starts are still allowed on older versions.
            context.startActivity(launch);
        }
    }

}