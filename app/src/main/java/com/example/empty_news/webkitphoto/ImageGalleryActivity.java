package com.example.empty_news.webkitphoto;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.empty_news.R;
import java.util.ArrayList;

public class ImageGalleryActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final int SETTINGS_REQUEST_CODE = 1002;

    private RecyclerView recyclerView;
    private ImageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_gallery);
        initUI();
        checkPermissions();
    }

    private void initUI() {
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 处理从设置返回的情况
        if (checkPermission()) {
            loadImages();
        }
    }

    private void checkPermissions() {
        if (checkPermission()) {
            loadImages();
        } else {
            if (shouldShowRationale()) {
                showRationaleDialog();
            } else {
                requestPermission();
            }
        }
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return hasPermission(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            return hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean shouldShowRationale() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.READ_MEDIA_IMAGES);
        }
        return ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.READ_EXTERNAL_STORAGE);
    }

    private void showRationaleDialog() {
        new AlertDialog.Builder(this)
                .setTitle("需要媒体权限")
                .setMessage("此功能需要访问您的照片和媒体文件")
                .setPositiveButton("允许", (d, w) -> requestPermission())
                .setNegativeButton("取消", (d, w) -> finish())
                .show();
    }

    private void requestPermission() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{Manifest.permission.READ_MEDIA_IMAGES};
        } else {
            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        }
        ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadImages();
            } else {
                handlePermissionDenied();
            }
        }
    }

    private void handlePermissionDenied() {
        if (shouldShowRationale()) {
            showRationaleDialog();
        } else {
            showSettingsDialog();
        }
    }

    private void showSettingsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("权限被永久拒绝")
                .setMessage("请在设置中启用媒体访问权限")
                .setPositiveButton("去设置", (d, w) -> openAppSettings())
                .setNegativeButton("退出", (d, w) -> finish())
                .show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivityForResult(intent, SETTINGS_REQUEST_CODE);
    }

    private void loadImages() {
        ArrayList<String> imagePaths = queryMediaImages();
        if (imagePaths.isEmpty()) {
            showNoImagesFound();
            return;
        }
        setupAdapter(imagePaths);
    }

    private ArrayList<String> queryMediaImages() {
        ArrayList<String> paths = new ArrayList<>();
        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {MediaStore.Images.Media.DATA};

        try (Cursor cursor = getContentResolver().query(
                uri,
                projection,
                null,
                null,
                MediaStore.Images.Media.DATE_ADDED + " DESC")) {

            if (cursor != null) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                while (cursor.moveToNext()) {
                    String path = cursor.getString(columnIndex);
                    if (path != null) paths.add(path);
                }
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "权限错误", Toast.LENGTH_SHORT).show();
        }
        return paths;
    }

    private void showNoImagesFound() {
        Toast.makeText(this, "未找到任何图片", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void setupAdapter(ArrayList<String> paths) {
        if (adapter == null) {
            adapter = new ImageAdapter(this, paths);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateData(paths);
        }
    }

    // ImageAdapter 内部类
    private static class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {

        private final Context context;
        private ArrayList<String> imagePaths;

        public ImageAdapter(Context context, ArrayList<String> imagePaths) {
            this.context = context;
            this.imagePaths = imagePaths;
        }

        public void updateData(ArrayList<String> newPaths) {
            this.imagePaths = newPaths;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context)
                    .inflate(R.layout.item_image, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String path = imagePaths.get(position);
            // 实际项目建议使用Glide/Picasso
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            holder.imageView.setImageBitmap(bitmap);
        }

        @Override
        public int getItemCount() {
            return imagePaths.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;

            ViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.imageView);
            }
        }
    }
}