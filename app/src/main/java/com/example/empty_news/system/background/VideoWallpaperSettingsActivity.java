// src/main/java/com/example/empty_news/system/VideoWallpaperSettingsActivity.java
package com.example.empty_news.system.background;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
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

public class VideoWallpaperSettingsActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_VIDEO = 100;
    private static final int REQUEST_CODE_SET_WALLPAPER = 101; // 用于请求打开壁纸设置
    private static final String PREFS_NAME = "VideoWallpaperPrefs";
    private static final String KEY_SELECTED_VIDEO_URI = "SelectedVideoUri";

    private VideoView videoView;
    private Button buttonSelectVideo;
    private Button buttonOpenWallpaperSettings; // 新增按钮
    private Uri selectedVideoUri;
    private MediaController mediaController;

    private LinearLayout videoListContainer;
    private List<Uri> selectedVideoUris = new ArrayList<>();
    private static final String TAG = "VidWallpaperSettingsAct";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createMainLayout());

        initializeViews();
        setupClickListeners();
        loadStoredVideoUri();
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

        buttonOpenWallpaperSettings = new Button(this); // 创建新按钮
        buttonOpenWallpaperSettings.setText("设置为壁纸 (需手动启用)");
        LinearLayout.LayoutParams settingsBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        settingsBtnParams.setMargins(margin, margin, margin, margin);
        buttonOpenWallpaperSettings.setLayoutParams(settingsBtnParams);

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

        mainContainer.addView(buttonSelectVideo);
        mainContainer.addView(buttonOpenWallpaperSettings); // 添加新按钮
        mainContainer.addView(videoListContainer);
        mainContainer.addView(videoView, videoParams);

        rootLayout.addView(mainContainer);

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
            Toast.makeText(VideoWallpaperSettingsActivity.this, "播放视频出错 (错误代码: " + what + ")", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void setupClickListeners() {
        buttonSelectVideo.setOnClickListener(v -> {
            openDocumentPicker();
        });

        buttonOpenWallpaperSettings.setOnClickListener(v -> { // 设置按钮点击事件
            // 建议用户去系统设置中启用
            Toast.makeText(VideoWallpaperSettingsActivity.this, "请选择 '动态壁纸' 并找到 'VideoWallpaperService' 来启用。", Toast.LENGTH_LONG).show();
            // 尝试打开壁纸设置页面 (这会打开一个包含多种壁纸类型的页面)
            // 使用硬编码字符串以兼容较低的 API 级别
            Intent intent = new Intent("android.settings.WALLPAPER_SETTINGS");
            // 或者尝试打开动态壁纸设置 (API 24+)
            // Intent intent = new Intent(Settings.ACTION_LIVE_WALLPAPER_SETTINGS);
            try {
                startActivity(intent);
            } catch (android.content.ActivityNotFoundException e) {
                Log.e(TAG, "Could not open wallpaper settings: " + e.getMessage());
                Toast.makeText(VideoWallpaperSettingsActivity.this, "无法打开壁纸设置，请手动进入。", Toast.LENGTH_SHORT).show();
            }
        });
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
                        // 获取持久化 URI 权限
                        final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        getContentResolver().takePersistableUriPermission(selectedUri, takeFlags);
                        Log.d(TAG, "Persistable URI permission granted for: " + selectedUri);
                    } catch (SecurityException e) {
                        Log.w(TAG, "Could not take persistable URI permission: " + e.getMessage());
                    }

                    // 添加到列表并显示
                    selectedVideoUris.add(selectedUri);
                    displayVideoInList(selectedUri);

                    // 设置为当前视频并自动播放
                    selectedVideoUri = selectedUri;
                    try {
                        videoView.setVideoURI(selectedUri);
                        videoView.seekTo(0);
                        videoView.start();
                        // 修改 Toast 提示，不再说“设置为壁纸”
                        Toast.makeText(this, "视频已选择，但需手动启用壁纸服务", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading video URI: " + selectedUri, e);
                        e.printStackTrace();
                        Toast.makeText(this, "无法加载视频: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    // 存储新的URI
                    saveVideoUri(selectedUri);
                } else {
                    Log.w(TAG, "Received null URI from ACTION_OPEN_DOCUMENT");
                }
            } else {
                Log.w(TAG, "Received null data from ACTION_OPEN_DOCUMENT");
            }
        }
    }

    private void saveVideoUri(Uri uri) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        if (uri != null) {
            editor.putString(KEY_SELECTED_VIDEO_URI, uri.toString());
        } else {
            editor.remove(KEY_SELECTED_VIDEO_URI);
        }
        editor.apply();
        Log.d(TAG, "Saved URI to SharedPreferences: " + (uri != null ? uri.toString() : "null"));
    }

    private void loadStoredVideoUri() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(KEY_SELECTED_VIDEO_URI, null);
        if (uriString != null) {
            Uri storedUri = Uri.parse(uriString);
            try {
                videoView.setVideoURI(storedUri);
                videoView.seekTo(0);
                videoView.start();
                Log.d(TAG, "Loaded URI from SharedPreferences: " + storedUri.toString());
                selectedVideoUri = storedUri;
                selectedVideoUris.add(storedUri);
                displayVideoInList(storedUri);
            } catch (Exception e) {
                Log.e(TAG, "Error loading stored video URI: " + storedUri, e);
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
                Toast.makeText(VideoWallpaperSettingsActivity.this, "已选择: " + fileName, Toast.LENGTH_SHORT).show();
                saveVideoUri(selectedVideoUri);
            } catch (Exception e) {
                Log.e(TAG, "Error loading video URI on click: " + finalUri, e);
                e.printStackTrace();
                Toast.makeText(VideoWallpaperSettingsActivity.this, "无法加载视频: " + e.getMessage(), Toast.LENGTH_LONG).show();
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