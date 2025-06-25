package com.example.empty_news.add;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

public class trans extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局
        LinearLayout layout = new LinearLayout(this);
        layout.setBackgroundColor(Color.WHITE); // 设置背景为白色
        layout.setOrientation(LinearLayout.VERTICAL);

        // 创建 WebView
        webView = new WebView(this);

        // 设置 WebView 参数
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true); // 启用 JavaScript
        webSettings.setDomStorageEnabled(true);  // 启用 DOM Storage
        webSettings.setSupportZoom(true);        // 支持缩放
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false); // 隐藏缩放控制按钮

        // 设置 WebViewClient 以在当前 WebView 中加载页面
        webView.setWebViewClient(new WebViewClient());

        // 设置 WebView 在布局中的参数
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        );
        webView.setLayoutParams(params);

        // 将 WebView 添加到主布局
        layout.addView(webView);

        // 设置主布局为 Activity 的内容视图
        setContentView(layout);

        // 加载指定的网页
        webView.loadUrl("https://cn.bing.com/translator");
    }

    // 处理 WebView 中的回退键
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}