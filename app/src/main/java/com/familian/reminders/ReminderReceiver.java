package com.familian.reminders;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "patient_followups";

    @Override public void onReceive(Context context, Intent intent) {
        String patientName = intent.getStringExtra("patientName");
        String patientGroup = intent.getStringExtra("patientGroup");
        String patientId = intent.getStringExtra("patientId");
        int index = intent.getIntExtra("index", 0);
        if (patientName == null || patientGroup == null) return;

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "یادآوری پیگیری بیمار", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("یادآوری‌های ثبت‌شده برای پیگیری بیماران");
            manager.createNotificationChannel(channel);
        }
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String body = "زمان پیگیری بیمار «" + patientName + "» از گروه «" + patientGroup + "» است.";
        long originalDueAt = intent.getLongExtra("originalDueAt", intent.getLongExtra("dueAt", System.currentTimeMillis()));
        long actualDueAt = intent.getLongExtra("dueAt", originalDueAt);
        if (IranHolidayCalendar.wasPostponed(originalDueAt, actualDueAt)) {
            body += " این نوبت به‌دلیل جمعه یا تعطیلی رسمی از " + MainActivity.formatDateTime(originalDueAt) +
                    " به " + MainActivity.formatDateTime(actualDueAt) + " منتقل شده است.";
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID) : new Notification.Builder(context);
        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("یادآوری پیگیری بیمار")
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setContentIntent(tap)
                .setAutoCancel(true)
                .setPriority(Notification.PRIORITY_DEFAULT)
                .build();
        try { manager.notify((patientId + ":" + index).hashCode(), notification); }
        catch (SecurityException ignored) { }
    }
}
