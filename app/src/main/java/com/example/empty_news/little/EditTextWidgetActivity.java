package com.example.empty_news.little;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class EditTextWidgetActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_text);

        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);

        findViewById(R.id.btn_save).setOnClickListener(v -> saveTextWidget());
    }

    private void saveTextWidget() {
        String title = etTitle.getText().toString();
        String content = etContent.getText().toString();

        // 持久化存储
        SharedPreferences prefs = getSharedPreferences("widget_prefs", MODE_PRIVATE);
        prefs.edit().putString("text_title", title)
                .putString("text_content", content)
                .apply();

        // 创建小组件
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        int appWidgetId = appWidgetManager.getAppWidgetIds(
                new ComponentName(this, TextWidgetProvider.class))[0];

        // 更新小组件
        TextWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId);

        finish();
    }
}