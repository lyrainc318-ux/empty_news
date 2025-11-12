package com.example.empty_news.system;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import java.util.ArrayList;
import java.util.List;

public class video extends AppCompatActivity {

    private static final int REQUEST_PERMISSION = 100;
    private List<String> videoPaths = new ArrayList<>();
    private int currentIndex = 0;
    private VideoView videoView;
    private FrameLayout container;
    private GestureDetector gestureDetector;
    private boolean isVideoPrepared = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主容器
        container = new FrameLayout(this);
        container.setBackgroundColor(0xFFFFFFFF); // 白色背景

        // 创建VideoView
        videoView = new VideoView(this);
        FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        videoView.setLayoutParams(videoParams);
        container.addView(videoView);

        // 创建手势检测器
        gestureDetector = new GestureDetector(this, new VideoGestureListener());

        // 设置触摸监听
        container.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

        // 设置VideoView准备监听
        videoView.setOnPreparedListener(mp -> {
            isVideoPrepared = true;
            mp.start();
            mp.setLooping(true);
        });

        videoView.setOnCompletionListener(mp -> {
            mp.seekTo(0);
            mp.start();
        });

        setContentView(container);

        // 检查权限并加载视频
        checkPermissionAndLoadVideos();
    }

    private void checkPermissionAndLoadVideos() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_PERMISSION);
                return;
            }
        }
        loadVideosFromGallery();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadVideosFromGallery();
            } else {
                // 权限被拒绝，显示提示
                TextView permissionDenied = new TextView(this);
                permissionDenied.setText("需要存储权限来访问视频");
                permissionDenied.setTextSize(18);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                params.gravity = android.view.Gravity.CENTER;
                permissionDenied.setLayoutParams(params);
                container.addView(permissionDenied);
            }
        }
    }

    private void loadVideosFromGallery() {
        String[] projection = {
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION
        };

        Cursor cursor = getContentResolver().query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                MediaStore.Video.Media.DATE_ADDED + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA));
                videoPaths.add(path);
            }
            cursor.close();
        }

        if (!videoPaths.isEmpty()) {
            playVideo(currentIndex);
        } else {
            // 没有找到视频
            TextView noVideos = new TextView(this);
            noVideos.setText("没有找到视频文件");
            noVideos.setTextSize(18);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.gravity = android.view.Gravity.CENTER;
            noVideos.setLayoutParams(params);
            container.addView(noVideos);
        }
    }

    private void playVideo(int index) {
        if (index >= 0 && index < videoPaths.size()) {
            String videoPath = videoPaths.get(index);
            videoView.setVideoURI(Uri.parse(videoPath));
            isVideoPrepared = false;
        }
    }

    private void nextVideo() {
        if (videoPaths.isEmpty()) return;

        currentIndex++;
        if (currentIndex >= videoPaths.size()) {
            currentIndex = 0; // 循环播放
        }
        playVideo(currentIndex);
    }

    private void previousVideo() {
        if (videoPaths.isEmpty()) return;

        currentIndex--;
        if (currentIndex < 0) {
            currentIndex = videoPaths.size() - 1; // 循环播放
        }
        playVideo(currentIndex);
    }

    private class VideoGestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            float diffY = e2.getY() - e1.getY();
            float diffX = e2.getX() - e1.getX();

            if (Math.abs(diffX) > Math.abs(diffY)) {
                // 水平滑动，忽略
                return super.onFling(e1, e2, velocityX, velocityY);
            } else if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                if (diffY > 0) {
                    // 向下滑动 - 播放上一个视频
                    previousVideo();
                } else {
                    // 向上滑动 - 播放下一个视频
                    nextVideo();
                }
                return true;
            }
            return super.onFling(e1, e2, velocityX, velocityY);
        }
    }
}