package com.example.empty_news.add;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.BuildConfig;
import com.example.empty_news.R;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class music extends AppCompatActivity {

    private static final int FILE_PICKER_REQUEST = 1;
    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pay);

        webView = findViewById(R.id.webView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // 添加JavaScript接口
        webView.addJavascriptInterface(new AndroidInterface(this), "AndroidInterface");

        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/lycn/Collections/4.html");

        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
    }

    // JavaScript接口类
    public class AndroidInterface {
        private Activity activity;

        public AndroidInterface(Activity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public void openFileChooser() {
            // 启动文件选择器
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("audio/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            activity.startActivityForResult(intent, FILE_PICKER_REQUEST);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_PICKER_REQUEST && resultCode == RESULT_OK) {
            if (data != null) {
                // 处理多选文件
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri uri = data.getClipData().getItemAt(i).getUri();
                        processSelectedFile(uri);
                    }
                }
                // 处理单选文件
                else if (data.getData() != null) {
                    processSelectedFile(data.getData());
                }
            }
        }
    }

    private void processSelectedFile(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }

            // 获取文件信息
            String fileName = getContentResolver().getType(uri);
            String mimeType = fileName;
            fileName = fileName.substring(fileName.lastIndexOf('/') + 1);

            // 转换为Base64
            byte[] fileBytes = outputStream.toByteArray();
            String base64Data = Base64.encodeToString(fileBytes, Base64.DEFAULT);

            // 调用HTML中的JavaScript函数
            String js = String.format(
                    "onFileSelected('%s','%s','%s')",
                    base64Data,
                    fileName,
                    mimeType
            );

            runOnUiThread(() -> webView.evaluateJavascript(js, null));

            // 关闭流
            inputStream.close();
            outputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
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