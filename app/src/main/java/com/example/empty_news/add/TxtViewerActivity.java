package com.example.empty_news.add;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.example.empty_news.R;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class TxtViewerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 全屏设置 - 隐藏状态栏和导航栏
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        // 2. 新的隐藏状态栏方法（API 30+）
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.statusBars());
        controller.hide(WindowInsetsCompat.Type.navigationBars());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        // 3. 设置白色背景
        getWindow().setBackgroundDrawableResource(android.R.color.white);

        setContentView(R.layout.activity_txt_viewer);

        TextView tvContent = findViewById(R.id.tvContent);
        View btnClose = findViewById(R.id.btnClose);

        // 获取文件路径并读取内容
        String filePath = getIntent().getStringExtra("filePath");
        if(filePath != null) {
            String content = readTextFile(filePath);
            tvContent.setText(content);
        }

        // 关闭按钮事件
        btnClose.setOnClickListener(v -> finish());
    }

    private String readTextFile(String filePath) {
        StringBuilder content = new StringBuilder();
        try (InputStream is = getAssets().open(filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            return "读取文件失败: " + e.getMessage();
        }
        return content.toString();
    }
}