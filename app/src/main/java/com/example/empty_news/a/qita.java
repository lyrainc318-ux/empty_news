package com.example.empty_news.a;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.ExperimentalGetImage;

import com.example.empty_news.MainActivity;
import com.example.empty_news.R;
import com.example.empty_news.ai.list;
import com.example.empty_news.bottomline.HotFragment;
import com.example.empty_news.fu.club;
import com.example.empty_news.fu.group;
import com.example.empty_news.kit.notice;
import com.example.empty_news.kit.num;
import com.example.empty_news.org.sao;
import com.example.empty_news.source.bang;
import com.example.empty_news.source.so;
import com.example.empty_news.video.video;

public class qita extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qita);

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
                    Intent intent = new Intent(qita.this, com.example.empty_news.kit.search.class);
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
                    Intent intent = new Intent(qita.this, com.example.empty_news.fu.SearchActivity.class);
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
                    Intent intent = new Intent(qita.this,com.example.empty_news.little.main.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }

        // 查找id为account的控件
        View numButton = findViewById(R.id.textLine5);

        // 设置点击事件
        if (numButton != null) {
            numButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(qita.this, num.class);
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
                    Intent intent = new Intent(qita.this, com.example.empty_news.gif.gif.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("setActivity", "accountButton not found in the layout!");
        }


    }
}