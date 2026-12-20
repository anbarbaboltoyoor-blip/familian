package com.familian.reminders;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(27, 43, 56);
    private final int muted = Color.rgb(103, 119, 132);
    private final int teal = Color.rgb(13, 129, 119);
    private final int pageColor = Color.rgb(244, 248, 250);
    private LinearLayout content;
    private Button exactAccessButton;
    private Button[] navButtons;
    private int currentSection = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(pageColor);
        getWindow().setNavigationBarColor(pageColor);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 71);
        }
        buildScreen();
    }

    @Override protected void onResume() {
        super.onResume();
        ReminderScheduler.scheduleAll(this);
        if (content != null) renderSection();
        refreshExactAccessButton();
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        page.setBackgroundColor(pageColor);
        page.setPadding(dp(20), dp(16), dp(20), dp(8));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL); brand.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("✚", 25, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER); mark.setBackground(rounded(teal, Color.TRANSPARENT, dp(16)));
        mark.setElevation(dp(2));
        brand.addView(mark, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout brandCopy = new LinearLayout(this); brandCopy.setOrientation(LinearLayout.VERTICAL);
        brandCopy.setPadding(dp(11), 0, 0, 0);
        TextView title = text("پرستار یار", 24, ink, true); brandCopy.addView(title, matchWrap());
        TextView intro = text("همراه مراقبت پس از ترخیص", 13, muted, false);
        LinearLayout.LayoutParams introParams = matchWrap(); introParams.topMargin = dp(2); brandCopy.addView(intro, introParams);
        brand.addView(brandCopy, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams brandParams = matchWrap(); brandParams.bottomMargin = dp(12);
        page.addView(brand, brandParams);

        exactAccessButton = button("اجازهٔ یادآوری دقیق در Android 12+", Color.rgb(231, 241, 239), teal);
        exactAccessButton.setTextSize(12);
        LinearLayout.LayoutParams exactParams = matchWrap(); exactParams.bottomMargin = dp(7);
        page.addView(exactAccessButton, exactParams);
        exactAccessButton.setOnClickListener(v -> openExactAlarmSettings());

        Button add = button("＋   ثبت بیمار جدید", teal, Color.WHITE);
        LinearLayout.LayoutParams addParams = matchWrap(); addParams.bottomMargin = dp(10);
        page.addView(add, addParams);
        add.setOnClickListener(v -> startActivity(new Intent(this, AddPatientActivity.class)));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL); navigation.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        navigation.setGravity(Gravity.CENTER_VERTICAL); navigation.setPadding(0, dp(7), 0, dp(2));
        String[] labels = {"▦  داشبورد", "◷  امروز", "☷  ثبت‌شده"};
        navButtons = new Button[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int section = i;
            Button nav = button(labels[i], Color.TRANSPARENT, muted);
            nav.setTextSize(12); nav.setMinHeight(dp(48)); nav.setPadding(dp(4), 0, dp(4), 0);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, dp(48), 1);
            navigation.addView(nav, np); navButtons[i] = nav;
            nav.setOnClickListener(v -> { currentSection = section; renderSection(); });
        }
        page.addView(navigation, matchWrap());
        setContentView(page);
        refreshExactAccessButton();
        renderSection();
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent settings = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()));
            try { startActivity(settings); }
            catch (Exception e) { new AlertDialog.Builder(this).setMessage("از تنظیمات گوشی، دسترسی «آلارم‌ها و یادآوری‌ها» را برای برنامه فعال کنید.").setPositiveButton("باشه", null).show(); }
        } else {
            new AlertDialog.Builder(this).setMessage("برای این نسخهٔ اندروید نیازی به این دسترسی نیست.").setPositiveButton("باشه", null).show();
        }
    }

    private void refreshExactAccessButton() {
        if (exactAccessButton == null) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            exactAccessButton.setVisibility(View.GONE);
            return;
        }
        AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
        exactAccessButton.setVisibility(alarm != null && alarm.canScheduleExactAlarms() ? View.GONE : View.VISIBLE);
    }

    private void renderSection() {
        if (content == null) return;
        content.removeAllViews();
        styleNavigation();
        if (currentSection == 0) renderDashboard();
        else if (currentSection == 1) renderToday();
        else renderRegistered();
    }

    private void styleNavigation() {
        if (navButtons == null) return;
        for (int i = 0; i < navButtons.length; i++) {
            boolean selected = i == currentSection;
            navButtons[i].setTextColor(selected ? Color.WHITE : muted);
            navButtons[i].setBackground(rounded(selected ? teal : Color.TRANSPARENT, Color.TRANSPARENT, dp(12)));
        }
    }

    private void renderDashboard() {
        ArrayList<PatientStore.Patient> patients = PatientStore.all(this);
        ArrayList<PatientStore.Patient> today = patientsDueToday(patients);
        int upcoming = countUpcomingReminders(patients, 7);

        TextView heading = text("داشبورد", 20, ink, true); content.addView(heading, matchWrap());
        TextView date = text("امروز  " + formatDate(System.currentTimeMillis()), 13, muted, false);
        LinearLayout.LayoutParams dateParams = matchWrap(); dateParams.topMargin = dp(3); dateParams.bottomMargin = dp(12); content.addView(date, dateParams);

        LinearLayout stats = new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL); stats.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams statsParams = matchWrap(); statsParams.bottomMargin = dp(16); content.addView(stats, statsParams);
        addStatCard(stats, "امروز", today.size(), "بیمار", 0);
        addStatCard(stats, "ثبت‌شده", patients.size(), "بیمار", 1);
        addStatCard(stats, "۷ روز آینده", upcoming, "یادآوری", 2);

        TextView todayHeading = text("پیگیری‌های امروز", 17, ink, true); content.addView(todayHeading, matchWrap());
        if (today.isEmpty()) {
            addEmptyState(content, "امروز یادآوری‌ای ندارید", "یادآوری‌های سررسیدشده در اینجا نمایش داده می‌شوند.");
        } else {
            for (int i = 0; i < Math.min(today.size(), 3); i++) addPatientCard(today.get(i), true);
            Button allToday = button("مشاهدهٔ همهٔ بیماران امروز", Color.rgb(230, 246, 243), teal);
            LinearLayout.LayoutParams allParams = matchWrap(); allParams.bottomMargin = dp(12); content.addView(allToday, allParams);
            allToday.setOnClickListener(v -> { currentSection = 1; renderSection(); });
        }

        LinearLayout shortcuts = new LinearLayout(this); shortcuts.setOrientation(LinearLayout.HORIZONTAL); shortcuts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams shortcutParams = matchWrap(); shortcutParams.topMargin = dp(4); shortcutParams.bottomMargin = dp(12); content.addView(shortcuts, shortcutParams);
        Button todayShortcut = button("بیماران امروز", Color.WHITE, teal);
        Button registeredShortcut = button("همهٔ بیماران", Color.WHITE, teal);
        shortcuts.addView(todayShortcut, new LinearLayout.LayoutParams(0, dp(48), 1));
        shortcuts.addView(registeredShortcut, new LinearLayout.LayoutParams(0, dp(48), 1));
        todayShortcut.setOnClickListener(v -> { currentSection = 1; renderSection(); });
        registeredShortcut.setOnClickListener(v -> { currentSection = 2; renderSection(); });
    }

    private void addStatCard(LinearLayout row, String title, int count, String caption, int index) {
        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
        card.setPadding(dp(5), dp(12), dp(5), dp(12));
        card.setBackground(rounded(index == 0 ? Color.rgb(229, 246, 242) : Color.WHITE, Color.rgb(224, 233, 237), dp(14)));
        card.setElevation(dp(1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(100), 1); if (index > 0) params.setMargins(dp(6), 0, 0, 0); row.addView(card, params);
        TextView countText = text(faDigits(String.valueOf(count)), 23, teal, true); countText.setGravity(Gravity.CENTER); card.addView(countText, matchWrap());
        TextView label = text(title, 12, ink, true); label.setGravity(Gravity.CENTER); LinearLayout.LayoutParams lp = matchWrap(); lp.topMargin = dp(2); card.addView(label, lp);
        TextView sub = text(caption, 10, muted, false); sub.setGravity(Gravity.CENTER); card.addView(sub, matchWrap());
    }

    private void renderToday() {
        ArrayList<PatientStore.Patient> today = patientsDueToday(PatientStore.all(this));
        TextView heading = text("بیماران امروز", 20, ink, true); content.addView(heading, matchWrap());
        TextView date = text(formatDate(System.currentTimeMillis()) + "  ·  " + faDigits(String.valueOf(today.size())) + " بیمار", 13, muted, false);
        LinearLayout.LayoutParams dateParams = matchWrap(); dateParams.topMargin = dp(3); dateParams.bottomMargin = dp(12); content.addView(date, dateParams);
        if (today.isEmpty()) {
            addEmptyState(content, "امروز بیماری برای پیگیری ندارید", "اگر یادآوری‌ای برای امروز سررسید شود، بیمار در این فهرست نمایش داده می‌شود.");
            return;
        }
        for (PatientStore.Patient patient : today) addPatientCard(patient, true);
    }

    private void renderRegistered() {
        ArrayList<PatientStore.Patient> patients = PatientStore.all(this);
        TextView heading = text("بیماران ثبت‌شده", 20, ink, true); content.addView(heading, matchWrap());
        TextView count = text(faDigits(String.valueOf(patients.size())) + " بیمار", 13, muted, false);
        LinearLayout.LayoutParams countParams = matchWrap(); countParams.topMargin = dp(3); countParams.bottomMargin = dp(12); content.addView(count, countParams);
        if (patients.isEmpty()) {
            addEmptyState(content, "هنوز بیماری ثبت نشده است", "برای شروع، از دکمهٔ ثبت بیمار جدید استفاده کنید.");
            return;
        }
        for (PatientStore.Patient patient : patients) addPatientCard(patient, false);
    }

    private void addPatientCard(PatientStore.Patient patient, boolean todayOnly) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL); card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(rounded(Color.WHITE, Color.rgb(224, 233, 237), dp(16)));
        card.setElevation(dp(1));
        LinearLayout.LayoutParams cp = matchWrap(); cp.bottomMargin = dp(10); content.addView(card, cp);

        LinearLayout titleRow = new LinearLayout(this); titleRow.setGravity(Gravity.CENTER_VERTICAL); titleRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView name = text(patient.name, 18, ink, true); name.setGravity(Gravity.RIGHT);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text(patient.group, 12, teal, true); badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(10), dp(6), dp(10), dp(6)); badge.setBackground(rounded(Color.rgb(230, 246, 243), Color.TRANSPARENT, dp(20)));
        titleRow.addView(badge, new LinearLayout.LayoutParams(-2, -2));
        card.addView(titleRow, matchWrap());

        if (todayOnly) {
            ArrayList<PatientStore.Reminder> dueToday = remindersForToday(patient);
            for (PatientStore.Reminder reminder : dueToday) {
                TextView due = text("امروز ساعت " + formatTime(reminder.dueAt), 14, ink, true); due.setGravity(Gravity.RIGHT);
                LinearLayout.LayoutParams dueParams = matchWrap(); dueParams.topMargin = dp(9); card.addView(due, dueParams);
                if (IranHolidayCalendar.wasPostponed(reminder.originalDueAt, reminder.dueAt)) {
                    TextView moved = text("به‌دلیل جمعه یا تعطیلی رسمی منتقل شده", 12, muted, false);
                    LinearLayout.LayoutParams movedParams = matchWrap(); movedParams.topMargin = dp(2); card.addView(moved, movedParams);
                }
            }
        } else {
            TextView discharged = text("ترخیص: " + formatDate(patient.dischargeAt), 13, muted, false);
            LinearLayout.LayoutParams dp = matchWrap(); dp.topMargin = dp(8); card.addView(discharged, dp);
            long now = System.currentTimeMillis(); PatientStore.Reminder next = null; int remaining = 0;
            for (PatientStore.Reminder reminder : patient.reminders) if (reminder.dueAt > now) { remaining++; if (next == null || reminder.dueAt < next.dueAt) next = reminder; }
            String dueText = next == null ? "یادآوری آینده‌ای باقی نمانده" : "یادآوری بعدی: " + formatDateTime(next.dueAt) + " · " + faDigits(String.valueOf(remaining)) + " نوبت باقی‌مانده";
            TextView due = text(dueText, 13, next == null ? muted : ink, next != null); due.setGravity(Gravity.RIGHT);
            LinearLayout.LayoutParams dueParams = matchWrap(); dueParams.topMargin = dp(5); card.addView(due, dueParams);
        }

        Button remove = button("حذف بیمار", Color.WHITE, Color.rgb(172, 76, 67));
        remove.setTextSize(13); remove.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rp = matchWrap(); rp.topMargin = dp(5); rp.height = dp(38); card.addView(remove, rp);
        remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("حذف بیمار؟")
                .setMessage("اطلاعات «" + patient.name + "» و یادآوری‌های ثبت‌شده حذف می‌شود.")
                .setNegativeButton("انصراف", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("حذف", (dialog, which) -> {
                    ReminderScheduler.cancelPatient(this, patient.id, patient.reminders.size());
                    PatientStore.delete(this, patient.id);
                    renderSection();
                }).show());
    }

    private ArrayList<PatientStore.Patient> patientsDueToday(ArrayList<PatientStore.Patient> all) {
        ArrayList<PatientStore.Patient> result = new ArrayList<>();
        for (PatientStore.Patient patient : all) if (!remindersForToday(patient).isEmpty()) result.add(patient);
        return result;
    }

    private ArrayList<PatientStore.Reminder> remindersForToday(PatientStore.Patient patient) {
        Calendar start = Calendar.getInstance(); start.set(Calendar.HOUR_OF_DAY, 0); start.set(Calendar.MINUTE, 0); start.set(Calendar.SECOND, 0); start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone(); end.add(Calendar.DAY_OF_YEAR, 1);
        ArrayList<PatientStore.Reminder> result = new ArrayList<>();
        for (PatientStore.Reminder reminder : patient.reminders) if (reminder.dueAt >= start.getTimeInMillis() && reminder.dueAt < end.getTimeInMillis()) result.add(reminder);
        return result;
    }

    private int countUpcomingReminders(ArrayList<PatientStore.Patient> patients, int days) {
        Calendar start = Calendar.getInstance(); start.set(Calendar.HOUR_OF_DAY, 0); start.set(Calendar.MINUTE, 0); start.set(Calendar.SECOND, 0); start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone(); end.add(Calendar.DAY_OF_YEAR, days);
        int count = 0;
        for (PatientStore.Patient patient : patients) for (PatientStore.Reminder reminder : patient.reminders) {
            if (reminder.dueAt >= start.getTimeInMillis() && reminder.dueAt < end.getTimeInMillis()) count++;
        }
        return count;
    }

    private void addEmptyState(LinearLayout parent, String title, String description) {
        LinearLayout empty = new LinearLayout(this); empty.setOrientation(LinearLayout.VERTICAL); empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(26), dp(20), dp(26)); empty.setBackground(rounded(Color.WHITE, Color.rgb(224, 233, 231), dp(18)));
        TextView icon = text("✓", 26, teal, true); icon.setGravity(Gravity.CENTER); empty.addView(icon, matchWrap());
        TextView message = text(title, 16, ink, true); message.setGravity(Gravity.CENTER); empty.addView(message, matchWrap());
        TextView help = text(description, 13, muted, false); help.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = matchWrap(); hp.topMargin = dp(6); empty.addView(help, hp);
        parent.addView(empty, matchWrap());
    }

    static String formatDate(long time) {
        int[] date = JalaliCalendar.fromEpochMillis(time);
        return faDigits(String.format(Locale.US, "%04d/%02d/%02d", date[0], date[1], date[2]));
    }
    static String formatDateTime(long time) {
        Calendar calendar = Calendar.getInstance(); calendar.setTimeInMillis(time);
        String clock = String.format(Locale.US, "%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
        return formatDate(time) + "  " + faDigits(clock);
    }
    private String formatTime(long time) {
        Calendar calendar = Calendar.getInstance(); calendar.setTimeInMillis(time);
        return faDigits(String.format(Locale.US, "%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE)));
    }
    static String faDigits(String value) {
        return value.replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳').replace('4','۴').replace('5','۵').replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹');
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setTextDirection(View.TEXT_DIRECTION_RTL); view.setGravity(Gravity.RIGHT); return view;
    }
    private Button button(String label, int background, int foreground) {
        Button b = new Button(this); b.setText(label); b.setTextColor(foreground); b.setTextSize(15); b.setAllCaps(false);
        b.setBackground(rounded(background, Color.TRANSPARENT, dp(13))); return b;
    }
    private GradientDrawable rounded(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if (stroke != Color.TRANSPARENT) d.setStroke(dp(1), stroke); return d;
    }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(-1, -2); }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
