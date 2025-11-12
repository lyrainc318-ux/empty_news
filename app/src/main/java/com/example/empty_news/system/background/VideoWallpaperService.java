// src/main/java/com/example/empty_news/system/background/VideoWallpaperService.java
package com.example.empty_news.system.background;

import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.media.MediaPlayer;
import android.net.Uri;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.SurfaceHolder;

import androidx.annotation.NonNull;

import java.io.IOException;

public class VideoWallpaperService extends WallpaperService {
    private static final String TAG = "VideoWallpaperService";
    private static final String PREFS_NAME = "VideoWallpaperPrefs";
    private static final String KEY_SELECTED_VIDEO_URI = "SelectedVideoUri";

    @Override
    public Engine onCreateEngine() {
        return new VideoWallpaperEngine();
    }

    private class VideoWallpaperEngine extends Engine {
        private MediaPlayer mediaPlayer;
        private SurfaceHolder surfaceHolder;
        private Uri videoUri;
        private boolean active = true;

        public VideoWallpaperEngine() {
            super();
            // 从 SharedPreferences 加载存储的视频 URI
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String uriString = prefs.getString(KEY_SELECTED_VIDEO_URI, null);
            if (uriString != null) {
                videoUri = Uri.parse(uriString);
                Log.d(TAG, "Loaded video URI from preferences: " + videoUri);
            } else {
                Log.d(TAG, "No video URI found in preferences.");
            }
        }

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            this.surfaceHolder = surfaceHolder;
            // 设置像素格式，对于视频播放通常使用 PixelFormat.RGBA_8888 或 PixelFormat.OPAQUE
            // PixelFormat.FORMAT_UNKNOWN 通常也能工作，但明确指定更安全
            this.surfaceHolder.setFormat(PixelFormat.RGBA_8888);
            this.surfaceHolder.setSizeFromLayout(); // 从布局获取尺寸
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            Log.d(TAG, "onSurfaceCreated");
            // Surface 已创建，可以准备播放视频
            prepareMediaPlayer();
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            Log.d(TAG, "onSurfaceChanged: " + width + "x" + height);
            // Surface 尺寸改变，如果 MediaPlayer 已准备好，可以调整其输出
            // 通常 MediaPlayer 会自动适应 Surface 尺寸
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            Log.d(TAG, "onSurfaceDestroyed");
            active = false;
            releaseMediaPlayer();
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            Log.d(TAG, "onDestroy");
            releaseMediaPlayer();
        }

        private void prepareMediaPlayer() {
            if (videoUri == null) {
                Log.w(TAG, "No video URI to play.");
                return;
            }

            if (mediaPlayer != null) {
                releaseMediaPlayer();
            }

            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(getApplicationContext(), videoUri);
                // 修复：直接使用 surfaceHolder.getSurface()
                mediaPlayer.setSurface(surfaceHolder.getSurface());
                mediaPlayer.setLooping(true); // 设置循环播放
                mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer mp) {
                        Log.d(TAG, "MediaPlayer prepared, starting playback.");
                        if (active) { // 确保引擎仍然处于活动状态
                            mp.start();
                        }
                    }
                });
                mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                    @Override
                    public boolean onError(MediaPlayer mp, int what, int extra) {
                        Log.e(TAG, "MediaPlayer error: what=" + what + ", extra=" + extra);
                        // 可以在这里尝试处理错误，比如显示一个默认画面或停止壁纸
                        // 对于简单实现，这里仅记录错误
                        return false; // 返回 false 表示错误已处理（但播放失败）
                    }
                });
                mediaPlayer.prepareAsync(); // 异步准备，避免阻塞 UI 线程

            } catch (IOException e) {
                Log.e(TAG, "Error setting data source for MediaPlayer: " + e.getMessage());
                e.printStackTrace();
                // 播放失败，可以显示错误提示或默认画面
            }
        }

        private void releaseMediaPlayer() {
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "MediaPlayer released.");
            }
        }

        // 可选：处理壁纸的可见性变化
        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            if (mediaPlayer != null) {
                if (visible) {
                    Log.d(TAG, "Wallpaper became visible, starting playback.");
                    mediaPlayer.start();
                } else {
                    Log.d(TAG, "Wallpaper became invisible, pausing playback.");
                    mediaPlayer.pause(); // 暂停播放以节省资源
                }
            }
        }
    }
}