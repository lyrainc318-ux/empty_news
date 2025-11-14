package com.example.empty_news.system;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class calendar extends Activity {

    private Calendar currentCalendar = Calendar.getInstance();
    private Calendar selectedDate = Calendar.getInstance();
    private TextView monthYearTextView;
    private TableLayout calendarTable;
    private SimpleDateFormat monthYearFormat = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
    private SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());

    // 节日数据：格式为 "yyyy-MM-dd" -> "节日名称"
    private Map<String, String> holidayMap = new HashMap<>();
    private boolean holidaysLoaded = false; // 标记节日数据是否已加载

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(createMainLayout());

        // 异步加载节日数据
        loadHolidaysFromNetwork();
    }

    // 从网络加载节日数据
    private void loadHolidaysFromNetwork() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                // 使用免费的节假日API（示例）
                String apiUrl = "https://timor.tech/api/holiday/year/" + currentCalendar.get(Calendar.YEAR);
                String response = fetchUrlContent(apiUrl);

                if (response != null) {
                    parseHolidayData(response);
                }

                handler.post(() -> {
                    holidaysLoaded = true;
                    updateCalendarView(); // 数据加载完成后更新日历
                });
            } catch (Exception e) {
                e.printStackTrace();
                // 加载失败时使用默认数据或显示错误信息
                handler.post(() -> {
                    Toast.makeText(calendar.this, "节日数据加载失败，使用默认数据", Toast.LENGTH_SHORT).show();
                    holidaysLoaded = true;
                    updateCalendarView();
                });
            }
        });
    }

    // 获取URL内容
    private String fetchUrlContent(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }
            reader.close();
            return response.toString();
        }
        return null;
    }

    // 解析节日数据
    private void parseHolidayData(String response) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONObject holidays = jsonObject.optJSONObject("holiday");

            if (holidays != null) {
                holidayMap.clear(); // 清空现有数据

                for (int i = 0; i < 12; i++) { // 遍历12个月
                    String month = String.format("%02d", i + 1);
                    JSONObject monthHolidays = holidays.optJSONObject(month);

                    if (monthHolidays != null) {
                        JSONArray keys = monthHolidays.names();
                        if (keys != null) {
                            for (int j = 0; j < keys.length(); j++) {
                                String day = keys.getString(j);
                                JSONObject dayInfo = monthHolidays.optJSONObject(day);

                                if (dayInfo != null) {
                                    String name = dayInfo.optString("name");
                                    String date = currentCalendar.get(Calendar.YEAR) + "-" + month + "-" + day;
                                    holidayMap.put(date, name);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 获取指定日期的节日名称
    private String getHolidayName(Calendar date) {
        String dateKey = String.format("%04d-%02d-%02d",
                date.get(Calendar.YEAR),
                date.get(Calendar.MONTH) + 1,
                date.get(Calendar.DAY_OF_MONTH));

        return holidayMap.get(dateKey);
    }

    // 获取节日详细信息
    private String getHolidayDetails(String holidayName) {
        switch (holidayName) {
            case "春节":
                return "春节，即农历新年，是中国最重要的传统节日之一，标志着新年的开始。春节历史悠久，承载着丰富的文化内涵和民族情感。";
            case "除夕":
                return "除夕是农历年的最后一天，又称大年三十，是中国人最重要的团圆日，家家户户都会聚在一起吃年夜饭，守岁迎新年。";
            case "国庆节":
                return "中华人民共和国国庆节，是中华人民共和国成立的纪念日，全国各族人民共同庆祝的重要节日。";
            case "劳动节":
                return "国际劳动节，又称五一国际劳动节，是全世界劳动人民共同拥有的节日，庆祝劳动者的贡献。";
            case "清明节":
                return "清明节是中国传统的祭祀节日，也是二十四节气之一，人们在这一天祭祖扫墓，踏青游玩。";
            case "端午节":
                return "端午节，又称端阳节，是为了纪念爱国诗人屈原而设立的传统节日，有吃粽子、赛龙舟等习俗。";
            case "中秋节":
                return "中秋节是中国传统节日，以月圆象征人团圆，有赏月、吃月饼等传统习俗，寓意团圆美满。";
            case "元旦":
                return "元旦是公历新年的第一天，标志着新一年的开始，是全球性的庆祝节日。";
            case "妇女节":
                return "国际劳动妇女节，又称三八妇女节，是世界各国妇女为争取和平、平等、发展而斗争的节日。";
            case "儿童节":
                return "国际儿童节，是保障世界各国儿童的生存权、保健权和受教育权，改善儿童的生活的节日。";
            default:
                return holidayName + "是中国的传统节日，具有深厚的文化底蕴和丰富的庆祝活动。";
        }
    }

    // 获取节日具体日期
    private String getHolidayDate(Calendar date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.getDefault());
        return sdf.format(date.getTime());
    }

    // 获取节日假期天数
    private int getHolidayDuration(String holidayName) {
        switch (holidayName) {
            case "春节":
                return 7; // 示例：春节7天假
            case "国庆节":
                return 7; // 示例：国庆7天假
            case "劳动节":
                return 3; // 示例：劳动节3天假
            case "清明节":
                return 3; // 示例：清明节3天假
            case "端午节":
                return 3; // 示例：端午节3天假
            case "中秋节":
                return 3; // 示例：中秋节3天假
            default:
                return 1; // 默认1天
        }
    }

    // 计算到节日的倒计时（天数）
    private long getDaysUntilHoliday(Calendar holidayDate) {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        long diffInMillis = holidayDate.getTimeInMillis() - today.getTimeInMillis();
        long diffInDays = diffInMillis / (24 * 60 * 60 * 1000);
        return diffInDays >= 0 ? diffInDays : 0;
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

        // 初始更新日历视图（可能显示加载状态）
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
            loadHolidaysForNewYear(); // 切换年份时重新加载节日数据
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
            loadHolidaysForNewYear(); // 切换年份时重新加载节日数据
            updateCalendarView();
        });
        header.addView(nextButton, new LinearLayout.LayoutParams(0, 100, 1));

        return header;
    }

    // 切换年份时加载对应年份的节日数据
    private void loadHolidaysForNewYear() {
        if (currentCalendar.get(Calendar.YEAR) != getLoadedYear()) {
            holidaysLoaded = false;
            loadHolidaysFromNetwork();
        }
    }

    // 获取当前加载的年份（这里简化处理，实际可能需要更精确的跟踪）
    private int getLoadedYear() {
        return currentCalendar.get(Calendar.YEAR);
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
                dayCell.setTextSize(14); // 稍微调整字体大小以适应节日名称
                dayCell.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                dayCell.setPadding(8, 8, 8, 8); // 调整内边距

                if (currentDay > 0 && currentDay <= daysInMonth) {
                    final int dayValue = currentDay;
                    final Calendar dayCalendar = (Calendar) currentCalendar.clone();
                    dayCalendar.set(Calendar.DAY_OF_MONTH, dayValue);

                    // 检查是否是节日
                    String holidayName = getHolidayName(dayCalendar);
                    String dayText = String.valueOf(dayValue);

                    if (holidaysLoaded && holidayName != null) {
                        // 如果是节日，显示节日名称
                        dayCell.setText(dayText + "\n" + holidayName);
                        // 节日用红色背景
                        dayCell.setBackgroundColor(0xFFFFE6E6); // 淡红色背景
                        dayCell.setTextColor(0xFFFF0000); // 红色文字

                        // 设置点击监听器，跳转到节日详情页面
                        dayCell.setOnClickListener(v -> {
                            selectedDate = dayCalendar;
                            updateCalendarView(); // 重新绘制以更新选中状态
                            openHolidayDetailPage(holidayName, dayCalendar);
                        });
                    } else if (!holidaysLoaded) {
                        // 数据未加载完成时显示加载状态
                        dayCell.setText(dayText + "\n(加载中)");
                        dayCell.setBackgroundColor(0xFFFFFFCC); // 淡黄色背景
                        dayCell.setTextColor(0xFF000000);
                    } else {
                        // 普通日期
                        dayCell.setText(dayText);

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
                            String toastMessage = "选中日期: " + dayFormat.format(dayCalendar.getTime());
                            if (holidayName != null) {
                                toastMessage += " (" + holidayName + ")";
                            }
                            Toast.makeText(calendar.this, toastMessage, Toast.LENGTH_SHORT).show();
                        });
                    }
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

    // 打开节日详情页面
    private void openHolidayDetailPage(String holidayName, Calendar holidayDate) {
        Intent intent = new Intent(calendar.this, HolidayDetailActivity.class);
        intent.putExtra("HOLIDAY_NAME", holidayName);
        intent.putExtra("HOLIDAY_DATE", getHolidayDate(holidayDate));
        intent.putExtra("HOLIDAY_DURATION", getHolidayDuration(holidayName));
        intent.putExtra("DAYS_UNTIL_HOLIDAY", getDaysUntilHoliday(holidayDate));
        intent.putExtra("HOLIDAY_DETAILS", getHolidayDetails(holidayName));
        startActivity(intent);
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

    // 节日详情页面Activity
    public static class HolidayDetailActivity extends Activity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            // 创建白色背景的主布局
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);
            layout.setBackgroundColor(Color.WHITE);

            // 获取传递的数据
            String holidayName = getIntent().getStringExtra("HOLIDAY_NAME");
            String holidayDate = getIntent().getStringExtra("HOLIDAY_DATE");
            int holidayDuration = getIntent().getIntExtra("HOLIDAY_DURATION", 1);
            long daysUntilHoliday = getIntent().getLongExtra("DAYS_UNTIL_HOLIDAY", 0);
            String holidayDetails = getIntent().getStringExtra("HOLIDAY_DETAILS");

            // 节日标题
            TextView titleTextView = new TextView(this);
            titleTextView.setText(holidayName);
            titleTextView.setTextSize(24);
            titleTextView.setTextColor(Color.BLACK);
            titleTextView.setPadding(0, 0, 0, 24);
            layout.addView(titleTextView);

            // 具体日期
            TextView dateTextView = new TextView(this);
            dateTextView.setText("具体日期: " + holidayDate);
            dateTextView.setTextSize(16);
            dateTextView.setTextColor(Color.BLACK);
            dateTextView.setPadding(0, 0, 0, 16);
            layout.addView(dateTextView);

            // 放假天数
            TextView durationTextView = new TextView(this);
            durationTextView.setText("放假天数: " + holidayDuration + "天");
            durationTextView.setTextSize(16);
            durationTextView.setTextColor(Color.BLACK);
            durationTextView.setPadding(0, 0, 0, 16);
            layout.addView(durationTextView);

            // 倒计时
            TextView countdownTextView = new TextView(this);
            if (daysUntilHoliday > 0) {
                countdownTextView.setText("倒计时: 还有" + daysUntilHoliday + "天");
            } else {
                countdownTextView.setText("倒计时: 今天就是" + holidayName + "！");
            }
            countdownTextView.setTextSize(16);
            countdownTextView.setTextColor(Color.BLACK);
            countdownTextView.setPadding(0, 0, 0, 16);
            layout.addView(countdownTextView);

            // 节日介绍
            TextView detailsTextView = new TextView(this);
            detailsTextView.setText("节日介绍: " + holidayDetails);
            detailsTextView.setTextSize(16);
            detailsTextView.setTextColor(Color.BLACK);
            detailsTextView.setPadding(0, 0, 0, 16);
            detailsTextView.setLineSpacing(8, 1.2f); // 设置行间距
            layout.addView(detailsTextView);

            // 返回按钮
            Button backButton = new Button(this);
            backButton.setText("返回");
            backButton.setOnClickListener(v -> finish());
            layout.addView(backButton);

            setContentView(layout);
        }
    }
}