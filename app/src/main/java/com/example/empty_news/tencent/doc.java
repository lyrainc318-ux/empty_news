package com.example.empty_news.tencent;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class doc extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    // 定义要加载的网页 URL
    private static final String TARGET_URL = "https://www.lkong.com/forum/15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tencentdoc); // 设置布局

        // 1. 获取布局中的 WebView 和 ProgressBar 实例
        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress_bar);

        // 2. 配置 WebView 设置
        WebSettings webSettings = webView.getSettings();
        // 允许执行 JavaScript (很多网页需要)
        webSettings.setJavaScriptEnabled(true);
        // 设置 WebViewClient，用于处理页面加载等事件
        webView.setWebViewClient(new MyWebViewClient());
        // 设置 WebChromeClient，用于处理进度等事件
        webView.setWebChromeClient(new MyWebChromeClient());

        // 3. 加载指定的网页 URL
        webView.loadUrl(TARGET_URL);
    }

    // 自定义 WebViewClient 类
    private class MyWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            // 在当前 WebView 中加载所有链接，而不是打开外部浏览器
            view.loadUrl(request.getUrl().toString());
            return true; // 表示已处理该 URL
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            // 页面开始加载时显示进度条
            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            // 页面加载完成后隐藏进度条
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
        }
    }

    // 自定义 WebChromeClient 类
    private class MyWebChromeClient extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            super.onProgressChanged(view, newProgress);
            // 可以在这里根据加载进度更新 ProgressBar 的进度（如果它是水平进度条）
            // progressBar.setProgress(newProgress);
        }
    }

    @Override
    public void onBackPressed() {
        // 如果 WebView 可以返回，则返回上一个页面，而不是直接退出 Activity
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}