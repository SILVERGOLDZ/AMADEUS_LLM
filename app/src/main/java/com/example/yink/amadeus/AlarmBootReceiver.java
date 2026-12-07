package com.example.yink.amadeus;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.content.BroadcastReceiver;
import android.util.Log;

public class AlarmBootReceiver extends BroadcastReceiver {

    final String TAG = "AlarmBootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);

        if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())
                && settings.getBoolean("alarm_toggle", false)) {
            Alarm.schedule(context, settings.getLong("alarm_time", 0));
            Log.d(TAG, "Alarm has been recovered");
        }

    }
}
