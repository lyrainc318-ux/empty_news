package com.example.empty_news.system;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class news extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        // 设置 WebView 背景为白色
        webView.setBackgroundColor(0xFFFFFFFF);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // 设置 WebViewClient 以在当前 WebView 中加载页面，而不是使用外部浏览器
        webView.setWebViewClient(new WebViewClient());

        // 加载指定的网页
        webView.loadUrl("https://ravelloh.github.io/EverydayNews/?style=clean&footer=none");
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}