package com.example.empty_news.add;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import com.example.empty_news.R;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Pattern;

public class DeviceInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_info);

        try {
            // 设置软件信息
            setupSoftwareInfo();
            // 设置硬件信息
            setupHardwareInfo();
        } catch (Exception e) {
            Toast.makeText(this, "获取设备信息失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSoftwareInfo() throws PackageManager.NameNotFoundException {
        // 操作系统版本
        TextView tvOsVersion = findViewById(R.id.tvOsVersion);
        tvOsVersion.setText(String.format("系统版本: Android %s", Build.VERSION.RELEASE));

        // API级别
        TextView tvApiLevel = findViewById(R.id.tvApiLevel);
        tvApiLevel.setText(String.format("API级别: %d", Build.VERSION.SDK_INT));

        // 构建号
        TextView tvBuildNumber = findViewById(R.id.tvBuildNumber);
        tvBuildNumber.setText(String.format("构建号: %s", Build.DISPLAY));

        // 应用版本
        PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        TextView tvAppVersion = findViewById(R.id.tvAppVersion);
        String versionInfo = String.format("应用版本: %s", pInfo.versionName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            versionInfo += String.format(" (Code: %d)", pInfo.getLongVersionCode());
        } else {
            versionInfo += String.format(" (Code: %d)", pInfo.versionCode);
        }
        tvAppVersion.setText(versionInfo);
    }

    private void setupHardwareInfo() {
        // 制造商
        TextView tvManufacturer = findViewById(R.id.tvManufacturer);
        tvManufacturer.setText(String.format("制造商: %s", Build.MANUFACTURER));

        // 设备型号
        TextView tvModel = findViewById(R.id.tvModel);
        tvModel.setText(String.format("型号: %s", Build.MODEL));

        // 硬件架构
        TextView tvHardware = findViewById(R.id.tvHardware);
        tvHardware.setText(String.format("硬件: %s", Build.HARDWARE));

        // CPU信息
        TextView tvProcessor = findViewById(R.id.tvProcessor);
        String cpuInfo = getProcessorInfo();
        tvProcessor.setText("处理器: " + cpuInfo);

        // RAM内存
        TextView tvRam = findViewById(R.id.tvRam);
        tvRam.setText(String.format("运行内存: %s", formatSize(getTotalRam())));

        // 存储空间
        TextView tvStorage = findViewById(R.id.tvStorage);
        long totalSize = getTotalInternalMemorySize();
        long availableSize = getAvailableInternalMemorySize();
        tvStorage.setText(String.format("内部存储: %s 可用 / %s 总数",
                formatSize(availableSize),
                formatSize(totalSize)));
    }

    // 获取CPU信息
    private String getProcessorInfo() {
        StringBuilder cpuInfo = new StringBuilder();

        try {
            // 获取核心数
            int cores = getNumCores();

            // 读取/proc/cpuinfo文件
            BufferedReader br = new BufferedReader(new FileReader("/proc/cpuinfo"));
            String line;
            boolean foundHardware = false;
            boolean foundModel = false;

            while ((line = br.readLine()) != null) {
                if (line.startsWith("Hardware") && !foundHardware) {
                    // 提取硬件信息
                    String[] parts = line.split(":");
                    if (parts.length > 1) {
                        cpuInfo.append(parts[1].trim());
                        foundHardware = true;
                    }
                } else if (line.startsWith("model name") && !foundModel) {
                    // 提取型号信息
                    String[] parts = line.split(":");
                    if (parts.length > 1) {
                        if (cpuInfo.length() > 0) {
                            cpuInfo.append(" | ");
                        }
                        cpuInfo.append(parts[1].trim());
                        foundModel = true;
                    }
                }

                // 如果已找到两条信息，提前退出
                if (foundHardware && foundModel) {
                    break;
                }
            }
            br.close();

            // 如果找到信息，添加核心数
            if (cpuInfo.length() > 0) {
                cpuInfo.append(" (").append(cores).append("核心)");
            } else {
                cpuInfo.append(Build.BOARD).append(" (").append(cores).append("核心)");
            }
        } catch (IOException e) {
            // 如果读取失败，使用替代信息
            return Build.BOARD + " (" + getNumCores() + "核心)";
        }

        return cpuInfo.toString();
    }

    // 获取CPU核心数
    private int getNumCores() {
        // 新设备可以直接获取核心数
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return Runtime.getRuntime().availableProcessors();
        }

        // 旧设备通过文件系统获取
        try {
            File dir = new File("/sys/devices/system/cpu/");
            File[] files = dir.listFiles(new FileFilter() {
                @Override
                public boolean accept(File pathname) {
                    return Pattern.matches("cpu[0-9]+", pathname.getName());
                }
            });
            return files != null ? files.length : 1;
        } catch (Exception e) {
            return 1; // 默认为单核
        }
    }

    // 获取总RAM
    private long getTotalRam() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            activityManager.getMemoryInfo(mi);
            return mi.totalMem;
        }
        return 0;
    }

    // 获取内部存储总大小
    private long getTotalInternalMemorySize() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            return stat.getBlockCountLong() * stat.getBlockSizeLong();
        } else {
            return (long) stat.getBlockCount() * (long) stat.getBlockSize();
        }
    }

    // 获取可用内部存储
    private long getAvailableInternalMemorySize() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            return stat.getAvailableBlocksLong() * stat.getBlockSizeLong();
        } else {
            return (long) stat.getAvailableBlocks() * (long) stat.getBlockSize();
        }
    }

    // 格式化存储大小
    private String formatSize(long size) {
        if (size <= 0) return "0 B";

        String[] units = {"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));

        // 确保不会越界
        digitGroups = Math.min(digitGroups, units.length - 1);

        return String.format("%.2f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}