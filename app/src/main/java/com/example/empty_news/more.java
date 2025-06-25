package com.example.empty_news;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.android.volley.BuildConfig;
import com.example.empty_news.html.FileBrowserActivity;

public class more extends AppCompatActivity {

    private static final String PREFS_NAME = "FriendlyViewPrefs";
    private static final String KEY_DONT_SHOW_AGAIN = "dont_show_again";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 在设置内容视图前隐藏状态栏
        hideSystemUI();

        setContentView(R.layout.pay);

        WebView webView = findViewById(R.id.webView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // 自定义WebViewClient处理链接跳转
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                return handleUrlLoading(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrlLoading(url);
            }

            private boolean handleUrlLoading(String url) {
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    // WebView内部加载网页
                    webView.loadUrl(url);
                    return false; // WebView处理该URL
                } else {
                    // 其他协议通过系统处理
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                        return true; // 已由系统处理
                    } catch (Exception e) {
                        return false; // 处理异常情况
                    }
                }
            }
        });

        webView.loadUrl("file:///android_asset/lycn/file/runpets.html");

        // 调试模式设置（保持原样）
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        // 显示友好视图对话框
        showFriendlyViewDialog();
    }

    private void showFriendlyViewDialog() {
        // 检查是否已经选择了"不再提示"
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean dontShowAgain = prefs.getBoolean(KEY_DONT_SHOW_AGAIN, false);

        if (dontShowAgain) {
            return; // 如果用户选择了不再提示，则不显示对话框
        }

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this, R.style.FullScreenDialogTheme);
        View dialogView = getLayoutInflater().inflate(R.layout.friendly_view_dialog, null);
        builder.setView(dialogView);

        androidx.appcompat.app.AlertDialog dialog = builder.create();

        // 设置对话框按钮的点击事件
        dialogView.findViewById(R.id.btn_yes).setOnClickListener(v -> {
            // 跳转到 FileBrowserActivity
            Intent intent = new Intent(more.this, FileBrowserActivity.class);
            startActivity(intent);
            finish(); // 关闭当前页面
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_no).setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.setCancelable(false); // 禁止点击外部关闭
        dialog.show();

        // 将对话框移动到屏幕底部
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.gravity = Gravity.BOTTOM; // 设置对话框位于底部
            params.width = WindowManager.LayoutParams.MATCH_PARENT; // 宽度填满屏幕
            dialog.getWindow().setAttributes(params);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 透明背景
        }
    }

    // 隐藏系统UI（状态栏和导航栏）
    private void hideSystemUI() {
        // 使用现代API隐藏系统栏
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(
                getWindow(), getWindow().getDecorView()
        );

        // 隐藏状态栏
        controller.hide(WindowInsets.Type.statusBars());

        // 隐藏导航栏（可选）
        controller.hide(WindowInsets.Type.navigationBars());

        // 设置粘性行为：短暂显示后自动隐藏
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
    }

    // 当窗口获得焦点时保持全屏
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

    @Override
    public void onBackPressed() {
        WebView webView = findViewById(R.id.webView);
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}