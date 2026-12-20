package com.familian.reminders;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.UUID;

public class AddPatientActivity extends Activity {
    private final String[] groups = {"روان", "نوزادان", "دیابت", "سرطان", "صرع"};
    private final int teal = Color.rgb(13, 129, 119);
    private final int ink = Color.rgb(27, 43, 56);
    private final int muted = Color.rgb(103, 119, 132);
    private EditText nameInput;
    private Spinner groupSpinner;
    private TextView dateText;
    private LinearLayout scheduleRows;
    private Calendar dischargeDate = Calendar.getInstance();
    private final ArrayList<Integer> gaps = new ArrayList<>();
    private final ArrayList<Integer> cumulativeDays = new ArrayList<>();
    private final ArrayList<Integer> hours = new ArrayList<>();
    private final ArrayList<Integer> minutes = new ArrayList<>();
    private final ArrayList<TextView> rowDetails = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(244, 248, 250));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        buildForm();
    }

    private void buildForm() {
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); page.setBackgroundColor(Color.rgb(244, 248, 250));
        page.setPadding(dp(20), dp(16), dp(20), dp(16));
        LinearLayout heading = new LinearLayout(this); heading.setOrientation(LinearLayout.HORIZONTAL); heading.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("✚", 21, Color.WHITE, true); mark.setGravity(Gravity.CENTER); mark.setBackground(rounded(teal, Color.TRANSPARENT, dp(13)));
        heading.addView(mark, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout headingCopy = new LinearLayout(this); headingCopy.setOrientation(LinearLayout.VERTICAL); headingCopy.setPadding(dp(10), 0, 0, 0);
        TextView title = text("ثبت بیمار", 22, ink, true); headingCopy.addView(title, matchWrap());
        TextView subtitle = text("اطلاعات ترخیص و ساعت هر نوبت را وارد کنید.", 13, muted, false); headingCopy.addView(subtitle, matchWrap());
        heading.addView(headingCopy, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams headingParams = matchWrap(); headingParams.bottomMargin = dp(16); page.addView(heading, headingParams);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(content); page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        content.addView(label("نام بیمار"), matchWrap());
        nameInput = new EditText(this); nameInput.setSingleLine(true); nameInput.setHint("نام و نام خانوادگی"); nameInput.setTextSize(16);
        nameInput.setPadding(dp(14), dp(10), dp(14), dp(10)); nameInput.setBackground(rounded(Color.WHITE, Color.rgb(224, 233, 231), dp(12)));
        LinearLayout.LayoutParams field = matchWrap(); field.topMargin = dp(6); field.bottomMargin = dp(14); content.addView(nameInput, field);

        content.addView(label("گروه بیمار"), matchWrap());
        groupSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groups);
        groupSpinner.setAdapter(adapter);
        groupSpinner.setPadding(dp(12), dp(5), dp(12), dp(5));
        groupSpinner.setBackground(rounded(Color.WHITE, Color.rgb(224, 233, 231), dp(12)));
        LinearLayout.LayoutParams sp = matchWrap(); sp.topMargin = dp(6); sp.bottomMargin = dp(14); content.addView(groupSpinner, sp);

        content.addView(label("تاریخ ترخیص"), matchWrap());
        Button chooseDate = button("انتخاب تاریخ", Color.WHITE, ink);
        chooseDate.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams dateButtonParams = matchWrap(); dateButtonParams.topMargin = dp(6); content.addView(chooseDate, dateButtonParams);
        dateText = text("", 13, muted, false); LinearLayout.LayoutParams dateTextParams = matchWrap(); dateTextParams.topMargin = dp(5); dateTextParams.bottomMargin = dp(16); content.addView(dateText, dateTextParams);
        refreshDateText();
        chooseDate.setOnClickListener(v -> showDatePicker());

        TextView scheduleTitle = label("برنامه یادآوری‌ها"); content.addView(scheduleTitle, matchWrap());
        TextView scheduleNote = text("فاصله‌ها پشت‌سرهم محاسبه می‌شوند. ساعت هر نوبت را جداگانه انتخاب کنید.", 13, muted, false);
        LinearLayout.LayoutParams noteParams = matchWrap(); noteParams.topMargin = dp(5); noteParams.bottomMargin = dp(8); content.addView(scheduleNote, noteParams);
        TextView holidayNote = text("موعدی که با جمعه یا تعطیل رسمی هم‌زمان شود تا روز کاری بعد منتقل می‌شود. فهرست تعطیلات رسمی این نسخه تا سال ۱۴۰۶ است.", 12, muted, false);
        LinearLayout.LayoutParams holidayParams = matchWrap(); holidayParams.bottomMargin = dp(8); content.addView(holidayNote, holidayParams);
        scheduleRows = new LinearLayout(this); scheduleRows.setOrientation(LinearLayout.VERTICAL); content.addView(scheduleRows, matchWrap());
        groupSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) { buildSchedule(position); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        Button save = button("ذخیره و فعال‌کردن یادآوری‌ها", teal, Color.WHITE);
        LinearLayout.LayoutParams saveParams = matchWrap(); saveParams.topMargin = dp(14); page.addView(save, saveParams);
        save.setOnClickListener(v -> savePatient());
        setContentView(page);
    }

    private int[] intervalsFor(int groupIndex) {
        if (groupIndex == 0 || groupIndex == 3) return new int[]{3, 4, 7, 14, 30, 30, 30, 30};
        return new int[]{3, 4, 4, 7, 14, 14, 30, 30, 30};
    }

    private void buildSchedule(int groupIndex) {
        if (scheduleRows == null) return;
        scheduleRows.removeAllViews(); gaps.clear(); cumulativeDays.clear(); hours.clear(); minutes.clear(); rowDetails.clear();
        int day = 0;
        for (int gap : intervalsFor(groupIndex)) { day += gap; gaps.add(gap); cumulativeDays.add(day); hours.add(9); minutes.add(0); }
        for (int i = 0; i < gaps.size(); i++) addScheduleRow(i);
    }

    private void addScheduleRow(int index) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(12), dp(8)); row.setBackground(rounded(Color.WHITE, Color.rgb(231, 237, 235), dp(12)));
        LinearLayout.LayoutParams rowParams = matchWrap(); rowParams.bottomMargin = dp(7); scheduleRows.addView(row, rowParams);
        TextView detail = text("", 13, muted, false); detail.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        row.addView(detail, new LinearLayout.LayoutParams(0, -2, 1));
        rowDetails.add(detail);
        Button time = button("۰۹:۰۰", Color.rgb(230, 246, 243), teal); time.setTextSize(14);
        row.addView(time, new LinearLayout.LayoutParams(dp(92), dp(42)));
        refreshScheduleRow(detail, index);
        time.setText(formatClock(hours.get(index), minutes.get(index)));
        time.setOnClickListener(v -> new TimePickerDialog(this, (picker, hour, minute) -> {
            hours.set(index, hour); minutes.set(index, minute); time.setText(formatClock(hour, minute));
            refreshScheduleRow(detail, index);
        }, hours.get(index), minutes.get(index), true).show());
    }

    private void refreshScheduleRow(TextView view, int index) {
        long original = originalDueAt(index);
        long actual = IranHolidayCalendar.postponeToNextWorkingDay(original);
        String label = "فاصله +" + MainActivity.faDigits(String.valueOf(gaps.get(index))) + " روز · موعد: " + MainActivity.formatDateTime(actual);
        if (IranHolidayCalendar.wasPostponed(original, actual)) {
            label += " · به‌دلیل تعطیلی از " + MainActivity.formatDate(original) + " منتقل شد";
        }
        view.setText(label);
    }

    private long originalDueAt(int index) {
        Calendar due = (Calendar) dischargeDate.clone();
        due.add(Calendar.DAY_OF_YEAR, cumulativeDays.get(index));
        due.set(Calendar.HOUR_OF_DAY, hours.get(index)); due.set(Calendar.MINUTE, minutes.get(index));
        due.set(Calendar.SECOND, 0); due.set(Calendar.MILLISECOND, 0);
        return due.getTimeInMillis();
    }

    private void showDatePicker() {
        int[] selected = JalaliCalendar.fromEpochMillis(dischargeDate.getTimeInMillis());
        int[] today = JalaliCalendar.fromEpochMillis(System.currentTimeMillis());
        LinearLayout pickerLayout = new LinearLayout(this);
        pickerLayout.setOrientation(LinearLayout.VERTICAL); pickerLayout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        pickerLayout.setPadding(dp(18), dp(8), dp(18), dp(2));
        TextView calendarHint = text("تاریخ شمسی", 13, muted, false);
        calendarHint.setGravity(Gravity.CENTER);
        pickerLayout.addView(calendarHint, matchWrap());

        LinearLayout columns = new LinearLayout(this);
        columns.setOrientation(LinearLayout.HORIZONTAL); columns.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        columns.setGravity(Gravity.CENTER);
        pickerLayout.addView(columns, matchWrap());

        NumberPicker dayPicker = numberPicker();
        NumberPicker monthPicker = numberPicker();
        NumberPicker yearPicker = numberPicker();
        int minYear = Math.max(1300, today[0] - 50);
        dayPicker.setMinValue(1); dayPicker.setMaxValue(JalaliCalendar.daysInMonth(selected[0], selected[1]));
        dayPicker.setValue(selected[2]);
        dayPicker.setFormatter(value -> MainActivity.faDigits(String.format(java.util.Locale.US, "%02d", value)));
        monthPicker.setMinValue(1); monthPicker.setMaxValue(12); monthPicker.setValue(selected[1]);
        monthPicker.setDisplayedValues(new String[]{"فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"});
        yearPicker.setMinValue(minYear); yearPicker.setMaxValue(today[0]); yearPicker.setValue(selected[0]);
        yearPicker.setFormatter(value -> MainActivity.faDigits(String.valueOf(value)));

        Runnable updateDayLimit = () -> {
            int maxDay = JalaliCalendar.daysInMonth(yearPicker.getValue(), monthPicker.getValue());
            int oldDay = dayPicker.getValue();
            dayPicker.setMaxValue(maxDay);
            if (oldDay > maxDay) dayPicker.setValue(maxDay);
        };
        monthPicker.setOnValueChangedListener((picker, oldValue, newValue) -> updateDayLimit.run());
        yearPicker.setOnValueChangedListener((picker, oldValue, newValue) -> updateDayLimit.run());

        columns.addView(pickerColumn("روز", dayPicker));
        columns.addView(pickerColumn("ماه", monthPicker));
        columns.addView(pickerColumn("سال", yearPicker));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("انتخاب تاریخ ترخیص")
                .setView(pickerLayout)
                .setNegativeButton("انصراف", null)
                .setPositiveButton("تأیید", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int year = yearPicker.getValue(), month = monthPicker.getValue(), day = dayPicker.getValue();
            if (year > today[0] || (year == today[0] && month > today[1]) ||
                    (year == today[0] && month == today[1] && day > today[2])) {
                toast("تاریخ ترخیص نمی‌تواند در آینده باشد.");
                return;
            }
            long millis = JalaliCalendar.toEpochMillis(year, month, day, 0, 0);
            dischargeDate.setTimeInMillis(millis);
            refreshDateText();
            dialog.dismiss();
        }));
        dialog.show();
    }

    private NumberPicker numberPicker() {
        NumberPicker picker = new NumberPicker(this);
        picker.setWrapSelectorWheel(false);
        picker.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        return picker;
    }

    private LinearLayout pickerColumn(String label, NumberPicker picker) {
        LinearLayout column = new LinearLayout(this); column.setOrientation(LinearLayout.VERTICAL); column.setGravity(Gravity.CENTER);
        TextView caption = text(label, 12, muted, true); caption.setGravity(Gravity.CENTER);
        column.addView(caption, matchWrap());
        column.addView(picker, new LinearLayout.LayoutParams(dp(92), dp(132)));
        return column;
    }

    private void refreshDateText() { if (dateText != null) dateText.setText("تاریخ انتخاب‌شده: " + MainActivity.formatDate(dischargeDate.getTimeInMillis())); }

    private void savePatient() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) { nameInput.setError("نام بیمار را وارد کنید"); nameInput.requestFocus(); return; }
        if (dischargeDate.getTimeInMillis() > System.currentTimeMillis()) { toast("تاریخ ترخیص نمی‌تواند در آینده باشد."); return; }
        PatientStore.Patient patient = new PatientStore.Patient(UUID.randomUUID().toString(), name, groups[groupSpinner.getSelectedItemPosition()], dischargeDate.getTimeInMillis());
        Calendar due = (Calendar) dischargeDate.clone();
        for (int i = 0; i < gaps.size(); i++) {
            due.add(Calendar.DAY_OF_YEAR, gaps.get(i));
            due.set(Calendar.HOUR_OF_DAY, hours.get(i)); due.set(Calendar.MINUTE, minutes.get(i)); due.set(Calendar.SECOND, 0); due.set(Calendar.MILLISECOND, 0);
            long originalDueAt = due.getTimeInMillis();
            long scheduledDueAt = IranHolidayCalendar.postponeToNextWorkingDay(originalDueAt);
            patient.reminders.add(new PatientStore.Reminder(originalDueAt, scheduledDueAt, gaps.get(i), hours.get(i), minutes.get(i)));
        }
        PatientStore.add(this, patient);
        ReminderScheduler.schedulePatient(this, patient);
        Toast.makeText(this, "بیمار و یادآوری‌ها ذخیره شدند.", Toast.LENGTH_LONG).show();
        finish();
    }

    private String formatClock(int hour, int minute) {
        return MainActivity.faDigits(String.format(java.util.Locale.US, "%02d:%02d", hour, minute));
    }
    private TextView label(String value) { return text(value, 15, ink, true); }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setTextDirection(View.TEXT_DIRECTION_RTL); view.setGravity(Gravity.RIGHT); return view;
    }
    private Button button(String value, int bg, int fg) {
        Button b = new Button(this); b.setText(value); b.setTextSize(15); b.setTextColor(fg); b.setAllCaps(false); b.setBackground(rounded(bg, Color.TRANSPARENT, dp(12))); return b;
    }
    private GradientDrawable rounded(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); if (stroke != Color.TRANSPARENT) d.setStroke(dp(1), stroke); return d;
    }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(-1, -2); }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
}
