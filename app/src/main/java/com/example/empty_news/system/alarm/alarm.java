package com.example.empty_news.system.alarm;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import java.util.Calendar;

import com.example.empty_news.system.alarm.AlarmReceiver;

public class alarm extends Activity {

    private TimePicker timePicker;
    private TextView countdownTextView;
    private Button setAlarmButton;
    private Button startCountdownButton;
    private AlarmManager alarmManager;
    private int countdownSeconds = 0;
    private boolean isCountdownRunning = false;
    private Thread countdownThread;

    // 添加成员变量来保存布局和输入框的引用
    private LinearLayout mainLayout;
    private EditText countdownEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // 主布局
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(android.graphics.Color.WHITE);

        // 时间选择器
        timePicker = new TimePicker(this);
        timePicker.setIs24HourView(true);
        LinearLayout.LayoutParams timePickerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        timePicker.setLayoutParams(timePickerParams);

        // 设置闹钟按钮
        setAlarmButton = new Button(this);
        setAlarmButton.setText("设置闹钟");
        setAlarmButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        setAlarmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setAlarm();
            }
        });

        // 倒计时秒数输入
        countdownEditText = new EditText(this);
        countdownEditText.setHint("输入倒计时秒数");
        countdownEditText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams editTextParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        editTextParams.setMargins(50, 20, 50, 10);
        countdownEditText.setLayoutParams(editTextParams);

        // 开始倒计时按钮
        startCountdownButton = new Button(this);
        startCountdownButton.setText("开始倒计时");
        startCountdownButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        startCountdownButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    countdownSeconds = Integer.parseInt(countdownEditText.getText().toString());
                    if (countdownSeconds > 0) {
                        startCountdown();
                    } else {
                        Toast.makeText(alarm.this, "请输入大于0的数字", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(alarm.this, "请输入有效数字", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 倒计时显示文本
        countdownTextView = new TextView(this);
        countdownTextView.setText("倒计时: 00:00:00");
        countdownTextView.setTextSize(24);
        countdownTextView.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        textParams.setMargins(50, 20, 50, 10);
        countdownTextView.setLayoutParams(textParams);

        // 添加到主布局
        mainLayout.addView(timePicker);
        mainLayout.addView(setAlarmButton);
        mainLayout.addView(countdownEditText);
        mainLayout.addView(startCountdownButton);
        mainLayout.addView(countdownTextView);

        setContentView(mainLayout);
    }

    private void setAlarm() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
        calendar.set(Calendar.MINUTE, timePicker.getMinute());
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                pendingIntent
        );

        Toast.makeText(this, "闹钟已设置: " + timePicker.getHour() + ":" + String.format("%02d", timePicker.getMinute()), Toast.LENGTH_LONG).show();
    }

    private void startCountdown() {
        if (isCountdownRunning) {
            // 如果正在运行，停止当前倒计时
            isCountdownRunning = false;
            if (countdownThread != null) {
                countdownThread.interrupt();
            }
        }

        isCountdownRunning = true;
        startCountdownButton.setText("停止倒计时");
        startCountdownButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopCountdown();
            }
        });

        countdownThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (countdownSeconds > 0 && !Thread.currentThread().isInterrupted()) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            int hours = countdownSeconds / 3600;
                            int minutes = (countdownSeconds % 3600) / 60;
                            int seconds = countdownSeconds % 60;
                            countdownTextView.setText("倒计时: " + String.format("%02d:%02d:%02d", hours, minutes, seconds));
                        }
                    });

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    countdownSeconds--;
                }

                if (countdownSeconds <= 0) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            countdownTextView.setText("倒计时结束!");
                            Toast.makeText(alarm.this, "倒计时结束!", Toast.LENGTH_LONG).show();
                            stopCountdown();
                        }
                    });
                }
            }
        });
        countdownThread.start();
    }

    private void stopCountdown() {
        isCountdownRunning = false;
        if (countdownThread != null) {
            countdownThread.interrupt();
        }
        startCountdownButton.setText("开始倒计时");
        startCountdownButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 直接使用成员变量引用
                try {
                    if (countdownEditText != null) {
                        countdownSeconds = Integer.parseInt(countdownEditText.getText().toString());
                        if (countdownSeconds > 0) {
                            startCountdown();
                        } else {
                            Toast.makeText(alarm.this, "请输入大于0的数字", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(alarm.this, "无法找到输入框", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(alarm.this, "请输入有效数字", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}