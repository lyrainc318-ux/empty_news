package com.example.empty_news.kit;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.FrameLayout.LayoutParams;

import com.example.empty_news.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

public class QrGeneratorActivity extends AppCompatActivity {

    private EditText etInput;
    private ImageView ivQrCode;
    private Button btnGenerate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_generator);

        etInput = findViewById(R.id.etInput);
        ivQrCode = findViewById(R.id.ivQrCode);
        btnGenerate = findViewById(R.id.btnGenerate);

        // 初始化时隐藏二维码
        ivQrCode.setVisibility(View.GONE);

        btnGenerate.setOnClickListener(v -> generateQrCode());

        etInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                generateQrCode();
                return true;
            }
            return false;
        });
    }

    private void generateQrCode() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Bitmap bitmap = encodeAsBitmap(text);

            // 隐藏输入控件
            etInput.setVisibility(View.GONE);
            btnGenerate.setVisibility(View.GONE);

            // 显示二维码并设置居中
            ivQrCode.setVisibility(View.VISIBLE);
            LayoutParams params = (LayoutParams) ivQrCode.getLayoutParams();
            params.gravity = Gravity.CENTER;
            ivQrCode.setLayoutParams(params);

            ivQrCode.setImageBitmap(bitmap);

        } catch (WriterException e) {
            Toast.makeText(this, "生成失败", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    // 保持原有encodeAsBitmap方法不变
    private Bitmap encodeAsBitmap(String str) throws WriterException {
        BitMatrix result;
        try {
            result = new MultiFormatWriter().encode(str,
                    BarcodeFormat.QR_CODE, 500, 500, null);
        } catch (IllegalArgumentException iae) {
            return null;
        }

        int w = result.getWidth();
        int h = result.getHeight();
        int[] pixels = new int[w * h];
        for (int y = 0; y < h; y++) {
            int offset = y * w;
            for (int x = 0; x < w; x++) {
                pixels[offset + x] = result.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h);
        return bitmap;
    }
}