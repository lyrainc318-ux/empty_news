package com.example.empty_news.webkit;

import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.empty_news.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class film extends AppCompatActivity {
    private RecyclerView videoRecyclerView;
    private VideoAdapter adapter;
    private List<File> videoFiles = new ArrayList<>();
    private static final int PICK_VIDEO_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.film);

        initializeUI();
        checkStoragePermissions();
    }

    private void initializeUI() {
        TextView addButton = findViewById(R.id.addButton);
        videoRecyclerView = findViewById(R.id.videoList);

        adapter = new VideoAdapter(videoFiles, this::playVideo);
        videoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        videoRecyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> openFilePicker());
        loadVideos();
    }

    private void checkStoragePermissions() {
        // 实现运行时权限请求逻辑（需要根据目标API级别实现）
        // 示例代码：
        // if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
        //     != PackageManager.PERMISSION_GRANTED) {
        //     ActivityCompat.requestPermissions(this,
        //         new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
        //         STORAGE_PERMISSION_CODE);
        // }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        startActivityForResult(intent, PICK_VIDEO_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_VIDEO_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null && isVideoFile(uri)) {
                saveVideoToInternalStorage(uri);
            } else {
                showToast("请选择有效的视频文件");
            }
        }
    }

    private boolean isVideoFile(Uri uri) {
        String mimeType = getContentResolver().getType(uri);
        return mimeType != null && mimeType.startsWith("video/");
    }

    private void saveVideoToInternalStorage(Uri uri) {
        new Thread(() -> {
            try {
                ContentResolver resolver = getContentResolver();
                File videosDir = ensureVideosDirectory();
                String fileName = generateSafeFileName(uri);

                try (InputStream inputStream = resolver.openInputStream(uri);
                     FileOutputStream outputStream = new FileOutputStream(new File(videosDir, fileName))) {

                    copyFileStream(inputStream, outputStream);
                    runOnUiThread(() -> {
                        loadVideos();
                        showToast("视频保存成功");
                    });
                }
            } catch (IOException e) {
                runOnUiThread(() -> showToast("视频保存失败"));
                e.printStackTrace();
            }
        }).start();
    }

    private File ensureVideosDirectory() {
        File videosDir = new File(getFilesDir(), "videos");
        if (!videosDir.exists()) {
            videosDir.mkdir();
        }
        return videosDir;
    }

    private String generateSafeFileName(Uri uri) {
        String fileName = getFileNameFromUri(uri);
        File targetFile = new File(getFilesDir() + "/videos", fileName);

        int counter = 1;
        while (targetFile.exists()) {
            String newName = String.format("(%d)%s", counter++, fileName);
            targetFile = new File(getFilesDir() + "/videos", newName);
        }
        return targetFile.getName();
    }

    private String getFileNameFromUri(Uri uri) {
        String result = null;

        if ("content".equalsIgnoreCase(uri.getScheme())) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (result == null) {
            String path = uri.getPath();
            if (path != null) {
                int cut = path.lastIndexOf('/');
                result = cut != -1 ? path.substring(cut + 1) : path;
            }
        }

        return result != null ? result : "video_" + System.currentTimeMillis() + ".mp4";
    }

    private void copyFileStream(InputStream input, FileOutputStream output) throws IOException {
        byte[] buffer = new byte[4096];
        int length;
        while ((length = input.read(buffer)) > 0) {
            output.write(buffer, 0, length);
        }
    }

    private void loadVideos() {
        videoFiles.clear();
        File videosDir = new File(getFilesDir(), "videos");
        if (videosDir.exists()) {
            File[] files = videosDir.listFiles();
            if (files != null) {
                Collections.addAll(videoFiles, files);
            }
        }
        adapter.notifyDataSetChanged();
        videoRecyclerView.setVisibility(videoFiles.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void playVideo(File videoFile) {
        try {
            Uri videoUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", videoFile);
            Intent intent = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(videoUri, "video/*")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                showToast("未找到可用的视频播放器");
            }
        } catch (IllegalArgumentException e) {
            showToast("文件访问错误");
            e.printStackTrace();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // 更新后的适配器类
    static class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.ViewHolder> {
        private final List<File> videoFiles;
        private final OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(File videoFile);
        }

        VideoAdapter(List<File> videoFiles, OnItemClickListener listener) {
            this.videoFiles = videoFiles;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.video_item, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            File file = videoFiles.get(position);
            holder.fileName.setText(file.getName());

            new Thread(() -> {
                final Bitmap thumbnail = ThumbnailUtils.createVideoThumbnail(
                        file.getAbsolutePath(),
                        MediaStore.Images.Thumbnails.MINI_KIND
                );
                holder.itemView.post(() -> {
                    if (thumbnail != null) {
                        holder.thumbnail.setImageBitmap(thumbnail);
                    } else {
                        holder.thumbnail.setImageResource(R.drawable.ic_link);
                    }
                });
            }).start();

            holder.itemView.setOnClickListener(v -> listener.onItemClick(file));
        }

        @Override
        public int getItemCount() {
            return videoFiles.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView thumbnail;
            TextView fileName;

            ViewHolder(View view) {
                super(view);
                thumbnail = view.findViewById(R.id.thumbnail);
                fileName = view.findViewById(R.id.fileName);
            }
        }
    }
}