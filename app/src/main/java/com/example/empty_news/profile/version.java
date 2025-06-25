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
import com.example.empty_news.more;

public class version extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 设置布局
        setContentView(R.layout.version);

        // 查找id为account的控件
        View versionButton = findViewById(R.id.version);

        // 设置点击事件
        if (versionButton != null) {
            versionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到 AccountActivity
                    Intent intent = new Intent(version.this, more.class);
                    startActivity(intent);
                }
            });
        } else {
            // 如果没有找到该视图，输出日志
            Log.e("version.java", "versionButton not found in the layout!");
        }
    }
}
