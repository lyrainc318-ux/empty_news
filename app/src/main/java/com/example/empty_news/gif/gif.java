package com.example.empty_news.gif;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;
import com.example.empty_news.gif.widget.SquareFrameLayout;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class gif extends AppCompatActivity {
    private static final int PICK_BACKGROUND = 1;

    private ImageView ivBackground;
    private TextView tvTitle, tvAuthor;
    private EditText etTitle, etAuthor;
    private SquareFrameLayout previewContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gif);
        initViews();
        removeWatermark();
    }

    private void initViews() {
        ivBackground = findViewById(R.id.ivBackground);
        tvTitle = findViewById(R.id.tvTitle);
        tvAuthor = findViewById(R.id.tvAuthor);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        previewContainer = findViewById(R.id.previewContainer);
        setupTextViewColorToggle(tvTitle);
        setupTextViewColorToggle(tvAuthor);

        findViewById(R.id.btnSelectBackground).setOnClickListener(v -> pickImage(PICK_BACKGROUND));
        findViewById(R.id.btnSave).setOnClickListener(v -> saveCover());
        setupTextWatchers();
    }

    private void removeWatermark() {
        ImageView ivLogo = findViewById(R.id.ivLogo);
        if (ivLogo != null) {
            ivLogo.setVisibility(View.GONE);
        }
    }

    private void setupTextViewColorToggle(TextView textView) {
        textView.setOnClickListener(v -> {
            int currentColor = textView.getCurrentTextColor();
            int newColor = (currentColor == Color.WHITE) ? Color.BLACK : Color.WHITE;
            textView.setTextColor(newColor);

            // 根据文字颜色自动调整阴影
            textView.setShadowLayer(
                    4f, // 保持原有阴影半径
                    0f, 0f,
                    (newColor == Color.WHITE) ? 0x80000000 : 0x80FFFFFF // 根据颜色切换阴影
            );
        });
    }

    private void setupTextWatchers() {
        etTitle.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvTitle.setText(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etAuthor.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvAuthor.setText(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            try (InputStream is = getContentResolver().openInputStream(data.getData())) {
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                ivBackground.setImageBitmap(bitmap);
            } catch (Exception e) {
                Toast.makeText(this, "图片加载失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveCover() {
        try {
            // 确保布局完成
            previewContainer.measure(
                    View.MeasureSpec.makeMeasureSpec(previewContainer.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(previewContainer.getHeight(), View.MeasureSpec.EXACTLY)
            );
            previewContainer.layout(0, 0, previewContainer.getMeasuredWidth(), previewContainer.getMeasuredHeight());

            // 生成截图
            previewContainer.setDrawingCacheEnabled(true);
            Bitmap bitmap = Bitmap.createBitmap(previewContainer.getDrawingCache());
            previewContainer.setDrawingCacheEnabled(false);

            // 确保正方形输出
            if (bitmap.getWidth() != bitmap.getHeight()) {
                int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, size, size);
            }

            saveToGallery(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveToGallery(Bitmap bitmap) throws IOException {
        String fileName = "cover_" + System.currentTimeMillis() + ".jpg";
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
        }

        ContentResolver resolver = getContentResolver();
        Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        try (OutputStream out = resolver.openOutputStream(uri)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            Toast.makeText(this, "封面已保存至相册", Toast.LENGTH_SHORT).show();
        }
    }
}