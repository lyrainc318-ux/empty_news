package com.example.empty_news.add;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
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

public class photo extends AppCompatActivity {

    private static final int IMAGE_PICKER_REQUEST = 1;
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
        webView.loadUrl("file:///android_asset/lycn/Collections/5.html");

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
        public void openImageChooser() {
            // 启动图片选择器
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            activity.startActivityForResult(intent, IMAGE_PICKER_REQUEST);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICKER_REQUEST && resultCode == RESULT_OK) {
            if (data != null) {
                // 处理多选图片
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri uri = data.getClipData().getItemAt(i).getUri();
                        processSelectedImage(uri);
                    }
                }
                // 处理单选图片
                else if (data.getData() != null) {
                    processSelectedImage(data.getData());
                }
            }
        }
    }

    private void processSelectedImage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }

            // 获取文件名
            String fileName = getFileName(uri);

            // 获取MIME类型
            String mimeType = getContentResolver().getType(uri);

            // 转换为Base64
            byte[] imageBytes = outputStream.toByteArray();
            String base64Data = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            // 调用HTML中的JavaScript函数
            String js = String.format(
                    "onImageSelected('%s','%s','%s')",
                    base64Data,
                    fileName.replace("'", "\\'"),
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

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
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