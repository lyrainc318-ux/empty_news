package com.example.empty_news.source;

import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class j extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.j);

        WebView webView = findViewById(R.id.webview);

        // 启用JavaScript
        webView.getSettings().setJavaScriptEnabled(true);

        // 设置WebView客户端
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // 防止网页跳转到外部浏览器
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });

        // 设置WebChromeClient
        webView.setWebChromeClient(new WebChromeClient());

        // 加载网页
        webView.loadUrl("https://wwspsb.lanzouv.com/s/sysfywl205");
    }

    @Override
    public void onBackPressed() {
        WebView webView = findViewById(R.id.webview);
        if (webView.canGoBack()) {
            webView.goBack();  // 如果WebView有历史记录，则返回上一页
        } else {
            super.onBackPressed();
        }
    }
}
