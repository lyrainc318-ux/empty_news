package com.example.empty_news.system;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button; // 可以删除这个 import，因为 Button 不再使用
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class files extends Activity {

    private static final String ASSETS_BASE_PATH = "file"; // assets 下的根目录
    private ListView listView;
    // private Button btnUp; // 删除了按钮成员变量
    private String currentAssetPath; // 当前在 assets 中的路径
    private AssetFileAdapter adapter; // 使用新的适配器
    private List<AssetItem> assetFileList; // 存储 AssetItem
    private AssetManager assetManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        assetManager = getAssets(); // 获取 AssetManager
        setupUI();

        // 初始化文件列表
        assetFileList = new ArrayList<>();
        adapter = new AssetFileAdapter();
        listView.setAdapter(adapter);

        // 初始化目录为指定的 assets 路径
        initializeAssetDirectory();

        // 设置列表项点击事件
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                AssetItem clickedItem = assetFileList.get(position);
                if (clickedItem.isDirectory()) {
                    // 进入子目录
                    String subPath = clickedItem.getPath();
                    currentAssetPath = subPath;
                    refreshAssetFileList();
                } else {
                    // 尝试打开文件
                    openAssetFile(clickedItem.getPath());
                }
            }
        });
    }

    private void setupUI() {
        // 创建主布局容器 (LinearLayout)
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        layout.setBackgroundColor(Color.WHITE); // 设置主背景为白色

        // 注意：这里不再创建和添加 "返回上一级" 按钮
        // 原来的 btnUp 代码已删除

        // 创建ListView
        listView = new ListView(this);
        // 移除了按钮的高度，ListView 现在占据全部剩余空间
        listView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT)); // 使用 MATCH_PARENT
        // 美化ListView
        listView.setBackgroundColor(Color.WHITE); // ListView背景设为白色
        layout.addView(listView);

        setContentView(layout);
    }

    private void initializeAssetDirectory() {
        // 设置初始路径为 assets/file
        currentAssetPath = ASSETS_BASE_PATH;
        refreshAssetFileList();
    }

    private void refreshAssetFileList() {
        assetFileList.clear();
        try {
            // 获取当前路径下的所有文件和目录
            String[] files = assetManager.list(currentAssetPath);
            if (files != null) { // 确保 list 不返回 null
                Log.d("AssetFileList", "Files in " + currentAssetPath + ": " + Arrays.toString(files));
                List<String> directories = new ArrayList<>();
                List<String> filesOnly = new ArrayList<>();

                for (String fileName : files) {
                    String fullPath = currentAssetPath.isEmpty() ? fileName : currentAssetPath + "/" + fileName;
                    // 判断是文件还是目录
                    // AssetManager.list(path) 如果 path 是文件会返回 null 或空数组
                    String[] subList = assetManager.list(fullPath);
                    if (subList != null && subList.length > 0) {
                        // 如果 list 返回了内容，说明是目录
                        directories.add(fileName);
                    } else {
                        // 如果 list 返回 null 或空数组，说明是文件
                        filesOnly.add(fileName);
                    }
                }
                // 排序
                Collections.sort(directories);
                Collections.sort(filesOnly);
                // 添加到主列表
                for (String dirName : directories) {
                    assetFileList.add(new AssetItem(dirName, true, currentAssetPath.isEmpty() ? dirName : currentAssetPath + "/" + dirName));
                }
                for (String fileName : filesOnly) {
                    assetFileList.add(new AssetItem(fileName, false, currentAssetPath.isEmpty() ? fileName : currentAssetPath + "/" + fileName));
                }
            } else {
                Log.e("AssetFileList", "Failed to list assets at: " + currentAssetPath);
                Toast.makeText(this, "无法列出资源目录: " + currentAssetPath, Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e("AssetFileList", "Error listing assets: ", e);
            Toast.makeText(this, "访问资源目录时出错: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        adapter.notifyDataSetChanged();

        // 由于没有按钮，不再更新按钮文本
        // btnUp.setText("返回上一级 (assets/" + currentAssetPath + ")");
    }

    // 删除了 navigateUpInAssets 方法，因为不再需要

    private void openAssetFile(String assetPath) {
        File cacheFile = new File(getCacheDir(), new File(assetPath).getName());
        InputStream is = null;
        FileOutputStream fos = null;

        try {
            // 直接使用 open() 获取 InputStream，避免 openFd 的压缩问题
            is = assetManager.open(assetPath);

            fos = new FileOutputStream(cacheFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            Log.d("AssetFileList", "Successfully copied asset file to cache: " + cacheFile.getAbsolutePath());

            Intent intent = new Intent(Intent.ACTION_VIEW);
            String fileName = assetPath.toLowerCase();
            Uri fileUri;

            // --- FileProvider 配置 ---
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                // Android 7.0+ 使用 FileProvider 生成安全的 URI
                fileUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", cacheFile);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); // 授予临时访问权限
            } else {
                // Android 7.0 以下版本使用 Uri.fromFile (不推荐，但可能可行)
                // 强烈建议始终使用 FileProvider
                fileUri = Uri.fromFile(cacheFile);
            }
            // --- FileProvider 配置结束 ---

            if (fileName.endsWith(".txt")) {
                intent.setDataAndType(fileUri, "text/plain");
            } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".png")) {
                intent.setDataAndType(fileUri, "image/*");
            } else if (fileName.endsWith(".pdf")) {
                intent.setDataAndType(fileUri, "application/pdf");
            } else if (fileName.endsWith(".apk")) { // <--- APK 文件处理
                intent.setDataAndType(fileUri, "application/vnd.android.package-archive");
            } else {
                // 尝试使用通用类型
                String mimeType = getMimeTypeForExtension(new File(assetPath).getName());
                if (mimeType != null) {
                    intent.setDataAndType(fileUri, mimeType);
                } else {
                    intent.setDataAndType(fileUri, "*/*");
                }
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "找不到应用打开此文件: " + new File(assetPath).getName(), Toast.LENGTH_SHORT).show();
            }

        } catch (IOException e) {
            Log.e("AssetFileList", "Error copying asset file: ", e);
            Toast.makeText(this, "打开文件失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            // 确保流被关闭
            if (is != null) {
                try { is.close(); } catch (IOException e) { Log.e("AssetFileList", "Error closing input stream", e); }
            }
            if (fos != null) {
                try { fos.close(); } catch (IOException e) { Log.e("AssetFileList", "Error closing output stream", e); }
            }
        }
    }

    // 辅助方法：根据文件扩展名推断 MIME 类型
    private String getMimeTypeForExtension(String fileName) {
        if (fileName == null) return null;
        if (fileName.toLowerCase().endsWith(".txt")) return "text/plain";
        if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")) return "image/jpeg";
        if (fileName.toLowerCase().endsWith(".png")) return "image/png";
        if (fileName.toLowerCase().endsWith(".pdf")) return "application/pdf";
        // 可以添加更多类型...
        return null; // 如果无法识别，返回 null
    }

    // 用于表示 assets 中文件/目录的类
    private static class AssetItem {
        private final String name;
        private final boolean isDirectory;
        private final String path; // 相对于 assets 的完整路径

        public AssetItem(String name, boolean isDirectory, String path) {
            this.name = name;
            this.isDirectory = isDirectory;
            this.path = path;
        }

        public String getName() {
            return name;
        }

        public boolean isDirectory() {
            return isDirectory;
        }

        public String getPath() {
            return path;
        }
    }

    // ListView适配器，用于 AssetItem
    private class AssetFileAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return assetFileList.size();
        }

        @Override
        public Object getItem(int position) {
            return assetFileList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView textView;
            if (convertView == null) {
                textView = new TextView(files.this);
                // 美化列表项
                textView.setPadding(48, 32, 48, 32); // 增加内边距
                textView.setTextSize(16); // 设置文字大小
                textView.setTextColor(Color.BLACK); // 设置文字颜色
                textView.setMaxLines(1); // 限制单行显示
                textView.setEllipsize(android.text.TextUtils.TruncateAt.END); // 超出部分显示省略号
            } else {
                textView = (TextView) convertView;
            }

            AssetItem item = assetFileList.get(position);
            String displayName = item.getName();
            if (item.isDirectory()) {
                displayName = "[目录] " + displayName; // 为目录添加前缀标识
                textView.setTypeface(null, Typeface.BOLD); // 目录名加粗
                textView.setTextColor(Color.BLUE); // 目录名用蓝色
            } else {
                // displayName = "[文件] " + displayName; // 为文件添加前缀标识 (已移除)
                textView.setTypeface(null, Typeface.NORMAL); // 文件名正常字体
                textView.setTextColor(Color.BLACK); // 文件名用黑色
            }
            textView.setText(displayName);

            return textView;
        }
    }
}