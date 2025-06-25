package com.example.empty_news.little;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class EditLinkActivity extends AppCompatActivity {
    private EditText etLinkTitle;
    private EditText etLinkUrl;
    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private static final String PREFS_NAME = "LinkWidgetPrefs";
    private static final String PREF_TITLE_PREFIX = "link_title_";
    private static final String PREF_URL_PREFIX = "link_url_";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_link);

        // 初始化组件
        etLinkTitle = findViewById(R.id.et_link_title);
        etLinkUrl = findViewById(R.id.et_link_url);
        Button btnSave = findViewById(R.id.btn_save_link);

        // 处理小组件ID
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            appWidgetId = extras.getInt(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }

        // 设置保存按钮点击事件
        btnSave.setOnClickListener(v -> validateAndSaveLink());
    }

    private void validateAndSaveLink() {
        String title = etLinkTitle.getText().toString().trim();
        String url = etLinkUrl.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "请输入链接标题", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidUrl(url)) {
            Toast.makeText(this, "请输入有效的URL（以http/https开头）", Toast.LENGTH_SHORT).show();
            return;
        }

        // 持久化存储数据
        saveLinkData(appWidgetId, title, url);

        // 更新小组件
        updateWidget();

        // 返回结果给AppWidgetHost
        Intent resultValue = new Intent();
        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        setResult(RESULT_OK, resultValue);
        finish();
    }

    private boolean isValidUrl(String url) {
        return Patterns.WEB_URL.matcher(url).matches() &&
                (url.startsWith("http://") || url.startsWith("https://"));
    }

    private void saveLinkData(int widgetId, String title, String url) {
        SharedPreferences.Editor prefs = getSharedPreferences(PREFS_NAME, 0).edit();
        prefs.putString(PREF_TITLE_PREFIX + widgetId, title);
        prefs.putString(PREF_URL_PREFIX + widgetId, url);
        prefs.apply();
    }

    private void updateWidget() {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        LinkWidgetProvider.updateAppWidget(
                this,
                appWidgetManager,
                appWidgetId
        );
    }

    // 静态方法供WidgetProvider访问数据
    public static String getSavedTitle(Context context, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, 0);
        return prefs.getString(PREF_TITLE_PREFIX + widgetId, "我的链接");
    }

    public static String getSavedUrl(Context context, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, 0);
        return prefs.getString(PREF_URL_PREFIX + widgetId, "https://");
    }
}