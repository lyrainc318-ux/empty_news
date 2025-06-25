package com.example.empty_news.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.empty_news.R;
import com.example.empty_news.video.video;

public class future extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 设置布局
        setContentView(R.layout.future);

        // 查找id为account的控件
        View videoButton = findViewById(R.id.video);

        // 设置点击事件
        if (videoButton != null) {
            videoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, video.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View aiButton = findViewById(R.id.ai);

        // 设置点击事件
        if (aiButton != null) {
            aiButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, com.example.empty_news.ai.list.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View clubButton = findViewById(R.id.club);

        // 设置点击事件
        if (clubButton != null) {
            clubButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, com.example.empty_news.fu.club.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View groupButton = findViewById(R.id.group);

        // 设置点击事件
        if (groupButton != null) {
            groupButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, com.example.empty_news.fu.group.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View sButton = findViewById(R.id.shop);

        // 设置点击事件
        if (sButton != null) {
            sButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, com.example.empty_news.fu.shop.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View lButton = findViewById(R.id.look);

        // 设置点击事件
        if (lButton != null) {
            lButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(future.this, com.example.empty_news.fu.look.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }
    }
}
