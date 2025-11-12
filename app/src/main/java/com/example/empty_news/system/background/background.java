package com.example.empty_news.system.background;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class background extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_VIDEO = 100;
    // 用于持久化存储的 SharedPreferences 文件名和键
    private static final String PREFS_NAME = "VideoWallpaperPrefs";
    private static final String KEY_SELECTED_VIDEO_URI = "SelectedVideoUri";

    private VideoView videoView;
    private Button buttonSelectVideo;
    // private Button buttonSetAsWallpaper; // 移除按钮
    private Uri selectedVideoUri;
    private MediaController mediaController;

    private LinearLayout videoListContainer;
    private List<Uri> selectedVideoUris = new ArrayList<>();
    private static final String TAG = "BackgroundActivity";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createMainLayout());

        initializeViews();
        setupClickListeners();
        loadStoredVideoUri(); // 1. 启动时加载存储的URI
    }

    private View createMainLayout() {
        FrameLayout rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(android.graphics.Color.WHITE);

        LinearLayout mainContainer = new LinearLayout(this);
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        FrameLayout.LayoutParams mainContainerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        mainContainer.setLayoutParams(mainContainerParams);

        buttonSelectVideo = new Button(this);
        buttonSelectVideo.setText("选择视频文件");
        int margin = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams selectBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        selectBtnParams.setMargins(margin, margin, margin, margin);
        buttonSelectVideo.setLayoutParams(selectBtnParams);

        videoListContainer = new LinearLayout(this);
        videoListContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        );
        videoListContainer.setLayoutParams(listParams);

        videoView = new VideoView(this);
        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        );
        // videoView.setBackgroundColor(android.graphics.Color.WHITE);

        // 2. 移除底部按钮容器和“设为壁纸”按钮
        // FrameLayout buttonContainer = new FrameLayout(this);
        // ... (不再创建和添加 buttonSetAsWallpaper 和 buttonContainer)

        mainContainer.addView(buttonSelectVideo);
        mainContainer.addView(videoListContainer);
        mainContainer.addView(videoView, videoParams);

        rootLayout.addView(mainContainer);
        // rootLayout.addView(buttonContainer); // 不再添加按钮容器

        return rootLayout;
    }

    private void initializeViews() {
        mediaController = new MediaController(this);
        videoView.setMediaController(mediaController);
        videoView.setOnPreparedListener(mp -> {
            Log.d(TAG, "Video prepared, setting looping.");
            mp.setLooping(true);
            videoView.start();
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "MediaPlayer error: what=" + what + ", extra=" + extra);
            Toast.makeText(background.this, "播放视频出错 (错误代码: " + what + ")", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void setupClickListeners() {
        buttonSelectVideo.setOnClickListener(v -> {
            openDocumentPicker();
        });
        // 3. 移除 buttonSetAsWallpaper 的点击监听器
    }

    private void openDocumentPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        startActivityForResult(intent, REQUEST_CODE_PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_VIDEO && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    try {
                        // 4. 获取持久化 URI 权限
                        final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        getContentResolver().takePersistableUriPermission(selectedUri, takeFlags);
                        Log.d(TAG, "Persistable URI permission granted for: " + selectedUri);
                    } catch (SecurityException e) {
                        Log.w(TAG, "Could not take persistable URI permission: " + e.getMessage());
                    }

                    // 5. 添加到列表并显示
                    selectedVideoUris.add(selectedUri);
                    displayVideoInList(selectedUri);

                    // 6. 设置为当前视频并自动播放
                    selectedVideoUri = selectedUri;
                    try {
                        videoView.setVideoURI(selectedUri);
                        videoView.seekTo(0);
                        videoView.start();
                        Toast.makeText(this, "视频已选择并自动设置为壁纸", Toast.LENGTH_SHORT).show(); // 通知用户
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading video URI: " + selectedUri, e);
                        e.printStackTrace();
                        Toast.makeText(this, "无法加载视频: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    // 7. 存储新的URI
                    saveVideoUri(selectedUri);
                } else {
                    Log.w(TAG, "Received null URI from ACTION_OPEN_DOCUMENT");
                }
            } else {
                Log.w(TAG, "Received null data from ACTION_OPEN_DOCUMENT");
            }
        }
    }

    // 8. 保存URI到SharedPreferences
    private void saveVideoUri(Uri uri) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        if (uri != null) {
            editor.putString(KEY_SELECTED_VIDEO_URI, uri.toString());
        } else {
            editor.remove(KEY_SELECTED_VIDEO_URI); // 如果URI为空，移除键
        }
        editor.apply(); // 使用apply()异步保存
        Log.d(TAG, "Saved URI to SharedPreferences: " + (uri != null ? uri.toString() : "null"));
    }

    // 9. 从SharedPreferences加载URI
    private void loadStoredVideoUri() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(KEY_SELECTED_VIDEO_URI, null);
        if (uriString != null) {
            Uri storedUri = Uri.parse(uriString);
            // 尝试使用存储的URI加载视频
            try {
                videoView.setVideoURI(storedUri);
                videoView.seekTo(0); // 从头开始播放
                videoView.start(); // 自动播放
                Log.d(TAG, "Loaded URI from SharedPreferences: " + storedUri.toString());
                // 可选：将加载的URI添加到列表中，方便用户查看
                selectedVideoUri = storedUri;
                selectedVideoUris.add(storedUri);
                displayVideoInList(storedUri);
            } catch (Exception e) {
                Log.e(TAG, "Error loading stored video URI: " + storedUri, e);
                // 如果加载失败，可能权限已失效或文件被移动/删除
                // 可以选择清除存储的URI
                saveVideoUri(null);
                Toast.makeText(this, "无法加载之前保存的视频，可能已被移动或权限已失效", Toast.LENGTH_LONG).show();
            }
        } else {
            Log.d(TAG, "No stored URI found in SharedPreferences.");
        }
    }


    private void displayVideoInList(Uri uri) {
        Button videoItemButton = new Button(this);
        String fileName = getFileName(uri);
        videoItemButton.setText(fileName);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int margin = (int) (8 * getResources().getDisplayMetrics().density);
        params.setMargins(margin, margin / 2, margin, margin / 2);
        videoItemButton.setLayoutParams(params);

        final Uri finalUri = uri;
        videoItemButton.setOnClickListener(v -> {
            selectedVideoUri = finalUri;
            try {
                videoView.setVideoURI(selectedVideoUri);
                videoView.seekTo(0);
                videoView.start();
                Toast.makeText(background.this, "已选择: " + fileName, Toast.LENGTH_SHORT).show();
                // 10. 当用户从列表选择视频时，也更新存储的URI
                saveVideoUri(selectedVideoUri);
            } catch (Exception e) {
                Log.e(TAG, "Error loading video URI on click: " + finalUri, e);
                e.printStackTrace();
                Toast.makeText(background.this, "无法加载视频: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        videoListContainer.addView(videoItemButton);
    }

    private String getFileName(Uri uri) {
        String fileName = "未知视频";
        if (uri != null) {
            String path = uri.getLastPathSegment();
            if (path != null) {
                int lastSlashIndex = path.lastIndexOf('/');
                if (lastSlashIndex != -1 && lastSlashIndex < path.length() - 1) {
                    fileName = path.substring(lastSlashIndex + 1);
                } else {
                    fileName = path;
                }
            }
        }
        return fileName;
    }
}