package com.example.empty_news.boot;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;
import com.example.empty_news.a.six;
import com.example.empty_news.a.start;
import com.example.empty_news.kit.kit;
import com.example.empty_news.kit.notice;
import com.example.empty_news.more;
import com.example.empty_news.newmess.NotificationActivity;
import com.example.empty_news.player.mp;

public class boot extends AppCompatActivity {
    private Handler handler;
    private boolean hasClicked = false;
    private static final int AUTO_JUMP_DELAY = 3000;

    private final Runnable autoJumpRunnable = new Runnable() {
        @Override
        public void run() {
            if (!hasClicked) {
                navigateToMore();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (!isTaskRoot() && getIntent().hasCategory(Intent.CATEGORY_LAUNCHER)) {
            finish();
            return;
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locked);

        initViews();
        setupAutoJump();
        handleFileIntent(getIntent());  // 新增文件意图处理
    }

    private void initViews() {
        // Lyra按钮处理
        View lyraButton = findViewById(R.id.lyra);
        if (lyraButton != null) {
            lyraButton.setOnClickListener(v -> {
                hasClicked = true;
                handler.removeCallbacks(autoJumpRunnable);
                navigateToStart();
            });
        } else {
            Log.e("BootActivity", "Lyra button not found!");
        }

// Pashpon 按钮点击处理
        View pashponButton = findViewById(R.id.pashpon);
        if (pashponButton != null) {
            pashponButton.setOnClickListener(v -> {
                hasClicked = true; // 标记已点击
                handler.removeCallbacks(autoJumpRunnable); // 移除自动跳转任务
                navigateToGemini();
            });
        } else {
            Log.e("BootActivity", "Pashpon button not found!");
        }

        // 图片点击处理
        ImageView lockedImage = findViewById(R.id.lockedImage);
        lockedImage.setOnClickListener(v -> {
            hasClicked = true;
            handler.removeCallbacks(autoJumpRunnable);
            navigateToNotification();
        });
    }

    private void navigateToGemini() {
        startActivity(new Intent(this, com.example.empty_news.a.start.class)); // 确保包路径正确
        finishWithTransition();
    }

    private void setupAutoJump() {
        handler = new Handler();
        handler.postDelayed(autoJumpRunnable, AUTO_JUMP_DELAY);
    }

    // boot.java
    private void handleFileIntent(Intent intent) {
        Uri fileUri = intent.getData();
        if (fileUri != null && isAudioFile(fileUri)) {
            hasClicked = true;
            handler.removeCallbacks(autoJumpRunnable);

            // 直接跳转播放页的新方法
            mp.launchWithUri(this, fileUri);

            // 关闭启动页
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
        startActivity(new Intent(this, com.example.empty_news.restart.restart.class));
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
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(autoJumpRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        handler = null;
    }
}