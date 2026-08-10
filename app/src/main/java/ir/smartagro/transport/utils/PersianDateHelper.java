package ir.smartagro.transport.utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import ir.smartagro.transport.R;
import com.google.android.material.textfield.TextInputEditText;
import com.ibm.icu.util.Calendar;
import com.ibm.icu.util.ULocale;

import java.util.ArrayList;
import java.util.List;

/**
 * تقویم شمسی حرفه‌ای و مدرن
 * ظاهر Material Design با نام روزها، هایلایت امروز و تاریخ انتخاب‌شده
 */
public class PersianDateHelper {

    private static final String[] MONTH_NAMES = {
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
    };

    private static final String[] WEEKDAY_NAMES = {
            "ش", "ی", "د", "س", "چ", "پ", "ج"
    };

    private static final String[] WEEKDAY_FULL = {
            "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    };

    // ==================== API عمومی ====================

    public static String getCurrentPersianDate() {
        // مهم: باید از new ULocale استفاده شود؛ forLanguageTag رشتهٔ ICU را درست parse نمی‌کند و تقویم میلادی برمی‌گرداند
        Calendar pc = Calendar.getInstance(new ULocale("fa_IR@calendar=persian"));
        int y = pc.get(Calendar.YEAR);
        int m = pc.get(Calendar.MONTH) + 1;
        int d = pc.get(Calendar.DAY_OF_MONTH);
        return String.format("%04d/%02d/%02d", y, m, d);
    }

    public static void showPersianDatePicker(Context context, TextInputEditText target) {
        int[] initial = parseDateParts(target.getText() != null ? target.getText().toString() : "");
        if (initial == null) {
            initial = getTodayParts();
        }
        showProfessionalCalendar(context, initial[0], initial[1], initial[2], date -> {
            target.setText(date);
            target.setError(null);
        });
    }

    public static void showPersianDatePicker(Context context, OnDateSelectedListener listener) {
        int[] today = getTodayParts();
        showProfessionalCalendar(context, today[0], today[1], today[2], listener);
    }

    public interface OnDateSelectedListener {
        void onDateSelected(String persianDate);
    }

    // ==================== تقویم حرفه‌ای ====================

    private static void showProfessionalCalendar(Context context, int initYear, int initMonth, int initDay,
                                                 OnDateSelectedListener listener) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View root = LayoutInflater.from(context).inflate(R.layout.dialog_persian_date_picker, null);
        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setGravity(Gravity.CENTER);
        }

        // ویوها
        TextView tvWeekday = root.findViewById(R.id.tv_weekday);
        TextView tvPreview = root.findViewById(R.id.tv_date_preview);
        TextView tvMonthName = root.findViewById(R.id.tv_month_name);
        TextView tvYear = root.findViewById(R.id.tv_year);
        TextView btnPrev = root.findViewById(R.id.btn_prev_month);
        TextView btnNext = root.findViewById(R.id.btn_next_month);
        LinearLayout btnMonthYear = root.findViewById(R.id.btn_month_year);
        LinearLayout weekdayHeader = root.findViewById(R.id.weekday_header);
        GridView gridDays = root.findViewById(R.id.grid_days);
        Button btnToday = root.findViewById(R.id.btn_today);
        Button btnCancel = root.findViewById(R.id.btn_cancel);
        Button btnOk = root.findViewById(R.id.btn_ok);

        // وضعیت
        final int[] displayYear = {initYear};
        final int[] displayMonth = {initMonth}; // 1-12
        final int[] selectedYear = {initYear};
        final int[] selectedMonth = {initMonth};
        final int[] selectedDay = {initDay};

