package com.example.empty_news.acc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.empty_news.R;

public class ac extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 设置布局
        setContentView(R.layout.ac);

        // 查找id为account的控件
        View chButton = findViewById(R.id.ch);

        // 设置点击事件
        if (chButton != null) {
            chButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(ac.this, ch.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View mButton = findViewById(R.id.m);

        // 设置点击事件
        if (mButton != null) {
            mButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(ac.this, m.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }
    }
}
