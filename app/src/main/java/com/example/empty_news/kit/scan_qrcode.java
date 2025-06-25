package com.example.empty_news.kit;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class scan_qrcode extends AppCompatActivity {

    private View scanLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        scanLine = findViewById(R.id.scan_line);
        startLineAnimation();
    }

    private void startLineAnimation() {
        TranslateAnimation animation = new TranslateAnimation(
                TranslateAnimation.ABSOLUTE, 0f,
                TranslateAnimation.ABSOLUTE, 0f,
                TranslateAnimation.RELATIVE_TO_PARENT, 0f,
                TranslateAnimation.RELATIVE_TO_PARENT, 1f
        );
        animation.setDuration(2000);
        animation.setRepeatCount(Animation.INFINITE);
        animation.setRepeatMode(Animation.RESTART);
        scanLine.setVisibility(View.VISIBLE);
        scanLine.startAnimation(animation);
    }

    // 这里需要添加相机权限请求和二维码扫描逻辑
    // 需要处理相机预览和扫码结果回调
}