package com.example.empty_news.add;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;

public class search extends Activity {

    private EditText searchEditText;
    private int touchCount = 0;
    private Runnable resetTouchCountRunnable = new Runnable() {
        @Override
        public void run() {
            touchCount = 0;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局容器
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(Color.WHITE);

        // 创建搜索输入框
        searchEditText = new EditText(this);
        searchEditText.setHint("输入搜索内容");

        // 使用GradientDrawable设置圆角边框
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(Color.WHITE); // 背景颜色
        drawable.setCornerRadius(20); // 设置圆角半径
        drawable.setStroke(4, 0xFFD3D3D3); // 设置边框宽度和颜色 (2px宽度，浅灰色)
        searchEditText.setBackground(drawable);

        searchEditText.setPadding(32, 32, 32, 32); // 将内边距的上下部分增加一倍

        // 计算输入框宽度 (屏幕宽度的四分之三)
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int inputWidth = (int) (screenWidth * 0.75f);

        // 设置布局参数，将输入框放在容器中央 - 高度设置为固定值并增加一倍
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                inputWidth,
                120  // 原来使用 WRAP_CONTENT，现在设置为固定高度，比如120dp
        );
        params.gravity = android.view.Gravity.CENTER; // 设置为中央对齐
        searchEditText.setLayoutParams(params);

        // 添加输入框到容器
        container.addView(searchEditText);

        // 设置容器的触摸事件监听器用于双击检测
        container.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    touchCount++;
                    if (touchCount == 1) {
                        // 首次点击，启动延迟重置计数器
                        container.removeCallbacks(resetTouchCountRunnable);
                        container.postDelayed(resetTouchCountRunnable, 400); // 400ms内为双击时间窗口
                    } else if (touchCount == 2) {
                        // 第二次点击在时间窗口内，执行搜索
                        container.removeCallbacks(resetTouchCountRunnable);
                        performSearch();
                        touchCount = 0; // 重置计数器
                    }
                }
                return true; // 消费事件以防止EditText失去焦点
            }
        });

        // 设置视图为容器
        setContentView(container);
    }

    private void performSearch() {
        String query = searchEditText.getText().toString().trim();
        if (!TextUtils.isEmpty(query)) {
            // 构造必应搜索URL
            String searchUrl = "https://www.bing.com/search?q=" + Uri.encode(query);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
            startActivity(intent);
        }
    }
}