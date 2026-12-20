package com.familian.reminders;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

final class PatientStore {
    private static final String PREFS = "patient_records";
    private static final String KEY = "patients_json";
    private PatientStore() {}

    static final class Reminder {
        long originalDueAt;
        long dueAt;
        int gapDays;
        int hour;
        int minute;
        Reminder(long originalDueAt, long dueAt, int gapDays, int hour, int minute) {
            this.originalDueAt = originalDueAt; this.dueAt = dueAt; this.gapDays = gapDays; this.hour = hour; this.minute = minute;
        }
    }

    static final class Patient {
        String id;
        String name;
        String group;
        long dischargeAt;
        ArrayList<Reminder> reminders = new ArrayList<>();
        Patient(String id, String name, String group, long dischargeAt) {
            this.id = id; this.name = name; this.group = group; this.dischargeAt = dischargeAt;
        }
    }

    static ArrayList<Patient> all(Context context) {
        ArrayList<Patient> result = new ArrayList<>();
        boolean migratedSchedule = false;
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
        try {
            JSONArray patients = new JSONArray(raw);
            for (int i = 0; i < patients.length(); i++) {
                JSONObject item = patients.getJSONObject(i);
                Patient patient = new Patient(item.getString("id"), item.getString("name"), item.getString("group"), item.getLong("dischargeAt"));
                JSONArray reminders = item.optJSONArray("reminders");
                if (reminders != null) {
                    for (int j = 0; j < reminders.length(); j++) {
                        JSONObject reminder = reminders.getJSONObject(j);
                        long dueAt = reminder.getLong("dueAt");
                        boolean hasOriginalDate = reminder.has("originalDueAt");
                        long originalDueAt = reminder.optLong("originalDueAt", dueAt);
                        if (!hasOriginalDate) {
                            dueAt = IranHolidayCalendar.postponeToNextWorkingDay(originalDueAt);
                            migratedSchedule = true;
                        }
                        patient.reminders.add(new Reminder(originalDueAt, dueAt, reminder.getInt("gapDays"), reminder.getInt("hour"), reminder.getInt("minute")));
                    }
                }
                result.add(patient);
            }
        } catch (JSONException ignored) { }
        if (migratedSchedule) save(context, result);
        return result;
    }

    static void save(Context context, List<Patient> patients) {
        JSONArray array = new JSONArray();
        try {
            for (Patient patient : patients) {
                JSONObject item = new JSONObject();
                item.put("id", patient.id); item.put("name", patient.name); item.put("group", patient.group);
                item.put("dischargeAt", patient.dischargeAt);
                JSONArray reminders = new JSONArray();
                for (Reminder reminder : patient.reminders) {
                    JSONObject r = new JSONObject();
                    r.put("originalDueAt", reminder.originalDueAt); r.put("dueAt", reminder.dueAt); r.put("gapDays", reminder.gapDays);
                    r.put("hour", reminder.hour); r.put("minute", reminder.minute);
                    reminders.put(r);
                }
                item.put("reminders", reminders); array.put(item);
            }
        } catch (JSONException ignored) { }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply();
    }

    static void add(Context context, Patient patient) {
        ArrayList<Patient> patients = all(context);
        patients.add(0, patient);
        save(context, patients);
    }

    static void delete(Context context, String id) {
        ArrayList<Patient> patients = all(context);
        for (int i = patients.size() - 1; i >= 0; i--) {
            if (patients.get(i).id.equals(id)) patients.remove(i);
        }
        save(context, patients);
    }
}
