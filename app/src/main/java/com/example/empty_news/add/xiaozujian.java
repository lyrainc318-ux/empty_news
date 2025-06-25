package com.example.empty_news.add;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.empty_news.R;

import java.util.ArrayList;
import java.util.List;

public class xiaozujian extends Activity {

    private static final int REQUEST_CODE_PERMISSIONS = 1001;
    private EditText urlEditText;
    private EditText nameEditText;
    private Button installButton;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("ShortcutData", Context.MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.WHITE);

        // URL输入框
        urlEditText = new EditText(this);
        urlEditText.setHint("Enter URL or text");
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        urlParams.setMargins(50, 100, 50, 20);
        urlEditText.setLayoutParams(urlParams);

        // 名称输入框
        nameEditText = new EditText(this);
        nameEditText.setHint("Shortcut name");
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        nameParams.setMargins(50, 20, 30, 20);
        nameEditText.setLayoutParams(nameParams);

        // 安装按钮
        installButton = new Button(this);
        installButton.setText("Install");
        installButton.setBackgroundColor(Color.RED);
        installButton.setTextColor(Color.WHITE);
        installButton.setPadding(20, 10, 20, 10);
        installButton.setBackground(getRoundedBackground(Color.RED));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 0, 50, 100);
        buttonParams.gravity = android.view.Gravity.RIGHT;
        installButton.setLayoutParams(buttonParams);

        installButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createShortcut();
            }
        });

        layout.addView(urlEditText);
        layout.addView(nameEditText);
        layout.addView(installButton);

        setContentView(layout);

        checkPermissions();
    }

    private void checkPermissions() {
        List<String> permissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        if (permissions.size() > 0) {
            String[] perms = permissions.toArray(new String[0]);
            ActivityCompat.requestPermissions(this, perms, REQUEST_CODE_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (!allGranted) {
                Toast.makeText(this, "Permissions required for shortcut creation", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createShortcut() {
        String content = urlEditText.getText().toString().trim();
        String name = nameEditText.getText().toString().trim();

        if (content.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // 保存数据
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String key = "shortcut_" + System.currentTimeMillis();
        editor.putString(key + "_content", content);
        editor.putString(key + "_name", name);
        editor.apply();

        // 使用动态快捷方式API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);

            if (shortcutManager != null) {
                // 创建Intent
                Intent shortcutIntent = new Intent(this, ShortcutActivity.class);
                shortcutIntent.putExtra("content", content);
                shortcutIntent.putExtra("name", name);
                shortcutIntent.setAction(Intent.ACTION_MAIN);
                shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                // 创建快捷方式图标
                Bitmap iconBitmap = createShortcutIcon();
                android.graphics.drawable.Icon icon = android.graphics.drawable.Icon.createWithBitmap(iconBitmap);

                // 创建快捷方式信息
                ShortcutInfo shortcut = new ShortcutInfo.Builder(this, key)
                        .setIntent(shortcutIntent)
                        .setShortLabel(name)
                        .setLongLabel(name)
                        .setIcon(icon)
                        .build();

                // 添加快捷方式
                if (shortcutManager.isRequestPinShortcutSupported()) {
                    shortcutManager.requestPinShortcut(shortcut, null);
                    Toast.makeText(this, "Shortcut created successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Shortcut creation not supported", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            // 旧版本Android的处理
            Intent shortcutIntent = new Intent(this, ShortcutActivity.class);
            shortcutIntent.putExtra("content", content);
            shortcutIntent.putExtra("name", name);
            shortcutIntent.setAction(Intent.ACTION_MAIN);

            Intent intent = new Intent();
            intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
            intent.putExtra(Intent.EXTRA_SHORTCUT_NAME, name);
            intent.putExtra(Intent.EXTRA_SHORTCUT_ICON, createShortcutIcon());
            intent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");

            sendBroadcast(intent);
            Toast.makeText(this, "Shortcut created (legacy method)", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap createShortcutIcon() {
        int size = 256;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 白色背景
        canvas.drawColor(Color.WHITE);

        // 绘制图标
        Drawable iconDrawable = ContextCompat.getDrawable(this, R.drawable.qqqq);
        if (iconDrawable != null) {
            iconDrawable.setBounds(64, 64, size - 64, size - 64);
            iconDrawable.draw(canvas);
        } else {
            // 如果找不到图标，绘制一个简单的占位符
            Paint paint = new Paint();
            paint.setColor(Color.GRAY);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(size / 2, size / 2, size / 3, paint);
        }

        return bitmap;
    }

    private Drawable getRoundedBackground(int color) {
        android.graphics.drawable.GradientDrawable drawable =
                new android.graphics.drawable.GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(20);
        return drawable;
    }

    // 作为内部静态类定义，以解决找不到符号的问题
    public static class ShortcutActivity extends Activity {

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            String content = getIntent().getStringExtra("content");
            String name = getIntent().getStringExtra("name");

            if (content != null) {
                // 检查是否是URL
                if (content.startsWith("http://") || content.startsWith("https://")) {
                    // 打开内置浏览器
                    openBrowser(content);
                } else {
                    // 打开文本查看器
                    openTextViewer(content, name);
                }
            }
        }

        private void openBrowser(String url) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
            finish();
        }

        private void openTextViewer(String text, String title) {
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setBackgroundColor(Color.WHITE);

            TextView textView = new TextView(this);
            textView.setText(text);
            textView.setTextColor(Color.BLACK);
            textView.setTextSize(16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            params.setMargins(50, 50, 50, 50);
            textView.setLayoutParams(params);

            layout.addView(textView);
            setContentView(layout);
        }
    }
}