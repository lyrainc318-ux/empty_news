package com.example.empty_news.desktop;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class keys extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        layout.setBackgroundColor(Color.WHITE); // 设置背景为纯白色
        layout.setGravity(Gravity.CENTER); // 内容居中

        // 创建提示文本
        TextView textView = new TextView(this);
        textView.setTextSize(18);
        textView.setGravity(Gravity.CENTER); // 文本居中
        textView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // 创建密码输入框
        EditText editText = new EditText(this);
        editText.setHint("keys");
        editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        editText.setLayoutParams(new LinearLayout.LayoutParams(
                400, // 固定宽度以更好地控制居中
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        editText.setBackground(null); // 移除下划线
        editText.setGravity(Gravity.CENTER); // 输入框内容居中

        // 添加文本监听器，当输入正确时自动跳转
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if ("2929".equals(input)) {
                    // 密码正确，跳转到 profile 包下的 SetActivity
                    Intent intent = new Intent(keys.this, com.example.empty_news.profile.set.class);
                    startActivity(intent);
                    finish(); // 关闭当前 Activity
                }
            }
        });

        // 将组件添加到布局中（居中对齐）
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER; // 组件居中
        params.setMargins(0, 20, 0, 20); // 添加垂直间距

        textView.setLayoutParams(params);
        layout.addView(textView);
        layout.addView(editText);

        // 设置布局为当前 Activity 的视图
        setContentView(layout);
    }
}