package com.example.empty_news.little;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.empty_news.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class main extends AppCompatActivity {

    private static final int FILE_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.little);

        // 初始化卡片点击事件
        CardView cardText = findViewById(R.id.cardText);
        CardView cardFile = findViewById(R.id.cardFile);
        CardView cardLink = findViewById(R.id.cardLink);

        cardText.setOnClickListener(v -> showTextDialog());
        cardFile.setOnClickListener(v -> openFilePicker());
        cardLink.setOnClickListener(v -> showLinkDialog());
    }

    private void showTextDialog() {
        EditText input = new EditText(this);
        input.setHint("输入文字内容");
        input.setInputType(InputType.TYPE_CLASS_TEXT);

        new MaterialAlertDialogBuilder(this)
                .setTitle("创建文字")
                .setView(input)
                .setPositiveButton("创建", (dialog, which) -> {
                    String text = input.getText().toString();
                    // 处理文字创建逻辑
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, FILE_REQUEST_CODE);
    }

    private void showLinkDialog() {
        EditText input = new EditText(this);
        input.setHint("https://example.com");
        input.setInputType(InputType.TYPE_TEXT_VARIATION_URI);

        new MaterialAlertDialogBuilder(this)
                .setTitle("创建链接")
                .setView(input)
                .setPositiveButton("创建", (dialog, which) -> {
                    String url = input.getText().toString();
                    if (isValidUrl(url)) {
                        // 处理有效链接
                    } else {
                        // 显示错误提示
                    }
                })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null) {
                // 处理选择的文件
                String filePath = data.getData().toString();
            }
        }
    }

    private boolean isValidUrl(String url) {
        return android.util.Patterns.WEB_URL.matcher(url).matches();
    }

    // 添加点击动画效果
    private void animateCardPress(View view) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100));
    }
}