package com.example.empty_news.yulan;

import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class HtmlViewerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_html_view);

        WebView webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        Uri fileUri = getIntent().getData();
        if (fileUri != null) {
            try {
                // 读取HTML文件内容
                InputStream inputStream = getContentResolver().openInputStream(fileUri);
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder htmlContent = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    htmlContent.append(line);
                }
                reader.close();

                // 加载HTML内容
                webView.loadDataWithBaseURL(
                        null,
                        htmlContent.toString(),
                        "text/html",
                        "UTF-8",
                        null
                );
            } catch (Exception e) {
                e.printStackTrace();
                webView.loadData("<h1>Error loading file</h1>", "text/html", "UTF-8");
            }
        }
    }
}