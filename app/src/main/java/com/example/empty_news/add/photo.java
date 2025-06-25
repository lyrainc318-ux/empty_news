package com.example.empty_news.add;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.BuildConfig;
import com.example.empty_news.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class photo extends AppCompatActivity {

    private static final int IMAGE_PICKER_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 2;

    private FrameLayout previewContainer;
    private ImageView ivBackground;
    private TextView tvTitle, tvAuthor;
    private EditText etTitle, etAuthor;
    private TextView btnSelectBackground, btnSave;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.photo); // 对应修改后的XML布局

        // 初始化视图组件
        initViews();

        // 设置点击事件
        setupClickListeners();
    }

    private void initViews() {
        previewContainer = findViewById(R.id.previewContainer);
        ivBackground = findViewById(R.id.ivBackground);
        tvTitle = findViewById(R.id.tvTitle);
        tvAuthor = findViewById(R.id.tvAuthor);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        btnSelectBackground = findViewById(R.id.btnSelectBackground);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupClickListeners() {
        // 选择背景图片
        btnSelectBackground.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, IMAGE_PICKER_REQUEST);
        });

        // 保存图片
        btnSave.setOnClickListener(v -> savePreviewAsImage());

        // 实时更新预览文本
        etTitle.addTextChangedListener(new TextWatcherAdapter() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvTitle.setText(s.toString());
            }
        });

        etAuthor.addTextChangedListener(new TextWatcherAdapter() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvAuthor.setText(s.toString());
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICKER_REQUEST && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri imageUri = data.getData();
                try {
                    // 加载选择的图片到预览区域
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    ivBackground.setImageBitmap(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "图片加载失败", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // 保存预览区域为830×1175的图片
    private void savePreviewAsImage() {
        // 检查存储权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
            return;
        }

        // 启用预览区域的缓存
        previewContainer.setDrawingCacheEnabled(true);
        previewContainer.buildDrawingCache();

        // 获取缓存中的Bitmap
        Bitmap originalBitmap = previewContainer.getDrawingCache();

        // 缩放为830×1175
        Bitmap targetBitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                830,    // 目标宽度
                1175,   // 目标高度
                true    // 启用抗锯齿
        );

        // 保存图片
        saveBitmapToFile(targetBitmap, "book_cover_" + System.currentTimeMillis() + ".jpg");

        // 清理缓存
        previewContainer.destroyDrawingCache();
    }

    private void saveBitmapToFile(Bitmap bitmap, String fileName) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
            byte[] bitmapData = outputStream.toByteArray();

            File dir = new File(getExternalFilesDir(null), "BookCovers");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bitmapData);
            fos.flush();
            fos.close();

            Toast.makeText(this, "封面已保存至：" + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                savePreviewAsImage();
            } else {
                Toast.makeText(this, "需要存储权限才能保存图片", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 简化的TextWatcher实现
    private static abstract class TextWatcherAdapter implements android.text.TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(android.text.Editable s) {}
    }
}