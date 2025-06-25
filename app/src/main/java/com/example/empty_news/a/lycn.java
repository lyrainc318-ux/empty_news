package com.example.empty_news.a;

import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;

public class lycn extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ai);

        WebView webView = findViewById(R.id.webview);

        // 禁止长按手势 - 新增代码开始
        webView.setOnLongClickListener(v -> true);
        // 禁止长按手势 - 新增代码结束

        // 启用JavaScript
        webView.getSettings().setJavaScriptEnabled(true);

        // 设置WebView客户端
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });

        // 设置WebChromeClient
        webView.setWebChromeClient(new WebChromeClient());

        // 加载网页
        webView.loadUrl("https://dde3-43-140-246-235.ngrok-free.app");
    }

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