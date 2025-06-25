package com.example.empty_news.yulan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class yulan extends AppCompatActivity {
    private static final int PICK_HTML_FILE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.yulan);

        // 打开文件选择器
        openFilePicker();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("text/html");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_HTML_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_HTML_FILE && resultCode == RESULT_OK && data != null) {
            Uri selectedFile = data.getData();
            // 打开HTML查看器
            Intent viewerIntent = new Intent(this, HtmlViewerActivity.class);
            viewerIntent.setData(selectedFile);
            startActivity(viewerIntent);
        }
    }
}