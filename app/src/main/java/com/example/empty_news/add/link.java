package com.example.empty_news.add;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

// 添加Intent相关导入
import android.content.Intent;
import android.net.Uri;

public class link extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pay);

        WebView webView = findViewById(R.id.webView);

        // 启用JavaScript
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);  // 启用 JavaScript
        webSettings.setDomStorageEnabled(true);  // 启用 localStorage 支持

        // 自定义WebViewClient支持外部跳转
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // 处理特殊协议（如tel, mailto等）
                if (url.startsWith("tel:") || url.startsWith("mailto:") || url.startsWith("whatsapp:")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                }
                // 所有http/https链接在外部浏览器打开
                else if (url.startsWith("http://") || url.startsWith("https://")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                }
                // 其他链接（如本地文件）在WebView内加载
                return false;
            }
        });

        // 加载本地HTML文件
        webView.loadUrl("file:///android_asset/lycn/link/link.html");

        // 启用 WebView 调试功能（仅在调试时使用）
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        // 确保触摸事件传递给 WebView
        webView.setOnTouchListener((v, event) -> false);  // 让 WebView 处理触摸事件
    }

    // 处理返回键，允许网页回退
    @Override
    public void onBackPressed() {
        WebView webView = findViewById(R.id.webView);
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}