// 文件: AdvancedOptionsActivity.java
package com.example.empty_news.profile.settime;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import java.util.Calendar;

public class AdvancedOptionsActivity extends Activity {
    private boolean dailyAlarmEnabled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(android.graphics.Color.WHITE);

        Button toggleAlarmButton = new Button(this);
        toggleAlarmButton.setText("定时提醒");
        toggleAlarmButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // 加载保存的闹钟状态
        dailyAlarmEnabled = getSharedPreferences(pay.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(pay.DAILY_ALARM_ENABLED_KEY, false);
        toggleAlarmButton.setText("定时提醒: " + (dailyAlarmEnabled ? "已开启" : "已关闭"));

        toggleAlarmButton.setOnClickListener(v -> {
            dailyAlarmEnabled = !dailyAlarmEnabled;
            toggleAlarmButton.setText("定时提醒: " + (dailyAlarmEnabled ? "已开启" : "已关闭"));

            SharedPreferences.Editor editor = getSharedPreferences(pay.PREFS_NAME, Context.MODE_PRIVATE).edit();
            editor.putBoolean(pay.DAILY_ALARM_ENABLED_KEY, dailyAlarmEnabled);
            editor.apply();

            if (dailyAlarmEnabled) {
                setDailyAlarm();
            } else {
                cancelDailyAlarm();
            }
        });

        mainLayout.addView(toggleAlarmButton);
        setContentView(mainLayout);
    }

    private void setDailyAlarm() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 9); // 设置为上午9点
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_MONTH, 1); // 如果已过今天的时间，则设置为明天
        }

        // 使用精确的重复闹钟
        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }

    private void cancelDailyAlarm() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }
}