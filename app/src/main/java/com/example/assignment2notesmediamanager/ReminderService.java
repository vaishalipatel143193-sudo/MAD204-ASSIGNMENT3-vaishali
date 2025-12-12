package com.example.assignment2notesmediamanager;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class ReminderService extends Service {


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
// schedule notification after ~7 seconds
        new Handler(Looper.getMainLooper()).postDelayed(this::showNotification, 7000);
        return START_NOT_STICKY;
    }


    private void showNotification() {
        String channelId = "reminder_channel";
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel nc = new NotificationChannel(channelId, "Reminders", NotificationManager.IMPORTANCE_DEFAULT);
            nm.createNotificationChannel(nc);
        }


        Intent i = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE);


        Notification n = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Don't forget your notes!")
                .setContentText("Open the app to review or add new notes.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();


        nm.notify(1001, n);
    }


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}