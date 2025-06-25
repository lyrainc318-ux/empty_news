// VideoGalleryActivity.java
package com.example.empty_news.webkit;

import com.example.empty_news.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class video extends AppCompatActivity {
    private static final int STORAGE_PERMISSION_CODE = 2024;
    private RecyclerView videoRecyclerView;
    private VideoGalleryAdapter mediaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_gallery);

        initializeUIComponents();
        verifyStoragePermissions();
    }

    private void initializeUIComponents() {
        videoRecyclerView = findViewById(R.id.videoRecyclerView);
        videoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    // 权限管理模块
    private void verifyStoragePermissions() {
        if (checkPermissionGranted()) {
            fetchVideoContent();
        } else {
            requestRequiredPermissions();
        }
    }

    private boolean checkPermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED;
        }
        return checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestRequiredPermissions() {
        String[] requiredPermissions = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                new String[]{Manifest.permission.READ_MEDIA_VIDEO} :
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};

        if (shouldShowRequestPermissionRationale(requiredPermissions[0])) {
            displayPermissionExplanationDialog(requiredPermissions);
        } else {
            ActivityCompat.requestPermissions(this, requiredPermissions, STORAGE_PERMISSION_CODE);
        }
    }

    private void displayPermissionExplanationDialog(final String[] permissions) {
        new AlertDialog.Builder(this)
                .setTitle("媒体访问权限")
                .setMessage("此功能需要访问您的视频文件以展示媒体内容")
                .setPositiveButton("继续", (d, w) ->
                        ActivityCompat.requestPermissions(this, permissions, STORAGE_PERMISSION_CODE))
                .setNegativeButton("取消", (d, w) ->
                        Toast.makeText(this, "操作已取消", Toast.LENGTH_SHORT).show())
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == STORAGE_PERMISSION_CODE) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                fetchVideoContent();
            } else {
                handlePermissionRejection();
            }
        }
    }

    private void handlePermissionRejection() {
        if (!shouldShowRequestPermissionRationale(Manifest.permission.READ_MEDIA_VIDEO)) {
            showPersistentDenialDialog();
        } else {
            Toast.makeText(this, "权限被拒绝", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPersistentDenialDialog() {
        new AlertDialog.Builder(this)
                .setTitle("权限设置")
                .setMessage("请在系统设置中启用媒体访问权限")
                .setPositiveButton("打开设置", (d, w) -> navigateToAppSettings())
                .setNegativeButton("稍后再说", null)
                .show();
    }

    private void navigateToAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }

    // 媒体内容加载模块
    private void fetchVideoContent() {
        List<MediaItem> mediaItems = queryDeviceVideos();
        if (mediaItems.isEmpty()) {
            displayEmptyState();
        } else {
            setupMediaAdapter(mediaItems);
        }
    }

    private List<MediaItem> queryDeviceVideos() {
        List<MediaItem> mediaList = new ArrayList<>();
        Uri contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.DATE_MODIFIED
        };

        try (Cursor cursor = getContentResolver().query(
                contentUri,
                projection,
                null,
                null,
                MediaStore.Video.Media.DATE_MODIFIED + " DESC")) {

            if (cursor != null) {
                int pathIndex = cursor.getColumnIndex(MediaStore.Video.Media.DATA);
                int titleIndex = cursor.getColumnIndex(MediaStore.Video.Media.TITLE);
                int durationIndex = cursor.getColumnIndex(MediaStore.Video.Media.DURATION);

                while (cursor.moveToNext()) {
                    String filePath = cursor.getString(pathIndex);
                    String fileName = cursor.getString(titleIndex);
                    long videoDuration = cursor.getLong(durationIndex);

                    if (new File(filePath).exists()) {
                        mediaList.add(new MediaItem(fileName, filePath, videoDuration));
                    }
                }
            }
        }
        return mediaList;
    }

    private void displayEmptyState() {
        Toast.makeText(this, "未发现视频文件", Toast.LENGTH_LONG).show();
    }

    private void setupMediaAdapter(List<MediaItem> items) {
        mediaAdapter = new VideoGalleryAdapter(items);
        videoRecyclerView.setAdapter(mediaAdapter);
    }

    // 数据模型
    static class MediaItem {
        final String title;
        final String filePath;
        final long duration;

        MediaItem(String title, String path, long duration) {
            this.title = title;
            this.filePath = path;
            this.duration = duration;
        }
    }

    // RecyclerView适配器
    class VideoGalleryAdapter extends RecyclerView.Adapter<VideoGalleryAdapter.MediaViewHolder> {
        private final List<MediaItem> mediaItems;

        VideoGalleryAdapter(List<MediaItem> items) {
            this.mediaItems = items;
        }

        @NonNull
        @Override
        public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.video_gallery_item, parent, false);
            return new MediaViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
            MediaItem item = mediaItems.get(position);
            holder.displayMediaInfo(item);
        }

        @Override
        public int getItemCount() {
            return mediaItems.size();
        }

        class MediaViewHolder extends RecyclerView.ViewHolder {
            ImageView videoThumbnail;
            TextView videoTitle;
            TextView videoDuration;

            MediaViewHolder(View itemView) {
                super(itemView);
                videoThumbnail = itemView.findViewById(R.id.videoThumbnail);
                videoTitle = itemView.findViewById(R.id.videoTitle);
                videoDuration = itemView.findViewById(R.id.videoDuration);
            }

            void displayMediaInfo(MediaItem item) {
                videoTitle.setText(item.title);
                videoDuration.setText(formatTime(item.duration));
                loadVideoPreview(item.filePath);
            }

            private void loadVideoPreview(String path) {
                Glide.with(itemView)
                        .load(new File(path))
                        .placeholder(R.drawable.ic_link)
                        .error(R.drawable.ic_file)
                        .into(videoThumbnail);
            }

            private String formatTime(long milliseconds) {
                long totalSeconds = milliseconds / 1000;
                long minutes = totalSeconds / 60;
                long seconds = totalSeconds % 60;
                return String.format("%02d:%02d", minutes, seconds);
            }
        }
    }
}