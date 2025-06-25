package com.example.empty_news.web;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.MainActivity;
import com.example.empty_news.R;
import com.example.empty_news.a.news;
import com.example.empty_news.a.qita;
import com.example.empty_news.ai.list;
import com.example.empty_news.bottomline.HotFragment;
import com.example.empty_news.fu.club;
import com.example.empty_news.fu.group;
import com.example.empty_news.kit.notice;
import com.example.empty_news.org.sao;
import com.example.empty_news.source.bang;
import com.example.empty_news.source.so;
import com.example.empty_news.video.video;

public class web extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.webit);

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
                    Intent intent = new Intent(web.this, kinds.class);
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
                    Intent intent = new Intent(web.this, news.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View fourButton = findViewById(R.id.textLine4);

        // 设置点击事件
        if (fourButton != null) {
            fourButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(web.this, product.class);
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
                    Intent intent = new Intent(web.this, club.class);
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
                    Intent intent = new Intent(web.this, info.class);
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
                    Intent intent = new Intent(web.this, list.class);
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
                    Intent intent = new Intent(web.this, com.example.empty_news.acc.m.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View qButton = findViewById(R.id.textLine9);

        // 设置点击事件
        if (qButton != null) {
            qButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(web.this, com.example.empty_news.profile.pay.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View qitaButton = findViewById(R.id.textLine10);

        // 设置点击事件
        if (qitaButton != null) {
            qitaButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(web.this, qita.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }
    }
}