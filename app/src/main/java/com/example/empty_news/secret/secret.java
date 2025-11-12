package com.example.empty_news.secret;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class secret {

    private static final String TAG = "AssetFileList";
    private Context context;

    public secret(Context context) {
        this.context = context;
    }

    // 获取 Assets 文件夹中的文件列表
    public List<String> listAssetFiles(String path) {
        List<String> assetFiles = new ArrayList<>();
        AssetManager assetManager = context.getAssets();
        try {
            String[] files = assetManager.list(path);
            if (files != null) {
                for (String file : files) {
                    Log.d(TAG, "Asset file found: " + file + " in path: " + path);
                    assetFiles.add(file);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to list asset files in path: " + path, e);
            Toast.makeText(context, "Error listing assets: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return assetFiles;
    }

    // 获取内部存储 files 目录下的文件列表
    public List<String> listInternalFiles() {
        List<String> internalFiles = new ArrayList<>();
        File filesDir = context.getFilesDir(); // 获取内部 files 目录
        File[] files = filesDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    internalFiles.add(file.getName());
                    Log.d(TAG, "Internal file found: " + file.getName());
                }
            }
        } else {
            Log.w(TAG, "Internal files directory is empty or does not exist.");
        }
        return internalFiles;
    }

    // 获取外部存储 Public Documents 目录下的文件列表 (需要存储权限)
    public List<String> listExternalFiles() {
        List<String> externalFiles = new ArrayList<>();
        File externalDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (externalDir != null && externalDir.exists() && externalDir.isDirectory()) {
            File[] files = externalDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        externalFiles.add(file.getName());
                        Log.d(TAG, "External file found: " + file.getName());
                    }
                }
            } else {
                Log.w(TAG, "External files directory list is null.");
            }
        } else {
            Log.w(TAG, "External documents directory does not exist or is inaccessible.");
            Toast.makeText(context, "External directory not accessible. Check permissions.", Toast.LENGTH_SHORT).show();
        }
        return externalFiles;
    }

    // 将 Assets 中的文件复制到内部存储
    public boolean copyAssetFileToInternal(String assetFileName, String destinationFileName) {
        AssetManager assetManager = context.getAssets();
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            inputStream = assetManager.open(assetFileName);
            File outFile = new File(context.getFilesDir(), destinationFileName); // 存储在内部 files 目录
            outputStream = new FileOutputStream(outFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            Log.d(TAG, "Successfully copied asset file: " + assetFileName + " to internal storage as: " + destinationFileName);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Error copying asset file: " + assetFileName, e);
            Toast.makeText(context, "Error copying asset file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        } finally {
            // 确保流被关闭
            if (inputStream != null) {
                try { inputStream.close(); } catch (IOException e) { Log.e(TAG, "Error closing input stream", e); }
            }
            if (outputStream != null) {
                try { outputStream.close(); } catch (IOException e) { Log.e(TAG, "Error closing output stream", e); }
            }
        }
    }

    // 读取 Assets 文件内容并返回字节数组 (修复版本，避免 openFd 的压缩问题)
    public byte[] openAssetFile(String fileName) {
        AssetManager assetManager = context.getAssets();
        InputStream inputStream = null;
        try {
            inputStream = assetManager.open(fileName); // 使用 open 而非 openFd
            int size = inputStream.available(); // 获取可用字节数 (近似值)
            byte[] buffer = new byte[size];
            int bytesRead = inputStream.read(buffer);
            if (bytesRead != size) {
                Log.w(TAG, "Read fewer bytes than available from asset: " + fileName);
                // 如果需要确切大小，可以使用 ByteArrayOutputStream 来动态读取
                // 或者再次检查 inputStream.available() 是否可靠
            }
            Log.d(TAG, "Successfully read asset file: " + fileName + ", size: " + bytesRead);
            return buffer;
        } catch (IOException e) {
            Log.e(TAG, "Error reading asset file: " + fileName, e);
            Toast.makeText(context, "Error reading asset file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null; // 返回 null 表示读取失败
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing asset file stream: " + fileName, e);
                }
            }
        }
    }

    // 读取内部存储文件内容
    public byte[] openInternalFile(String fileName) {
        File file = new File(context.getFilesDir(), fileName);
        if (!file.exists()) {
            Log.e(TAG, "Internal file does not exist: " + fileName);
            Toast.makeText(context, "Internal file not found: " + fileName, Toast.LENGTH_SHORT).show();
            return null;
        }

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            int size = (int) file.length(); // 获取文件确切大小
            byte[] buffer = new byte[size];
            int bytesRead = fis.read(buffer);
            if (bytesRead != size) {
                Log.w(TAG, "Read fewer bytes than expected from internal file: " + fileName);
            }
            Log.d(TAG, "Successfully read internal file: " + fileName + ", size: " + bytesRead);
            return buffer;
        } catch (IOException e) {
            Log.e(TAG, "Error reading internal file: " + fileName, e);
            Toast.makeText(context, "Error reading internal file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing internal file stream: " + fileName, e);
                }
            }
        }
    }

    // 读取外部存储 Public Documents 目录文件内容 (需要存储权限)
    public byte[] openExternalFile(String fileName) {
        File externalDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (externalDir == null || !externalDir.exists() || !externalDir.isDirectory()) {
            Log.e(TAG, "External documents directory is not accessible.");
            Toast.makeText(context, "External directory not accessible. Check permissions.", Toast.LENGTH_SHORT).show();
            return null;
        }

        File file = new File(externalDir, fileName);
        if (!file.exists()) {
            Log.e(TAG, "External file does not exist: " + fileName);
            Toast.makeText(context, "External file not found: " + fileName, Toast.LENGTH_SHORT).show();
            return null;
        }

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            int size = (int) file.length(); // 获取文件确切大小
            byte[] buffer = new byte[size];
            int bytesRead = fis.read(buffer);
            if (bytesRead != size) {
                Log.w(TAG, "Read fewer bytes than expected from external file: " + fileName);
            }
            Log.d(TAG, "Successfully read external file: " + fileName + ", size: " + bytesRead);
            return buffer;
        } catch (IOException e) {
            Log.e(TAG, "Error reading external file: " + fileName, e);
            Toast.makeText(context, "Error reading external file: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing external file stream: " + fileName, e);
                }
            }
        }
    }

    // 获取内部存储文件的完整路径
    public String getInternalFilePath(String fileName) {
        File file = new File(context.getFilesDir(), fileName);
        return file.getAbsolutePath();
    }

    // 获取外部存储 Public Documents 目录文件的完整路径
    public String getExternalFilePath(String fileName) {
        File externalDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (externalDir != null) {
            File file = new File(externalDir, fileName);
            return file.getAbsolutePath();
        }
        return null; // 如果目录不可访问，返回 null
    }
}