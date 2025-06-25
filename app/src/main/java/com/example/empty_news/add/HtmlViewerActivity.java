package com.example.empty_news.add;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.annotation.SuppressLint;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class HtmlViewerActivity extends AppCompatActivity {
    private WebView webView;
    private static final String INTERNAL_BASE_URL_PREFIX = "file:///android_asset/";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_html_viewer);

        webView = findViewById(R.id.webView);
        String filePath = getIntent().getStringExtra("filePath");

        // 配置WebView
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        // 设置WebView客户端：处理外部链接跳转
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                Toast.makeText(HtmlViewerActivity.this, "加载出错: " + error.getDescription(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                // 处理链接跳转
                handleUrlLoading(uri.toString());
                return true; // 表示已处理该链接
            }

            // 兼容旧版Android（API < 24）
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                handleUrlLoading(url);
                return true;
            }
        });

        // 设置WebChrome客户端
        webView.setWebChromeClient(new WebChromeClient());

        // 加载HTML内容
        try (InputStream is = getAssets().open(filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }

            // 使用baseUrl解决相对路径问题
            String baseUrl = INTERNAL_BASE_URL_PREFIX + filePath.substring(0, filePath.lastIndexOf('/') + 1);
            webView.loadDataWithBaseURL(
                    baseUrl,
                    sb.toString(),
                    "text/html",
                    "UTF-8",
                    null
            );
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "无法加载HTML文件", Toast.LENGTH_SHORT).show();
        }
    }

    // 处理URL加载逻辑
    private void handleUrlLoading(String url) {
        // 如果是内部链接（本地文件），由WebView加载
        if (url.startsWith(INTERNAL_BASE_URL_PREFIX)) {
            webView.loadUrl(url);
        }
        // 其他情况（http/https/sms等）尝试用外部应用打开
        else {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "未找到可打开链接的应用", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 处理返回键：支持WebView后退
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}