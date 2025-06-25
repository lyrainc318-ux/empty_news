package com.example.empty_news.webkit;

import android.Manifest;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;

import com.example.empty_news.R;
import com.example.empty_news.webkit.AudioAdapter;
import com.example.empty_news.webkit.AudioFile;

import java.util.ArrayList;
import java.util.List;

public class music extends AppCompatActivity implements LoaderManager.LoaderCallbacks<Cursor> {

    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final int AUDIO_LOADER_ID = 1002;
    private static final String[] PROJECTION = {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
    };

    private ListView listView;
    private TextView emptyView;
    private AudioAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.music);

        listView = findViewById(R.id.listView);
        emptyView = findViewById(R.id.emptyView);
        listView.setEmptyView(emptyView);

        debugPermissionStatus();
        checkStoragePermission();
    }

    private void checkStoragePermission() {
        if (shouldRequestPermission()) {
            showPermissionRationale();
        } else {
            initLoader();
        }
    }

    private boolean shouldRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用作用域存储，不需要权限
            return false;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED;
        }
    }

    private void showPermissionRationale() {
        String message;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            message = "需要访问您的音乐文件来显示音乐列表";
        } else {
            message = "需要存储权限来扫描设备上的音乐文件";
        }

        new AlertDialog.Builder(this)
                .setTitle("权限要求")
                .setMessage(message)
                .setPositiveButton("授予权限", (dialog, which) -> {
                    if (shouldShowPermissionRationale()) {
                        requestPermission();
                    } else {
                        openAppSettings();
                    }
                })
                .setNegativeButton("取消", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private boolean shouldShowPermissionRationale() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            return ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    private void requestPermission() {
        String[] requiredPermissions = getRequiredPermissions();
        if (requiredPermissions.length > 0) {
            ActivityCompat.requestPermissions(
                    this,
                    requiredPermissions,
                    PERMISSION_REQUEST_CODE
            );
        }
    }

    private String[] getRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return new String[]{Manifest.permission.READ_MEDIA_AUDIO};
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        }
        return new String[0];
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initLoader();
            } else {
                handlePermissionDenied();
            }
        }
    }

    private void handlePermissionDenied() {
        if (!shouldShowPermissionRationale()) {
            new AlertDialog.Builder(this)
                    .setTitle("权限被永久拒绝")
                    .setMessage("请到系统设置中启用权限：\n设置 → 应用 → 本应用 → 权限")
                    .setPositiveButton("打开设置", (d, w) -> openAppSettings())
                    .setNegativeButton("退出", (d, w) -> finish())
                    .show();
        } else {
            showPermissionRationale();
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void initLoader() {
        LoaderManager.getInstance(this).initLoader(AUDIO_LOADER_ID, null, this);
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        return new CursorLoader(this,
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                PROJECTION,
                MediaStore.Audio.Media.IS_MUSIC + " != 0",
                null,
                MediaStore.Audio.Media.TITLE + " ASC");
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        List<AudioFile> audioFiles = new ArrayList<>();

        if (data != null && data.moveToFirst()) {
            do {
                long id = data.getLong(data.getColumnIndexOrThrow(MediaStore.Audio.Media._ID));
                String title = data.getString(data.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE));
                String artist = data.getString(data.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST));
                long duration = data.getLong(data.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION));
                Uri uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);

                audioFiles.add(new AudioFile(title, artist, uri.toString(), duration));
            } while (data.moveToNext());
        }

        updateUI(audioFiles);
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {
        updateUI(new ArrayList<>());
    }

    private void updateUI(List<AudioFile> audioFiles) {
        if (adapter == null) {
            adapter = new AudioAdapter(this, audioFiles);
            listView.setAdapter(adapter);
        } else {
            adapter.updateData(audioFiles);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 处理从设置返回的情况
        if (shouldRequestPermission()) {
            checkStoragePermission();
        } else {
            initLoader();
        }
    }

    private void debugPermissionStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Log.d("PermissionDebug", "READ_MEDIA_AUDIO: " +
                    (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                            == PackageManager.PERMISSION_GRANTED));
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Log.d("PermissionDebug", "READ_EXTERNAL_STORAGE: " +
                    (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                            == PackageManager.PERMISSION_GRANTED));
        }
    }
}