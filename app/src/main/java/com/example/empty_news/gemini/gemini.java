package com.example.empty_news.gemini;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class gemini extends AppCompatActivity {
    private WebView webView;
    private SharedPreferences prefs;
    private static final String WEBVIEW_STATE_KEY = "webview_state";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gemini);

        // 初始化SharedPreferences
        prefs = getSharedPreferences("WebData", MODE_PRIVATE);

        // 设置WebView
        webView = findViewById(R.id.webview);
        WebSettings webSettings = webView.getSettings();

        // 基础设置
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);

        // 缩放设置
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // 禁用长按事件监听
        webView.setOnLongClickListener(v -> true);

        // 设置自定义WebViewClient
        webView.setWebViewClient(new CustomWebViewClient());

        // 加载本地HTML文件
        webView.loadUrl("file:///android_asset/lycn/gemini/gemini.html");

        // 恢复WebView状态
        restoreWebViewState();
    }

    private class CustomWebViewClient extends WebViewClient {
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            // 保存网页标题
            view.evaluateJavascript("document.title;", value -> {
                saveData("last_title", value);
            });

            // 注入禁止操作CSS
            injectDisableInteractionCSS(view);
        }
    }

    private void injectDisableInteractionCSS(WebView webView) {
        String disableJS =
                "(function() {" +
                        "   var style = document.createElement('style');" +
                        "   style.textContent = `" +
                        "       * { " +
                        "           -webkit-user-select: none; " +   // 禁止选择
                        "           -moz-user-select: none; " +
                        "           -ms-user-select: none; " +
                        "           user-select: none; " +
                        "           -webkit-touch-callout: none; " +  // 禁止长按菜单
                        "       } " +
                        "       input, textarea { " +                // 保留输入框操作
                        "           -webkit-user-select: text; " +
                        "           user-select: text; " +
                        "       }`;" +
                        "   document.head.appendChild(style);" +
                        "})();";

        webView.evaluateJavascript(disableJS, null);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        webView.restoreState(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onPause() {
        saveWebViewState();
        webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private void saveData(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    private String getData(String key) {
        return prefs.getString(key, "暂无数据");
    }

    private void saveWebViewState() {
        if (webView != null) {
            Bundle state = new Bundle();
            webView.saveState(state);
            prefs.edit().putString(WEBVIEW_STATE_KEY, state.toString()).apply();
        }
    }

    private void restoreWebViewState() {
        String stateString = prefs.getString(WEBVIEW_STATE_KEY, null);
        if (stateString != null) {
            Bundle state = new Bundle();
            state.putString(WEBVIEW_STATE_KEY, stateString);
            webView.restoreState(state);
        }
    }
}