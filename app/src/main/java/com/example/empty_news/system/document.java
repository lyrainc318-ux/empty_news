package com.example.empty_news.system;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

public class document extends Activity {

    private static final String PREFS_NAME = "DocumentPrefs";
    private static final String DOCUMENT_KEY = "document_content";
    private EditText documentEditText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 初始化SharedPreferences用于持久化存储
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // 创建主布局
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(0xFFFFFFFF); // 白色背景

        // 创建滚动视图以支持长文档
        ScrollView scrollView = new ScrollView(this);

        // 创建文档编辑框
        documentEditText = new EditText(this);
        documentEditText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        documentEditText.setPadding(40, 40, 40, 40); // 设置内边距
        documentEditText.setHint("在这里输入您的文档内容...");

        // 设置文本变化监听器，实时保存
        documentEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                saveDocument();
            }
        });

        // 从存储中加载文档内容
        loadDocument();

        // 将编辑框添加到滚动视图
        scrollView.addView(documentEditText);

        // 将滚动视图添加到主布局
        mainLayout.addView(scrollView);

        // 设置主布局为内容视图
        setContentView(mainLayout);
    }

    // 保存文档内容到SharedPreferences
    private void saveDocument() {
        String content = documentEditText.getText().toString();
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(DOCUMENT_KEY, content);
        editor.apply();
    }

    // 从SharedPreferences加载文档内容
    private void loadDocument() {
        String content = sharedPreferences.getString(DOCUMENT_KEY, "");
        documentEditText.setText(content);
        documentEditText.setSelection(content.length()); // 光标移到末尾
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 在Activity暂停时也保存一次
        saveDocument();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 在Activity恢复时加载内容
        loadDocument();
    }
}