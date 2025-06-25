package com.example.empty_news.fu;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

public class pdf extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pdf);

        webView = findViewById(R.id.webView);
        configureWebView();
        loadContent();
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();

        // 必要的基础设置
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        // 增强文件访问支持
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        // 调试支持
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        // 自定义WebViewClient
        webView.setWebViewClient(new PdfWebViewClient());
    }

    private void loadContent() {
        // 使用注入文件路径的方式加载
        String htmlPath = "file:///android_asset/pdf/pdf.html";
        webView.loadUrl(htmlPath + "?file=" + System.currentTimeMillis());
    }

    private class PdfWebViewClient extends WebViewClient {
        @Override
        public void onPageFinished(WebView view, String url) {
            // 注入Android文件路径
            String jsCode = "javascript:(function() {" +
                    "window.androidFilePath = 'file:///android_asset/pdf.pdf';" +
                    "})()";
            view.evaluateJavascript(jsCode, null);
        }
    }

    // 处理返回键
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}