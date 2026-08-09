package com.example.SmartAgroTransport.utils;

import android.content.Context;
import com.google.android.material.textfield.TextInputEditText;
import com.sardari.daterangepicker.dialog.DatePickerDialog;
import com.sardari.daterangepicker.customviews.DateRangeCalendarView;
import com.sardari.daterangepicker.utils.PersianCalendar;

import android.app.AlertDialog;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class PersianDateHelper {

    /**
     * دریافت تاریخ امروز به صورت شمسی (yyyy/MM/dd)
     */
    public static String getCurrentPersianDate() {
        PersianCalendar persianCalendar = new PersianCalendar();
        return persianCalendar.getPersianShortDate();
    }

    /**
     * نمایش دیالوگ انتخاب تاریخ (Grid View) اثر علی سرداری
     */
    public static void showPersianDatePicker(Context context, TextInputEditText target) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(context);
        datePickerDialog.setSelectionMode(DateRangeCalendarView.SelectionMode.Single);
        datePickerDialog.setDisableDaysAgo(false); // اجازه انتخاب تاریخ‌های گذشته

        // تنظیم حداقل تاریخ قابل انتخاب به سال‌ها قبل
        PersianCalendar minDate = new PersianCalendar();
        minDate.setPersianDate(1300, 0, 1);
        datePickerDialog.setMinDate(minDate);

        // تنظیم تاریخ فعلی اگر متنی از قبل وجود دارد
        PersianCalendar preSelectedDate = null;
        if (target.getText() != null && !target.getText().toString().isEmpty()) {
            preSelectedDate = parsePersianDate(target.getText().toString());
            if (preSelectedDate != null) {
                datePickerDialog.setCurrentDate(preSelectedDate);
            }
        }

        // لیسنر برای انتخاب تاریخ
        datePickerDialog.setOnSingleDateSelectedListener(date -> {
            target.setText(date.getPersianShortDate());
        });

        datePickerDialog.showDialog();

        // هک برای هایلایت کردن تاریخ از قبل انتخاب شده
        if (preSelectedDate != null) {
            try {
                // دسترسی به فیلد calendar در DatePickerDialog
                Field calendarField = DatePickerDialog.class.getDeclaredField("calendar");
                calendarField.setAccessible(true);
                DateRangeCalendarView calendarView = (DateRangeCalendarView) calendarField.get(datePickerDialog);

                if (calendarView != null) {
                    // دسترسی به فیلد selectedCal در DateRangeCalendarView
                    Field selectedCalField = DateRangeCalendarView.class.getDeclaredField("selectedCal");
                    selectedCalField.setAccessible(true);
                    selectedCalField.set(calendarView, preSelectedDate);

                    // همچنین تنظیم فیلد date در خودِ DatePickerDialog برای زمانی که کاربر بدون تغییر تایید می‌زند
                    Field dateField = DatePickerDialog.class.getDeclaredField("date");
                    dateField.setAccessible(true);
                    dateField.set(datePickerDialog, preSelectedDate);

                    // بازخوانی تقویم برای اعمال هایلایت
                    calendarView.build();
                }

                // اضافه کردن نویگیشن سریع سال و اسکرول ماهانه
                setupQuickNavigation(context, calendarView);
                setupSwipeNavigation(context, calendarView);

            } catch (Exception ignored) {
            }
        } else {
            // حتی اگر تاریخی ست نشده، نویگیشن سریع را برای دیالوگ خالی هم فعال کن
            try {
                Field calendarField = DatePickerDialog.class.getDeclaredField("calendar");
                calendarField.setAccessible(true);
                DateRangeCalendarView calendarView = (DateRangeCalendarView) calendarField.get(datePickerDialog);
                if (calendarView != null) {
                    setupQuickNavigation(context, calendarView);
                    setupSwipeNavigation(context, calendarView);
                }
            } catch (Exception ignored) {}
        }
    }

    private static PersianCalendar parsePersianDate(String dateString) {
        try {
            // تبدیل اعداد فارسی به انگلیسی برای جلوگیری از خطای پارس
            String englishDate = dateString.replace('۰', '0').replace('۱', '1').replace('۲', '2')
                    .replace('۳', '3').replace('۴', '4').replace('۵', '5').replace('۶', '6')
                    .replace('۷', '7').replace('۸', '8').replace('۹', '9');

            String[] parts = englishDate.split("/");
            if (parts.length == 3) {
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1; // تبدیل ماه ۱-۱۲ به ۰-۱۱
                int day = Integer.parseInt(parts[2]);

                PersianCalendar pCal = new PersianCalendar();
                pCal.setPersianDate(year, month, day);
                return pCal;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void setupQuickNavigation(Context context, DateRangeCalendarView calendarView) {
        try {
            // ۱. کلیک روی عنوان یا کل هدر برای انتخاب مستقیم سال
            Field titleField = DateRangeCalendarView.class.getDeclaredField("tvYearTitle");
            titleField.setAccessible(true);
            View titleView = (View) titleField.get(calendarView);

            Field georgianTitleField = DateRangeCalendarView.class.getDeclaredField("tvYearGeorgianTitle");
            georgianTitleField.setAccessible(true);
            View georgianTitleView = (View) georgianTitleField.get(calendarView);

            Field headerField = DateRangeCalendarView.class.getDeclaredField("rlHeaderCalendar");
            headerField.setAccessible(true);
            View headerView = (View) headerField.get(calendarView);

            View.OnClickListener yearPickerListener = v -> showYearPicker(context, calendarView);

            if (titleView != null) {
                titleView.setClickable(true);
                titleView.setOnClickListener(yearPickerListener);
            }
            if (georgianTitleView != null) {
                georgianTitleView.setClickable(true);
                georgianTitleView.setOnClickListener(yearPickerListener);
            }
            if (headerView != null) {
                headerView.setClickable(true);
                headerView.setOnClickListener(yearPickerListener);
            }

            // ۲. لانگ کلیک روی فلش‌ها برای پرش ۱ ساله
            Field navLeftField = DateRangeCalendarView.class.getDeclaredField("imgVNavLeft");
            navLeftField.setAccessible(true);
            View navLeft = (View) navLeftField.get(calendarView);
            if (navLeft != null) {
                navLeft.setOnLongClickListener(v -> {
                    jumpYear(calendarView, 1);
                    return true;
                });
            }

            Field navRightField = DateRangeCalendarView.class.getDeclaredField("imgVNavRight");
            navRightField.setAccessible(true);
            View navRight = (View) navRightField.get(calendarView);
            if (navRight != null) {
                navRight.setOnLongClickListener(v -> {
                    jumpYear(calendarView, -1);
                    return true;
                });
            }
        } catch (Exception ignored) {
        }
    }

    private static void showYearPicker(Context context, DateRangeCalendarView calendarView) {
        try {
            Field currentMonthField = DateRangeCalendarView.class.getDeclaredField("currentCalendarMonth");
            currentMonthField.setAccessible(true);
            PersianCalendar currentMonth = (PersianCalendar) currentMonthField.get(calendarView);

            if (currentMonth == null) return;

            // ایجاد جدول سال‌ها
            GridView gridView = new GridView(context);
            gridView.setNumColumns(4);
            gridView.setPadding(20, 20, 20, 20);
            gridView.setVerticalSpacing(10);
            gridView.setHorizontalSpacing(10);

            final List<String> years = new ArrayList<>();
            for (int i = 1350; i <= 1450; i++) {
                years.add(String.valueOf(i));
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, years);
            gridView.setAdapter(adapter);

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle("انتخاب سال شمسی")
                    .setView(gridView)
                    .create();

            gridView.setOnItemClickListener((parent, view, position, id) -> {
                try {
                    int selectedYear = Integer.parseInt(years.get(position));
                    currentMonth.setPersianYear(selectedYear);
                    refreshCalendar(calendarView, currentMonth);
                    dialog.dismiss();
                } catch (Exception ignored) {}
            });

            dialog.show();

            // اسکرول به سال فعلی
            int currentYearIndex = years.indexOf(String.valueOf(currentMonth.getPersianYear()));
            if (currentYearIndex != -1) {
                gridView.setSelection(currentYearIndex);
            }

        } catch (Exception ignored) {
        }
    }

    private static void jumpYear(DateRangeCalendarView calendarView, int offset) {
        try {
            Field currentMonthField = DateRangeCalendarView.class.getDeclaredField("currentCalendarMonth");
            currentMonthField.setAccessible(true);
            PersianCalendar currentMonth = (PersianCalendar) currentMonthField.get(calendarView);

            if (currentMonth != null) {
                currentMonth.setPersianYear(currentMonth.getPersianYear() + offset);
                refreshCalendar(calendarView, currentMonth);
            }
        } catch (Exception ignored) {
        }
    }

    private static void refreshCalendar(DateRangeCalendarView calendarView, PersianCalendar month) throws Exception {
        invokeMethod(calendarView, "drawCalendarForMonth", month);
    }

    private static void setupSwipeNavigation(Context context, DateRangeCalendarView calendarView) {
        GestureDetector detector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                // تشخیص اسکرول افقی با آستانه ۱۰۰ پیکسل
                if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 100 && Math.abs(velocityX) > 100) {
                    if (diffX > 0) {
                        // اسکرول به راست -> ماه قبل
                        invokeMethod(calendarView, "prevMonth");
                    } else {
                        // اسکرول به چپ -> ماه بعد
                        invokeMethod(calendarView, "nextMonth");
                    }
                    return true;
                }
                return false;
            }
        });

        View.OnTouchListener touchListener = (v, event) -> {
            detector.onTouchEvent(event);
            return false; // اجازه بده رویداد به لایه‌های زیرین برای کلیک برسد
        };

        // اعمال لیسنر به کل لایه تقویم و بخش‌های داخلی آن
        calendarView.setOnTouchListener(touchListener);
        try {
            Field headerField = DateRangeCalendarView.class.getDeclaredField("rlHeaderCalendar");
            headerField.setAccessible(true);
            View header = (View) headerField.get(calendarView);
            if (header != null) header.setOnTouchListener(touchListener);

            Field daysField = DateRangeCalendarView.class.getDeclaredField("llDaysContainer");
            daysField.setAccessible(true);
            ViewGroup daysContainer = (ViewGroup) daysField.get(calendarView);
            if (daysContainer != null) {
                daysContainer.setOnTouchListener(touchListener);
                // اعمال به ردیف‌ها برای اطمینان از دریافت رویداد اسکرول روی روزها
                for (int i = 0; i < daysContainer.getChildCount(); i++) {
                    daysContainer.getChildAt(i).setOnTouchListener(touchListener);
                }
            }
        } catch (Exception ignored) {}
    }

    private static void invokeMethod(Object obj, String methodName, Object... args) {
        try {
            Class<?>[] argTypes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                argTypes[i] = args[i].getClass();
                // اصلاح برای کلاس‌های مشتق شده (مانند GregorianCalendar برای PersianCalendar)
                if (args[i] instanceof PersianCalendar) argTypes[i] = PersianCalendar.class;
            }
            Method method = obj.getClass().getDeclaredMethod(methodName, argTypes);
            method.setAccessible(true);
            method.invoke(obj, args);
        } catch (Exception ignored) {
            // تلاش مجدد بدون پارامتر اگر متد بدون پارامتر مد نظر بود
            try {
                Method method = obj.getClass().getDeclaredMethod(methodName);
                method.setAccessible(true);
                method.invoke(obj);
            } catch (Exception ignored2) {}
        }
    }

    /**
     * تبدیل تاریخ میلادی به شمسی (در صورت نیاز به محاسبات داخلی)
     * این متد فعلاً به صورت ایزوله باقی می‌ماند تا اگر کدهای قدیمی به آن وابسته هستند، خطا ندهند.
     */
    public static int[] gregorianToPersian(int gy, int gm, int gd) {
        int jy = (gy <= 1600) ? 0 : 979;
        gy -= (gy <= 1600) ? 621 : 1600;
        int gy2 = (gm > 2) ? (gy + 1) : gy;
        int days = (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100)
                + ((gy2 + 399) / 400) - 80 + gd
                + new int[]{0,31,59,90,120,151,181,212,243,273,304,334}[gm - 1];

        jy += 33 * (days / 12053);
        days %= 12053;
        jy += 4 * (days / 1461);
        days %= 1461;
        if (days > 365) {
            jy += (days - 1) / 365;
            days = (days - 1) % 365;
        }

        int jm = (days < 186) ? 1 + days / 31 : 7 + (days - 186) / 30;
        int jd = 1 + ((days < 186) ? (days % 31) : ((days - 186) % 30));

        return new int[]{jy, jm, jd};
    }
}
