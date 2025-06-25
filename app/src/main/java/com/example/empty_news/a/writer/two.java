package com.example.empty_news.a.writer;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;
import com.example.empty_news.a.suggest;
import com.example.empty_news.message.chatactivity;

public class two extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.two);

        // 如果需要动态修改文字内容，可以在这里操作
        TextView textLine2 = findViewById(R.id.textLine2);
        TextView textLine3 = findViewById(R.id.textLine3);
        TextView textLine5 = findViewById(R.id.textLine5);

        // 示例：修改第三行文字
        // textLine3.setText("修改后的第三行内容");

        // 查找id为account的控件
        View twoButton = findViewById(R.id.textLine2);

        // 设置点击事件
        if (twoButton != null) {
            twoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(two.this, chatactivity.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View threeButton = findViewById(R.id.textLine3);

        // 设置点击事件
        if (threeButton != null) {
            threeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(two.this, platform.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View fiveButton = findViewById(R.id.textLine5);

        // 设置点击事件
        if (fiveButton != null) {
            fiveButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(two.this, novel.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View sixButton = findViewById(R.id.textLine6);

        // 设置点击事件
        if (sixButton != null) {
            sixButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(two.this, photo.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View nineButton = findViewById(R.id.textLine9);

        // 设置点击事件
        if (nineButton != null) {
            nineButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(two.this, nine.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }
    }
}