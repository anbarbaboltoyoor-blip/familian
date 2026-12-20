package com.familian.reminders;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.ArrayList;

final class ReminderScheduler {
    private ReminderScheduler() {}

    static void scheduleAll(Context context) {
        for (PatientStore.Patient patient : PatientStore.all(context)) schedulePatient(context, patient);
    }

    static void schedulePatient(Context context, PatientStore.Patient patient) {
        for (int i = 0; i < patient.reminders.size(); i++) {
            PatientStore.Reminder reminder = patient.reminders.get(i);
            if (reminder.dueAt <= System.currentTimeMillis()) continue;
            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.setAction("com.familian.reminders.NOTIFY." + patient.id + "." + i);
            intent.putExtra("patientId", patient.id);
            intent.putExtra("patientName", patient.name);
            intent.putExtra("patientGroup", patient.group);
            intent.putExtra("dueAt", reminder.dueAt);
            intent.putExtra("originalDueAt", reminder.originalDueAt);
            intent.putExtra("index", i);
            PendingIntent pending = PendingIntent.getBroadcast(context, requestCode(patient.id, i), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarm == null) continue;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarm.canScheduleExactAlarms()) {
                    alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending);
                } else {
                    alarm.set(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending);
                }
            } catch (SecurityException ignored) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending);
            }
        }
    }

    static void cancelPatient(Context context, String patientId, int reminderCount) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        for (int i = 0; i < reminderCount; i++) {
            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.setAction("com.familian.reminders.NOTIFY." + patientId + "." + i);
            PendingIntent pending = PendingIntent.getBroadcast(context, requestCode(patientId, i), intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (pending != null) {
                if (alarm != null) alarm.cancel(pending);
                pending.cancel();
            }
        }
    }

    private static int requestCode(String patientId, int index) {
        return (patientId + ":" + index).hashCode() & 0x7fffffff;
    }
}
