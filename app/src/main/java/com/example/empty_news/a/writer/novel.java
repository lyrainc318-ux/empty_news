package com.example.empty_news.a.writer;

import android.Manifest;
import android.app.DownloadManager;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

import java.io.File;
import java.io.FileOutputStream;

public class novel extends AppCompatActivity {
    private WebView webView;
    private static final int STORAGE_PERMISSION_CODE = 100;
    private String pendingDownloadUrl;
    private String pendingMimeType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.novel);

        webView = findViewById(R.id.webView);
        setupWebView();
        webView.loadUrl("file:///android_asset/writerbook/index.html");

        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);

        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AndroidInterface(), "android");

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            pendingDownloadUrl = url;
            pendingMimeType = mimeType;
            checkStoragePermission(true);
        });
    }

    private void checkStoragePermission(boolean showRationale) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {

            if (showRationale && ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                showPermissionExplanation();
            } else {
                requestStoragePermission();
            }
        } else {
            handleDownload(pendingDownloadUrl, pendingMimeType);
        }
    }

    private void showPermissionExplanation() {
        new AlertDialog.Builder(this)
                .setTitle("需要存储权限")
                .setMessage("导出功能需要访问存储空间来保存文件")
                .setPositiveButton("确定", (dialog, which) -> requestStoragePermission())
                .setNegativeButton("取消", null)
                .show();
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                },
                STORAGE_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                handleDownload(pendingDownloadUrl, pendingMimeType);
            } else {
                Toast.makeText(this, "权限被拒绝，无法保存文件", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void handleDownload(String url, String mimeType) {
        if (url == null || mimeType == null) return;

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "note_" + System.currentTimeMillis() + getFileExtension(mimeType)
        );

        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        if (dm != null) {
            dm.enqueue(request);
            Toast.makeText(this, "开始下载...", Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileExtension(String mimeType) {
        if (mimeType == null) return ".dat";
        switch (mimeType) {
            case "application/pdf": return ".pdf";
            case "text/plain": return ".txt";
            case "application/msword": return ".doc";
            default: return ".dat";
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

    class AndroidInterface {
        private String pendingBase64;
        private String pendingFileName;

        @JavascriptInterface
        public void saveFile(String base64Data, String fileName) {
            pendingBase64 = base64Data;
            pendingFileName = fileName;
            checkStoragePermission(true);
        }

        @JavascriptInterface
        public void onPermissionGranted() {
            if (ContextCompat.checkSelfPermission(novel.this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {

                try {
                    byte[] fileData = Base64.decode(pendingBase64.split(",")[1], Base64.DEFAULT);
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    File file = new File(dir, pendingFileName);

                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(fileData);
                        runOnUiThread(() -> Toast.makeText(novel.this,
                                "文件已保存至：\n" + file.getAbsolutePath(),
                                Toast.LENGTH_LONG).show());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(novel.this,
                            "保存失败：" + e.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }
        }
    }
}