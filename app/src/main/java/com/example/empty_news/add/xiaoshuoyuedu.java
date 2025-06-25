package com.example.empty_news.add;

import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class xiaoshuoyuedu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ai_button);

        WebView webView = findViewById(R.id.webview);
        // 启用JavaScript
        webView.getSettings().setJavaScriptEnabled(true);

        // 👇 禁止长按事件（核心代码）
        webView.setOnLongClickListener(v -> true);

        // 其他原有代码保持不变
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("http://43.140.246.235:1000");
    }

    // 保留返回按键逻辑
    @Override
    public void onBackPressed() {
        WebView webView = findViewById(R.id.webview);
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}