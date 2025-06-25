package com.example.empty_news.a;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.MainActivity;
import com.example.empty_news.R;
import com.example.empty_news.a.tech.hub;
import com.example.empty_news.a.tech.repo;
import com.example.empty_news.a.tech.techbook;
import com.example.empty_news.source.bang;
import com.example.empty_news.source.so;

public class three extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.three);

        // 如果需要动态修改文字内容，可以在这里操作
        TextView textLine2 = findViewById(R.id.textLine2);
        TextView textLine3 = findViewById(R.id.textLine3);
        TextView textLine4 = findViewById(R.id.textLine4);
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
                    Intent intent = new Intent(three.this, techbook.class);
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
                    Intent intent = new Intent(three.this, hub.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View toolButton = findViewById(R.id.textLine7);

        // 设置点击事件
        if (toolButton != null) {
            toolButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(three.this, all.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View linkButton = findViewById(R.id.textLine8);

        // 设置点击事件
        if (linkButton != null) {
            linkButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(three.this, link.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }
    }
}