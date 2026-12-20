
package com.example.simplenotes;

import android.Manifest;
import android.app.Notification;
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

public class StudyAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String subject = intent.getStringExtra("subject");

        if (subject == null) {
            subject = "Java";
        }

        String channelId = "study_alarm_sound_v2";

        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE);

        if (manager == null) return;

        Uri alarmSound =
                RingtoneManager.getDefaultUri(
                        RingtoneManager.TYPE_ALARM);

        NotificationChannel channel =
                new NotificationChannel(
                        channelId,
                        "Study Alarm Sound",
                        NotificationManager.IMPORTANCE_HIGH);

        AudioAttributes attributes =
                new AudioAttributes.Builder()
                        .setUsage(
                                AudioAttributes.USAGE_ALARM)
                        .setContentType(
                                AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();

        channel.setSound(alarmSound, attributes);
        channel.enableVibration(true);

        manager.createNotificationChannel(channel);

        Intent openApp = new Intent(
                context, MainActivity.class);

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        0,
                        openApp,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE);

        Notification notification =
                new Notification.Builder(context, channelId)
                        .setSmallIcon(
                                android.R.drawable.ic_lock_idle_alarm)
                        .setContentTitle("StudyLock - Study Time!")
                        .setContentText("Time to study " + subject)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)
                        .build();

        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        manager.notify(1001, notification);
    }
}
