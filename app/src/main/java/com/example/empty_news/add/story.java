package com.example.empty_news.add;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

public class story extends AppCompatActivity {
    private static final int FILE_CHOOSER_RESULT_CODE = 1;
    private ValueCallback<Uri[]> filePathCallback;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pay);

        webView = findViewById(R.id.webView);

        // 启用JavaScript
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // 添加JavaScript接口
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidWebView");

        // 设置WebChromeClient以处理文件选择
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView,
                                             ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                // 保存回调供后续使用
                story.this.filePathCallback = filePathCallback;

                // 创建文件选择器Intent
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/plain", "text/markdown"});
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);

                // 启动文件选择器
                startActivityForResult(Intent.createChooser(intent, "选择小说文件"), FILE_CHOOSER_RESULT_CODE);
                return true;
            }
        });

        // 确保链接在WebView内打开
        webView.setWebViewClient(new WebViewClient());

        // 加载本地HTML文件
        webView.loadUrl("file:///android_asset/lycn/Collections/3.html");

        // 调试模式
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
    }

    // 简化的JavaScript接口类
    public class WebAppInterface {
        @android.webkit.JavascriptInterface
        public void openFileChooser() {
            runOnUiThread(() -> {
                // 通过点击隐藏的input元素触发文件选择器
                webView.loadUrl("javascript:(function(){document.getElementById('hiddenFileInput').click();})()");
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_RESULT_CODE || filePathCallback == null) {
            return;
        }

        Uri[] results = null;
        if (resultCode == RESULT_OK && data != null) {
            if (data.getData() != null) {
                // 单选文件
                results = new Uri[]{data.getData()};
            } else if (data.getClipData() != null) {
                // 多选文件
                int count = data.getClipData().getItemCount();
                results = new Uri[count];
                for (int i = 0; i < count; i++) {
                    results[i] = data.getClipData().getItemAt(i).getUri();
                }
            }
        }

        // 将结果返回给WebView
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;  // 重置回调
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