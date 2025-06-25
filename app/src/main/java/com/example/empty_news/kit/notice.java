package com.example.empty_news.kit;

import android.Manifest;
import android.app.DownloadManager;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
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

public class notice extends AppCompatActivity {
    private WebView webView;
    private static final int STORAGE_PERMISSION_CODE = 100;
    private String pendingDownloadUrl;
    private String pendingMimeType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.notice);

        webView = findViewById(R.id.webView);
        setupWebView();
        webView.loadUrl("file:///android_asset/note/index.html");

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
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setSupportMultipleWindows(true);
        webSettings.setSupportZoom(false);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        webView.setWebViewClient(new EnhancedWebViewClient());
        webView.setWebChromeClient(new EnhancedWebChromeClient());
        webView.addJavascriptInterface(new AndroidInterface(), "android");

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            pendingDownloadUrl = url;
            pendingMimeType = mimeType;
            checkStoragePermission(true);
        });

        webView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
    }

    // region 权限处理
    private void checkStoragePermission(boolean showRationale) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            handleDownload(pendingDownloadUrl, pendingMimeType);
        } else {
            if (showRationale && ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                showPermissionExplanation();
            } else {
                requestStoragePermission();
            }
        }
    }

    private void showPermissionExplanation() {
        new AlertDialog.Builder(this)
                .setTitle("需要存储权限")
                .setMessage("下载功能需要访问存储空间来保存文件")
                .setPositiveButton("确定", (dialog, which) -> requestStoragePermission())
                .setNegativeButton("取消", null)
                .show();
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                STORAGE_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingDownloadUrl != null) {
                    handleDownload(pendingDownloadUrl, pendingMimeType);
                }
                new AndroidInterface().onPermissionGranted();
            } else {
                Toast.makeText(this, "权限被拒绝，无法保存文件", Toast.LENGTH_LONG).show();
            }
        }
    }
    // endregion

    // region 下载处理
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
    // endregion

    // region WebView客户端
    private class EnhancedWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            view.loadUrl(request.getUrl().toString());
            return true;
        }
    }

    private class EnhancedWebChromeClient extends WebChromeClient {
        @Override
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            new AlertDialog.Builder(view.getContext())
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> result.confirm())
                    .setCancelable(false)
                    .show();
            return true;
        }
    }
    // endregion

    // region JavaScript接口
    class AndroidInterface {
        private String pendingBase64;
        private String pendingFileName;

        @JavascriptInterface
        public void saveFile(String base64Data, String fileName) {
            pendingBase64 = base64Data;
            pendingFileName = fileName;
            notice.this.checkStoragePermission(true);
        }

        @JavascriptInterface
        public void onPermissionGranted() {
            if (ContextCompat.checkSelfPermission(notice.this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                try {
                    String[] parts = pendingBase64.split(",");
                    String encodedData = parts.length > 1 ? parts[1] : parts[0];
                    byte[] fileData = Base64.decode(encodedData, Base64.DEFAULT);

                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    File file = new File(dir, pendingFileName);

                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(fileData);
                        runOnUiThread(() -> Toast.makeText(notice.this,
                                "文件已保存至：\n" + file.getAbsolutePath(),
                                Toast.LENGTH_LONG).show());
                    }
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(notice.this,
                            "保存失败：" + e.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }
        }

        @JavascriptInterface
        public void debugLog(String message) {
            if (BuildConfig.DEBUG) {
                Log.d("WebViewDebug", message);
            }
        }
    }
    // endregion

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}