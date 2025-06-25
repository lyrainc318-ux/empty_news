package com.example.empty_news.add;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

public class rizhi extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 在setContentView之前设置全屏属性
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.map);

        // 应用现代全屏设置
        applyFullscreenFlags();

        WebView webView = findViewById(R.id.webView);
        if (webView != null) {
            configureWebView(webView);
        }
    }

    private void applyFullscreenFlags() {
        // 现代方式 (API 30+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // 更简单的方法：直接使用窗口的 WindowInsetsController
            getWindow().setDecorFitsSystemWindows(false);

            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(android.view.WindowInsets.Type.statusBars());
                controller.hide(android.view.WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
        // 兼容方法 (API 16-29)
        else {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;

            // 对于 Android 4.4+ 添加沉浸模式
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            }

            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次活动恢复时重新应用全屏设置
        applyFullscreenFlags();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyFullscreenFlags();
        }
    }

    private void configureWebView(WebView webView) {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);

        // 启用位置支持（如果地图需要）
        webSettings.setGeolocationEnabled(true);
        webSettings.setDatabaseEnabled(true);

        // 强制允许混合内容加载
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        webView.setWebViewClient(new WebViewClient() {
            // 处理旧版本 Android (< API 24)
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalLinks(Uri.parse(url));
            }

            // 处理新版本 Android (API 24+)
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    return handleExternalLinks(request.getUrl());
                }
                return false;
            }

            private boolean handleExternalLinks(Uri uri) {
                String url = uri.toString();
                // 过滤本地资源文件（继续在WebView内加载）
                if (url.startsWith("file:///android_asset")) {
                    return false;
                }

                // 创建外部跳转意图
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                try {
                    startActivity(intent);
                    return true; // 已通过外部应用处理
                } catch (ActivityNotFoundException e) {
                    // 没有处理程序时处理异常（可选日志）
                    return false;
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                applyFullscreenFlags();
            }
        });

        webView.loadUrl("file:///android_asset/lycn/date.html");

        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        // 处理触摸事件
        webView.setOnTouchListener((v, event) -> false);
    }

    @Override
    public void onBackPressed() {
        WebView webView = findViewById(R.id.webView);
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}