        // هدر روزهای هفته
        weekdayHeader.removeAllViews();
        for (String name : WEEKDAY_NAMES) {
            TextView tv = new TextView(context);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            tv.setText(name);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12);
            tv.setTextColor(name.equals("ج") ? 0xFFE53935 : 0xFF757575);
            tv.setTypeface(null, Typeface.BOLD);
            weekdayHeader.addView(tv);
        }

        DayAdapter adapter = new DayAdapter(context);
        gridDays.setAdapter(adapter);

        Runnable refresh = () -> {
            tvMonthName.setText(MONTH_NAMES[displayMonth[0] - 1]);
            tvYear.setText(String.valueOf(displayYear[0]));

            // پیش‌نمایش تاریخ انتخاب‌شده
            String fullWeekday = getWeekdayName(selectedYear[0], selectedMonth[0], selectedDay[0]);
            tvWeekday.setText(fullWeekday);
            tvPreview.setText(selectedDay[0] + " " + MONTH_NAMES[selectedMonth[0] - 1] + " " + selectedYear[0]);

            adapter.setData(displayYear[0], displayMonth[0],
                    selectedYear[0], selectedMonth[0], selectedDay[0]);
        };

        adapter.setOnDayClickListener(day -> {
            if (day <= 0) return;
            selectedYear[0] = displayYear[0];
            selectedMonth[0] = displayMonth[0];
            selectedDay[0] = day;
            refresh.run();
        });

        btnPrev.setOnClickListener(v -> {
            displayMonth[0]--;
            if (displayMonth[0] < 1) {
                displayMonth[0] = 12;
                displayYear[0]--;
            }
            refresh.run();
        });

        btnNext.setOnClickListener(v -> {
            displayMonth[0]++;
            if (displayMonth[0] > 12) {
                displayMonth[0] = 1;
                displayYear[0]++;
            }
            refresh.run();
        });

        // کلیک روی ماه/سال → انتخاب سریع
        btnMonthYear.setOnClickListener(v -> showYearMonthPicker(context, displayYear[0], displayMonth[0], (y, m) -> {
            displayYear[0] = y;
            displayMonth[0] = m;
            // اگر روز انتخاب‌شده در ماه جدید معتبر نباشد، تنظیم کن
            int maxDay = daysInPersianMonth(y, m);
            if (selectedDay[0] > maxDay) selectedDay[0] = maxDay;
            selectedYear[0] = y;
            selectedMonth[0] = m;
            refresh.run();
        }));

        btnToday.setOnClickListener(v -> {
            int[] t = getTodayParts();
            displayYear[0] = t[0];
            displayMonth[0] = t[1];
            selectedYear[0] = t[0];
            selectedMonth[0] = t[1];
            selectedDay[0] = t[2];
            refresh.run();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            String date = String.format("%04d/%02d/%02d", selectedYear[0], selectedMonth[0], selectedDay[0]);
            if (listener != null) listener.onDateSelected(date);
            dialog.dismiss();
        });

        refresh.run();
        dialog.show();
    }

    // ==================== انتخاب سریع سال و ماه ====================

    private interface YearMonthListener {
        void onSelected(int year, int month);
    }

    private static void showYearMonthPicker(Context context, int currentYear, int currentMonth,
                                            YearMonthListener listener) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);
        int pad = (int) (24 * context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        final NumberPicker yearPicker = new NumberPicker(context);
        yearPicker.setMinValue(1300);
        yearPicker.setMaxValue(1450);
        yearPicker.setValue(currentYear);
        yearPicker.setWrapSelectorWheel(false);

        final NumberPicker monthPicker = new NumberPicker(context);
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setDisplayedValues(MONTH_NAMES);
        monthPicker.setValue(currentMonth);
        monthPicker.setWrapSelectorWheel(true);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        yearPicker.setLayoutParams(lp);
        monthPicker.setLayoutParams(lp);

        layout.addView(yearPicker);
        layout.addView(monthPicker);

        new AlertDialog.Builder(context)
                .setTitle("انتخاب ماه و سال")
                .setView(layout)
                .setPositiveButton("تأیید", (d, w) -> {
                    listener.onSelected(yearPicker.getValue(), monthPicker.getValue());
                })
                .setNegativeButton("لغو", null)
                .show();
    }

    // ==================== Adapter روزها ====================

    private static class DayAdapter extends BaseAdapter {
        private final Context context;
        private final List<Integer> days = new ArrayList<>(); // 0 = خالی
        private int selY, selM, selD;
        private int dispY, dispM;
        private OnDayClickListener clickListener;

        interface OnDayClickListener {
            void onDayClick(int day);
        }

        DayAdapter(Context context) {
            this.context = context;
        }

        void setOnDayClickListener(OnDayClickListener l) {
            this.clickListener = l;
        }

        void setData(int displayYear, int displayMonth, int selectedYear, int selectedMonth, int selectedDay) {
            this.dispY = displayYear;
            this.dispM = displayMonth;
            this.selY = selectedYear;
            this.selM = selectedMonth;
            this.selD = selectedDay;

            days.clear();
            int firstWeekday = getFirstWeekdayOfMonth(displayYear, displayMonth); // 0=شنبه
            int daysCount = daysInPersianMonth(displayYear, displayMonth);

            for (int i = 0; i < firstWeekday; i++) days.add(0);
            for (int d = 1; d <= daysCount; d++) days.add(d);
            // پر کردن تا مضرب ۷ برای ظاهر یکنواخت
            while (days.size() % 7 != 0) days.add(0);
            // حداقل ۶ ردیف
            while (days.size() < 42) days.add(0);

            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return days.size();
        }

        @Override
        public Object getItem(int position) {
            return days.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
            }
            TextView tv = convertView.findViewById(R.id.tv_day);
            int day = days.get(position);

            if (day <= 0) {
                tv.setText("");
                tv.setBackgroundResource(R.drawable.bg_day_normal);
                tv.setOnClickListener(null);
                tv.setClickable(false);
                return convertView;
            }

            tv.setText(String.valueOf(day));
            tv.setClickable(true);

            boolean isSelected = (day == selD && dispM == selM && dispY == selY);
            int[] today = getTodayParts();
            boolean isToday = (day == today[2] && dispM == today[1] && dispY == today[0]);

            // جمعه قرمز
            int weekday = (getFirstWeekdayOfMonth(dispY, dispM) + day - 1) % 7;
            boolean isFriday = (weekday == 6);

            if (isSelected) {
                tv.setBackgroundResource(R.drawable.bg_day_selected);
                tv.setTextColor(Color.WHITE);
                tv.setTypeface(null, Typeface.BOLD);
            } else if (isToday) {
                tv.setBackgroundResource(R.drawable.bg_day_today);
                tv.setTextColor(0xFF1B5E20);
                tv.setTypeface(null, Typeface.BOLD);
            } else {
                tv.setBackgroundResource(R.drawable.bg_day_normal);
                tv.setTextColor(isFriday ? 0xFFE53935 : 0xFF212121);
                tv.setTypeface(null, Typeface.NORMAL);
            }

            tv.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onDayClick(day);
            });

            return convertView;
        }
    }

    // ==================== محاسبات شمسی ====================

    private static int[] getTodayParts() {
        Calendar pc = Calendar.getInstance(new ULocale("fa_IR@calendar=persian"));
        return new int[]{
                pc.get(Calendar.YEAR),
                pc.get(Calendar.MONTH) + 1,
                pc.get(Calendar.DAY_OF_MONTH)
        };
    }

    private static int daysInPersianMonth(int year, int month) {
        if (month <= 6) return 31;
        if (month <= 11) return 30;
        // اسفند: کبیسه؟
        return isPersianLeap(year) ? 30 : 29;
    }

    private static boolean isPersianLeap(int year) {
        // الگوریتم دقیق‌تر با ICU
        Calendar pc = Calendar.getInstance(new ULocale("fa_IR@calendar=persian"));
        pc.clear();
        pc.set(Calendar.YEAR, year);
        pc.set(Calendar.MONTH, 11); // اسفند
        pc.set(Calendar.DAY_OF_MONTH, 1);
        return pc.getActualMaximum(Calendar.DAY_OF_MONTH) == 30;
    }

    /**
     * روز اول ماه شمسی چندمین روز هفته است؟ (۰=شنبه ... ۶=جمعه)
     */
    private static int getFirstWeekdayOfMonth(int year, int month) {
        Calendar pc = Calendar.getInstance(new ULocale("fa_IR@calendar=persian"));
        pc.clear();
        pc.set(Calendar.YEAR, year);
        pc.set(Calendar.MONTH, month - 1);
        pc.set(Calendar.DAY_OF_MONTH, 1);
        // ICU: Sunday=1 ... Saturday=7
        // ما می‌خواهیم: Saturday=0, Sunday=1, ..., Friday=6
        int icuDow = pc.get(Calendar.DAY_OF_WEEK); // 1=Sun ... 7=Sat
        // تبدیل: Sat(7)->0, Sun(1)->1, Mon(2)->2, ..., Fri(6)->6
        return icuDow == Calendar.SATURDAY ? 0 : icuDow;
    }

    private static String getWeekdayName(int year, int month, int day) {
        Calendar pc = Calendar.getInstance(new ULocale("fa_IR@calendar=persian"));
        pc.clear();
        pc.set(Calendar.YEAR, year);
        pc.set(Calendar.MONTH, month - 1);
        pc.set(Calendar.DAY_OF_MONTH, day);
        int icuDow = pc.get(Calendar.DAY_OF_WEEK);
        int idx = icuDow == Calendar.SATURDAY ? 0 : icuDow;
        if (idx < 0 || idx > 6) idx = 0;
        return WEEKDAY_FULL[idx];
    }

    private static int[] parseDateParts(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            String s = toEnglishDigits(dateString.trim());
            String[] parts = s.split("[/\\-.]");
            if (parts.length != 3) return null;
            int y = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            int d = Integer.parseInt(parts[2].trim());
            if (y < 1300 || y > 1500 || m < 1 || m > 12 || d < 1 || d > 31) return null;
            return new int[]{y, m, d};
        } catch (Exception e) {
            return null;
        }
    }

    private static String toEnglishDigits(String input) {
        if (input == null) return "";
        return input
                .replace('۰', '0').replace('۱', '1').replace('۲', '2')
                .replace('۳', '3').replace('۴', '4').replace('۵', '5')
                .replace('۶', '6').replace('۷', '7').replace('۸', '8').replace('۹', '9')
                .replace('٠', '0').replace('١', '1').replace('٢', '2')
                .replace('٣', '3').replace('٤', '4').replace('٥', '5')
                .replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9');
    }
}
