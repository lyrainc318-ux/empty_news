package com.example.empty_news.add;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.empty_news.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FileBrowserActivity extends AppCompatActivity {

    private Button btnUp;
    private ListView listView;
    private CustomAdapter adapter;
    private String currentPath = "doc"; // 初始路径

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.file_browser);

        btnUp = findViewById(R.id.btnUp);
        listView = findViewById(R.id.listView);

        // 返回上一级按钮事件
        btnUp.setOnClickListener(v -> navigateUp());

        // 列表点击事件
        listView.setOnItemClickListener((parent, view, position, id) -> {
            FileItem selectedItem = adapter.getItem(position);
            String newPath = currentPath + "/" + selectedItem.getName();

            if (selectedItem.isFile()) {
                String fileName = selectedItem.getName().toLowerCase();
                if (fileName.endsWith(".txt")) {
                    openTxtFile(newPath);
                } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
                    openWordFile(newPath);
                } else if (fileName.endsWith(".html") || fileName.endsWith(".htm")) {
                    openHtmlFile(newPath); // 添加HTML文件支持
                } else {
                    Toast.makeText(this, "不支持的文件类型", Toast.LENGTH_SHORT).show();
                }
            } else if (selectedItem.isDirectory()) {
                // 进入子目录
                currentPath = newPath;
                refreshFileList();
            }
        });

        // 初始化文件列表
        refreshFileList();
    }

    // 自定义文件项类，记录名称和类型
    private static class FileItem {
        private final String name;
        private final boolean directory;

        public FileItem(String name, boolean directory) {
            this.name = name;
            this.directory = directory;
        }

        public String getName() {
            return name;
        }

        public boolean isDirectory() {
            return directory;
        }

        public boolean isFile() {
            return !directory;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // 自定义适配器
    private class CustomAdapter extends ArrayAdapter<FileItem> {
        public CustomAdapter(Context context, List<FileItem> items) {
            super(context, android.R.layout.simple_list_item_1, items);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // 复用视图或创建新视图
            View view = convertView;
            if (view == null) {
                LayoutInflater inflater = LayoutInflater.from(getContext());
                view = inflater.inflate(android.R.layout.simple_list_item_1, parent, false);
            }

            // 获取当前项
            FileItem item = getItem(position);
            TextView textView = view.findViewById(android.R.id.text1);

            // 隐藏文件后缀
            if (item.isFile()) {
                String fileName = item.getName();
                int dotIndex = fileName.lastIndexOf('.');
                if (dotIndex > 0) {  // 确保点号不是第一个字符（排除隐藏文件）
                    textView.setText(fileName.substring(0, dotIndex));
                } else {
                    textView.setText(fileName);
                }
            } else {
                // 文件夹直接显示全名
                textView.setText(item.getName());
            }

            // 设置文件夹背景色为黄色
            if (item.isDirectory()) {
                view.setBackgroundColor(Color.YELLOW);
            } else {
                view.setBackgroundColor(Color.TRANSPARENT);
            }

            return view;
        }
    }

    // 返回上一级目录
    private void navigateUp() {
        if (currentPath.contains("/")) {
            currentPath = currentPath.substring(0, currentPath.lastIndexOf('/'));
            refreshFileList();
        } else {
            Toast.makeText(this, "已在根目录", Toast.LENGTH_SHORT).show();
        }
    }

    // 刷新文件列表
    private void refreshFileList() {
        AssetManager assetManager = getAssets();
        List<FileItem> directories = new ArrayList<>(); // 存储目录
        List<FileItem> files = new ArrayList<>();       // 存储文件
        List<FileItem> combinedList = new ArrayList<>(); // 组合后的列表

        try {
            // 获取当前路径下的所有文件/文件夹
            String[] assetFiles = assetManager.list(currentPath);
            if (assetFiles != null && assetFiles.length > 0) {
                for (String name : assetFiles) {
                    String fullPath = currentPath + "/" + name;
                    boolean isDir = isDirectory(fullPath);
                    if (isDir) {
                        directories.add(new FileItem(name, true));
                    } else {
                        files.add(new FileItem(name, false));
                    }
                }

                // 按名称排序（文件夹和文件分别排序）
                Collections.sort(directories, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));
                Collections.sort(files, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));

                // 先添加所有目录，再添加文件
                combinedList.addAll(directories);
                combinedList.addAll(files);
            } else {
                // 空目录
                combinedList.add(new FileItem("（空目录）", false));
            }
        } catch (IOException e) {
            combinedList.add(new FileItem("读取目录错误: " + e.getMessage(), false));
            e.printStackTrace();
        }

        // 创建适配器并设置到ListView
        adapter = new CustomAdapter(this, combinedList);
        listView.setAdapter(adapter);
    }

    // 检查路径是否是目录
    private boolean isDirectory(String path) {
        try {
            String[] files = getAssets().list(path);
            return files != null && files.length > 0; // 空目录也是目录
        } catch (IOException e) {
            return false; // 不是目录或不存在
        }
    }

    // 读取并显示TXT文件
    private void openTxtFile(String filePath) {
        Intent intent = new Intent(this, TxtViewerActivity.class);
        intent.putExtra("filePath", filePath);
        startActivity(intent);
    }

    // 在应用内查看HTML文件
    private void openHtmlFile(String filePath) {
        Intent intent = new Intent(this, HtmlViewerActivity.class);
        intent.putExtra("filePath", filePath);
        startActivity(intent);
    }

    // 打开Word文档
    private void openWordFile(String assetsPath) {
        // 复制文件到缓存目录
        File cacheFile = copyAssetsFileToCache(assetsPath);
        if (cacheFile == null) {
            Toast.makeText(this, "文件复制失败", Toast.LENGTH_SHORT).show();
            return;
        }

        // 获取MIME类型
        String mimeType = getMimeType(assetsPath);

        // 创建FileProvider URI
        Uri contentUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                cacheFile
        );

        // 创建打开文件的Intent
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(contentUri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "未找到可打开文档的应用", Toast.LENGTH_SHORT).show();
        }
    }

    // 复制Assets文件到缓存目录
    private File copyAssetsFileToCache(String assetsPath) {
        try {
            // 获取目标文件名
            String fileName = assetsPath.substring(assetsPath.lastIndexOf('/') + 1);
            File cacheFile = new File(getCacheDir(), fileName);

            // 确保目录存在
            if (!cacheFile.getParentFile().exists()) {
                cacheFile.getParentFile().mkdirs();
            }

            // 复制文件
            try (InputStream in = getAssets().open(assetsPath);
                 OutputStream out = new FileOutputStream(cacheFile)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }
            return cacheFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // 获取MIME类型
    private String getMimeType(String filePath) {
        String extension = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default:
                return "application/octet-stream";
        }
    }
}