package com.example.empty_news.webkit;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.empty_news.R;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class story extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private ListView listView;
    private List<String> txtFiles = new ArrayList<>();
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private int denyCount = 0; // 拒绝次数计数器

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.story);

        listView = findViewById(R.id.listView);
        setupListViewClick();
        checkCriticalPermission();
    }

    private void setupListViewClick() {
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String filePath = txtFiles.get(position);
            openTextFile(filePath);
        });
    }

    private void checkCriticalPermission() {
        if (isPermissionGranted()) {
            loadTxtFiles();
        } else {
            showMandatoryPermissionDialog();
        }
    }

    private boolean isPermissionGranted() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void showMandatoryPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("必需权限说明")
                .setMessage("本应用需要文件访问权限来实现以下核心功能：\n\n" +
                        "1. 扫描本地TXT小说文件\n" +
                        "2. 记录您的阅读进度\n" +
                        "3. 支持本地书籍导入\n\n" +
                        "拒绝授权将无法使用任何功能")
                .setPositiveButton("立即授权", (d, w) -> handlePermissionRequest())
                .setNegativeButton("退出应用", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void handlePermissionRequest() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                Manifest.permission.READ_EXTERNAL_STORAGE)) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            jumpToPermissionSettings();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadTxtFiles();
            } else {
                handlePermissionDenial();
            }
        }
    }

    private void handlePermissionDenial() {
        denyCount++;
        if (denyCount >= 3) {
            showFinalWarning();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("权限未授予")
                    .setMessage("需要您手动开启文件权限，是否立即跳转到权限设置页面？")
                    .setPositiveButton("立即设置", (d, w) -> jumpToPermissionSettings())
                    .setNegativeButton("取消", (d, w) -> checkCriticalPermission())
                    .show();
        }
    }

    private void showFinalWarning() {
        new AlertDialog.Builder(this)
                .setMessage("您已多次拒绝权限，30秒后应用将自动退出")
                .setPositiveButton("最后授权机会", (d, w) -> jumpToPermissionSettings())
                .setNegativeButton("确认退出", (d, w) -> finish())
                .setCancelable(false)
                .show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isPermissionGranted()) {
                finishAffinity();
            }
        }, 30000);
    }

    private void jumpToPermissionSettings() {
        try {
            // 尝试通用跳转方式
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:" + getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // 尝试厂商特定跳转
            Intent[] vendorIntents = {
                    // 小米
                    new Intent("miui.intent.action.APP_PERM_EDITOR")
                            .setClassName("com.miui.securitycenter",
                                    "com.miui.permcenter.permissions.PermissionsEditorActivity")
                            .putExtra("extra_pkgname", getPackageName()),
                    // 华为
                    new Intent()
                            .setClassName("com.huawei.systemmanager",
                            "com.huawei.permissionmanager.ui.MainActivity")
            };

            // 按优先级尝试启动
            for (Intent vendorIntent : vendorIntents) {
                try {
                    startActivity(vendorIntent);
                    return;
                } catch (ActivityNotFoundException ignored) {
                }
            }

            // 回退通用方式
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "跳转失败，请手动到设置中开启权限", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从设置返回时自动检查
        if (isPermissionGranted()) {
            loadTxtFiles();
        } else if (denyCount > 0) {
            checkCriticalPermission();
        }
    }

    private void loadTxtFiles() {
        showLoading();
        executor.execute(() -> {
            txtFiles.clear();
            try (Cursor cursor = getContentResolver().query(
                    MediaStore.Files.getContentUri("external"),
                    new String[]{MediaStore.Files.FileColumns.DATA},
                    MediaStore.Files.FileColumns.DATA + " LIKE ?",
                    new String[]{"%.txt"},
                    MediaStore.Files.FileColumns.DATE_ADDED + " DESC")) {

                if (cursor != null) {
                    int pathIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA);
                    while (cursor.moveToNext()) {
                        String path = cursor.getString(pathIndex);
                        if (path != null) {
                            txtFiles.add(path);
                        }
                    }
                }

                mainHandler.post(() -> {
                    updateListView();
                    hideLoading();
                });
            } catch (Exception e) {
                mainHandler.post(() ->
                        Toast.makeText(this, "加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateListView() {
        if (txtFiles.isEmpty()) {
            Toast.makeText(this, "未找到任何TXT文件", Toast.LENGTH_SHORT).show();
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, txtFiles);
        listView.setAdapter(adapter);
    }

    private void openTextFile(String path) {
        try {
            File file = new File(path);
            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    file);

            Intent intent = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "text/plain")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "没有可用的文本查看器", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "打开文件失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoading() {
        findViewById(R.id.progressBar).setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        findViewById(R.id.progressBar).setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}