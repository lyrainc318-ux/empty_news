package com.example.empty_news.boot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;
import com.example.empty_news.more;
import com.example.empty_news.newmess.NotificationActivity;
import com.example.empty_news.player.mp;

public class boot extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. 首先调用父类的 onCreate，确保初始化流程开始
        super.onCreate(savedInstanceState);

        // 2. 然后处理是否为任务根的逻辑
        if (!isTaskRoot() && getIntent().hasCategory(Intent.CATEGORY_LAUNCHER)) {
            finish();
            return; // 如果是重复启动，则在此处结束
        }

        // 3. 只有在确认是正确的启动后，才设置布局和初始化
        setContentView(R.layout.activity_locked);

        initViews();
        handleFileIntent(getIntent());  // 处理文件意图

        // ⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇⬇
        // 立即跳转，不等待3秒
        navigateToMore(); // 或者其他你希望默认跳转的页面方法
        // ⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆⬆
    }

    private void initViews() {
        // Lyra按钮处理
        View lyraButton = findViewById(R.id.lyra);
        if (lyraButton != null) {
            lyraButton.setOnClickListener(v -> {
                navigateToStart();
            });
        } else {
            Log.e("BootActivity", "Lyra button not found!");
        }

        // Pashpon 按钮点击处理
        View pashponButton = findViewById(R.id.pashpon);
        if (pashponButton != null) {
            pashponButton.setOnClickListener(v -> {
                navigateToGemini();
            });
        } else {
            Log.e("BootActivity", "Pashpon button not found!");
        }

        // 图片点击处理
        ImageView lockedImage = findViewById(R.id.lockedImage);
        lockedImage.setOnClickListener(v -> {
            navigateToNotification();
        });
    }

    private void navigateToGemini() {
        startActivity(new Intent(this, com.example.empty_news.a.start.class));
        finishWithTransition();
    }

    private void handleFileIntent(Intent intent) {
        Uri fileUri = intent.getData();
        if (fileUri != null && isAudioFile(fileUri)) {
            // 直接跳转播放页的新方法
            mp.launchWithUri(this, fileUri);
            if (isTaskRoot()) {
                finish();
            }
        }
    }

    private boolean isAudioFile(Uri uri) {
        String mimeType = getContentResolver().getType(uri);
        return mimeType != null && mimeType.startsWith("audio/");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleFileIntent(intent); // 处理新的意图
    }

    // 导航方法保持不变
    private void navigateToStart() {
        startActivity(new Intent(this, com.example.empty_news.desktop.dwm.class));
        finishWithTransition();
    }

    private void navigateToMore() {
        startActivity(new Intent(this, more.class));
        finishWithTransition();
    }

    private void navigateToNotification() {
        startActivity(new Intent(this, NotificationActivity.class));
        finishWithTransition();
    }

    private void finishWithTransition() {
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}