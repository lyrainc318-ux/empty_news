// 文件: pay.java
package com.example.empty_news.profile.settime;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class pay extends Activity {
    // 将常量设为 public static 以便其他类访问
    public static final String PREFS_NAME = "ClickCounterPrefs";
    public static final String COUNT_KEY = "count";
    public static final String LAST_CLICK_DATE_KEY = "lastClickDate";
    public static final String DAILY_ALARM_ENABLED_KEY = "dailyAlarmEnabled";
    public static final String ALARM_HOUR_KEY = "alarmHour"; // 新增
    public static final String ALARM_MINUTE_KEY = "alarmMinute"; // 新增
    public static final int NOTIFICATION_ID = 1001;
    public static final String CHANNEL_ID = "daily_reminder_channel";

    private TextView countTextView;
    private int currentCount = 0;
    private Button advancedOptionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createNotificationChannel();

        // 创建主布局
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.WHITE);

        // 创建一个权重为1的占位布局，用于将圆形推到中间
        LinearLayout topSpacer = new LinearLayout(this);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f // 1份权重
        ));

        // 创建一个容器来水平和垂直居中圆形
        FrameLayout circleFrame = new FrameLayout(this);
        circleFrame.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f // 1份权重，与top和bottom各占1份，使中间的圆形居中
        ));

        // 创建圆形视图
        int circleSize = getResources().getDisplayMetrics().widthPixels / 3;
        CircleView circleView = new CircleView(this);
        FrameLayout.LayoutParams circleParams = new FrameLayout.LayoutParams(
                circleSize,
                circleSize
        );
        circleParams.gravity = android.view.Gravity.CENTER; // 在FrameLayout中居中
        circleView.setLayoutParams(circleParams);

        // 创建数字显示的TextView
        countTextView = new TextView(this);
        countTextView.setText("0");
        countTextView.setTextColor(Color.WHITE);
        countTextView.setTextSize(30);
        countTextView.setGravity(android.view.Gravity.CENTER);

        // 将TextView添加到圆形视图内部
        circleView.addView(countTextView);

        // 为圆形视图设置点击监听器
        circleView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleCircleClick();
            }
        });

        // 将圆形添加到FrameLayout
        circleFrame.addView(circleView);

        // 创建一个权重为1的占位布局，用于将圆形推到中间
        LinearLayout bottomSpacer = new LinearLayout(this);
        bottomSpacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f // 1份权重
        ));

        // 创建底部按钮
        advancedOptionsButton = new Button(this);
        advancedOptionsButton.setText("高级选项");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        buttonParams.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        buttonParams.setMargins(0, 50, 0, 0);
        advancedOptionsButton.setLayoutParams(buttonParams);

        advancedOptionsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(pay.this, AdvancedOptionsActivity.class);
                startActivity(intent);
            }
        });

        // 将所有组件添加到主布局
        mainLayout.addView(topSpacer);
        mainLayout.addView(circleFrame);
        mainLayout.addView(bottomSpacer);
        mainLayout.addView(advancedOptionsButton);

        setContentView(mainLayout);

        loadData();
    }

    private void handleCircleClick() {
        Calendar calendar = Calendar.getInstance();
        String currentDate = calendar.get(Calendar.YEAR) + "-" +
                (calendar.get(Calendar.MONTH) + 1) + "-" +
                calendar.get(Calendar.DAY_OF_MONTH);

        String lastClickDate = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(LAST_CLICK_DATE_KEY, "");

        if (!currentDate.equals(lastClickDate)) {
            currentCount += 5;
            countTextView.setText(String.valueOf(currentCount));

            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
            editor.putInt(COUNT_KEY, currentCount);
            editor.putString(LAST_CLICK_DATE_KEY, currentDate);
            editor.apply();

            Toast.makeText(this, "签到成功！数字已增加5。", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "今天已经签到过了！", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentCount = prefs.getInt(COUNT_KEY, 0);
        countTextView.setText(String.valueOf(currentCount));
        // 也可以加载其他数据，如闹钟状态等，但主页面不需要显示这些
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Daily Reminder Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Channel for daily reminder notifications");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    // 自定义圆形视图
    public static class CircleView extends FrameLayout {
        private Paint paint;

        public CircleView(Context context) {
            super(context);
            init();
        }

        private void init() {
            paint = new Paint();
            paint.setAntiAlias(true); // 抗锯齿
            paint.setColor(Color.BLUE); // 设置圆形颜色
            setWillNotDraw(false); // 允许调用onDraw
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            // 绘制一个填充的蓝色圆形
            int width = getWidth();
            int height = getHeight();
            int radius = Math.min(width, height) / 2;
            canvas.drawCircle(width / 2f, height / 2f, radius, paint);
        }
    }
}