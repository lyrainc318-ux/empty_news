package com.example.empty_news.system;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class calendar extends Activity {

    private Calendar currentCalendar = Calendar.getInstance();
    private Calendar selectedDate = Calendar.getInstance();
    private TextView monthYearTextView;
    private TableLayout calendarTable;
    private SimpleDateFormat monthYearFormat = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
    private SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createMainLayout());
    }

    private View createMainLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(16, 32, 16, 16);
        // 设置背景颜色为白色
        mainLayout.setBackgroundColor(Color.WHITE);

        // 标题栏
        LinearLayout headerLayout = createHeaderLayout();
        mainLayout.addView(headerLayout);

        // 日历表格
        calendarTable = createCalendarTable();
        mainLayout.addView(calendarTable);

        updateCalendarView();
        return mainLayout;
    }

    private LinearLayout createHeaderLayout() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        // 设置标题栏背景为白色
        header.setBackgroundColor(Color.WHITE);

        ImageButton prevButton = new ImageButton(this);
        prevButton.setImageResource(android.R.drawable.ic_media_rew);
        prevButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCalendarView();
        });
        header.addView(prevButton, new LinearLayout.LayoutParams(0, 100, 1));

        monthYearTextView = new TextView(this);
        monthYearTextView.setTextSize(18);
        monthYearTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        monthYearTextView.setLayoutParams(new LinearLayout.LayoutParams(0, 100, 2));
        // 设置标题文本背景为白色
        monthYearTextView.setBackgroundColor(Color.WHITE);
        header.addView(monthYearTextView);

        ImageButton nextButton = new ImageButton(this);
        nextButton.setImageResource(android.R.drawable.ic_media_ff);
        nextButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCalendarView();
        });
        header.addView(nextButton, new LinearLayout.LayoutParams(0, 100, 1));

        return header;
    }

    private TableLayout createCalendarTable() {
        TableLayout table = new TableLayout(this);
        table.setLayoutParams(new TableLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        table.setStretchAllColumns(true);
        table.setShrinkAllColumns(true);
        // 设置表格背景为白色
        table.setBackgroundColor(Color.WHITE);

        // 星期标题行
        TableRow headerRow = new TableRow(this);
        String[] weekDays = {"日", "一", "二", "三", "四", "五", "六"};
        for (String day : weekDays) {
            TextView dayLabel = new TextView(this);
            dayLabel.setText(day);
            dayLabel.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            dayLabel.setTextSize(16);
            dayLabel.setPadding(8, 8, 8, 8);
            // 设置星期标题背景为白色
            dayLabel.setBackgroundColor(Color.WHITE);
            headerRow.addView(dayLabel);
        }
        table.addView(headerRow);
        return table;
    }

    private void updateCalendarView() {
        monthYearTextView.setText(monthYearFormat.format(currentCalendar.getTime()));
        calendarTable.removeViews(1, calendarTable.getChildCount() - 1); // 清除旧的日期行

        Calendar monthCalendar = (Calendar) currentCalendar.clone();
        monthCalendar.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sunday, 6=Saturday
        int daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        int currentDay = 1 - firstDayOfWeek;
        while (currentDay <= daysInMonth) {
            TableRow row = new TableRow(this);
            for (int col = 0; col < 7; col++) {
                TextView dayCell = new TextView(this);
                dayCell.setTextSize(16);
                dayCell.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                dayCell.setPadding(8, 16, 8, 16);

                if (currentDay > 0 && currentDay <= daysInMonth) {
                    final int dayValue = currentDay;
                    final Calendar dayCalendar = (Calendar) currentCalendar.clone();
                    dayCalendar.set(Calendar.DAY_OF_MONTH, dayValue);

                    dayCell.setText(String.valueOf(dayValue));
                    if (isToday(dayCalendar)) {
                        dayCell.setBackgroundColor(0xFF4CAF50); // 今天背景色
                        dayCell.setTextColor(0xFFFFFFFF);
                    } else if (isSelectedDate(dayCalendar)) {
                        dayCell.setBackgroundColor(0xFF2196F3); // 选中日期背景色
                        dayCell.setTextColor(0xFFFFFFFF);
                    } else {
                        dayCell.setBackgroundColor(Color.WHITE); // 普通日期背景色
                        dayCell.setTextColor(0xFF000000);
                    }

                    dayCell.setOnClickListener(v -> {
                        selectedDate = dayCalendar;
                        updateCalendarView(); // 重新绘制以更新选中状态
                        Toast.makeText(calendar.this,
                                "选中日期: " + dayFormat.format(dayCalendar.getTime()),
                                Toast.LENGTH_SHORT).show();
                    });
                } else {
                    dayCell.setText("");
                    dayCell.setBackgroundColor(Color.WHITE); // 空白单元格背景色
                }
                row.addView(dayCell);
                currentDay++;
            }
            calendarTable.addView(row);
        }
    }

    private boolean isToday(Calendar calendar) {
        Calendar today = Calendar.getInstance();
        return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }

    private boolean isSelectedDate(Calendar calendar) {
        if (selectedDate == null) return false;
        return calendar.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR);
    }
}