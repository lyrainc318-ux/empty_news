package com.example.empty_news.a;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

public class link extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主容器
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(Color.WHITE);  // 添加这行设置白色背景

        // 创建展示框
        TextView displayBox = new TextView(this);
        displayBox.setText("Tap It");
        displayBox.setTextColor(Color.WHITE);
        displayBox.setTextSize(18);
        displayBox.setGravity(android.view.Gravity.CENTER);

        // 设置背景drawable
        GradientDrawable backgroundDrawable = new GradientDrawable();
        backgroundDrawable.setColor(Color.parseColor("#ADD8E6")); // 淡蓝色
        backgroundDrawable.setCornerRadius(20f); // 轻微圆角
        backgroundDrawable.setStroke(3, Color.parseColor("#87CEEB")); // 边框
        displayBox.setBackground(backgroundDrawable);

        // 设置边距
        int margin = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (60 * getResources().getDisplayMetrics().density)
        );
        layoutParams.setMargins(margin, margin, margin, margin);
        displayBox.setLayoutParams(layoutParams);

        // 设置点击事件
        displayBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard("pashpon@qq.com");
                // 不在展示框内显示邮箱，只复制到剪贴板
            }
        });

        container.addView(displayBox);
        setContentView(container);
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Text", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Text copied to clipboard", Toast.LENGTH_SHORT).show();
    }
}