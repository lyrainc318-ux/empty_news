package com.example.empty_news.profile;

import android.app.ActivityManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;

public class cun extends AppCompatActivity {

    private Handler handler;
    private Runnable updateRunnable;

    // UI组件
    private TextView tvSystemMemory;
    private ProgressBar progressBarSystem;
    private TextView tvTotalMemory;
    private TextView tvAvailableMemory;
    private TextView tvMemoryPss;
    private TextView tvMemoryHeap;
    private TextView tvMemoryPrivate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cun);

        initViews();
        setupTheme();

        handler = new Handler(Looper.getMainLooper());
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                updateMemoryInfo();
                handler.postDelayed(this, 1000);
            }
        };
    }

    private void initViews() {
        tvSystemMemory = findViewById(R.id.tv_system_memory);
        progressBarSystem = findViewById(R.id.progress_bar_system);
        tvTotalMemory = findViewById(R.id.tv_total_memory);
        tvAvailableMemory = findViewById(R.id.tv_available_memory);
        tvMemoryPss = findViewById(R.id.tv_memory_pss);
        tvMemoryHeap = findViewById(R.id.tv_memory_heap);
        tvMemoryPrivate = findViewById(R.id.tv_memory_private);
    }

    private void setupTheme() {
        int textColor = isDarkTheme() ? 0xFFFFFFFF : 0xFF000000;

        tvSystemMemory.setTextColor(textColor);
        tvTotalMemory.setTextColor(textColor);
        tvAvailableMemory.setTextColor(textColor);
        tvMemoryPss.setTextColor(textColor);
        tvMemoryHeap.setTextColor(textColor);
        tvMemoryPrivate.setTextColor(textColor);
    }

    private boolean isDarkTheme() {
        int currentNightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(updateRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(updateRunnable);
    }

    private void updateMemoryInfo() {
        ActivityManager activityManager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);

        long totalMem = memoryInfo.totalMem;
        long availMem = memoryInfo.availMem;
        long usedMem = totalMem - availMem;
        int usedPercentage = (int) ((usedMem * 100.0f) / totalMem);

        progressBarSystem.setProgress(usedPercentage);
        tvTotalMemory.setText(String.format("总内存: %s", formatFileSize(totalMem)));
        tvAvailableMemory.setText(String.format("可用内存: %s", formatFileSize(availMem)));
        tvSystemMemory.setText(String.format("系统内存使用率: %d%%", usedPercentage));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int pid = android.os.Process.myPid();
            int[] pids = new int[]{pid};
            Debug.MemoryInfo[] memoryInfoArray = activityManager.getProcessMemoryInfo(pids);
            if (memoryInfoArray.length > 0) {
                Debug.MemoryInfo memoryStats = memoryInfoArray[0];
                updateAppMemoryViews(memoryStats);
            }
        }
    }

    private void updateAppMemoryViews(Debug.MemoryInfo memoryStats) {
        long totalPss = memoryStats.getTotalPss() * 1024L;
        long heapSize = Debug.getNativeHeapAllocatedSize();
        long privateDirty = memoryStats.getTotalPrivateDirty() * 1024L;

        tvMemoryPss.setText(String.format("总物理内存: %s", formatFileSize(totalPss)));
        tvMemoryHeap.setText(String.format("本地堆内存: %s", formatFileSize(heapSize)));
        tvMemoryPrivate.setText(String.format("私有脏内存: %s", formatFileSize(privateDirty)));
    }

    private String formatFileSize(long size) {
        if (size >= 1_000_000_000) {
            return String.format("%.2f GB", size / 1_073_741_824.0);
        } else if (size >= 1_000_000) {
            return String.format("%.2f MB", size / 1_048_576.0);
        } else if (size >= 1_000) {
            return String.format("%.2f KB", size / 1024.0);
        } else {
            return size + " 字节";
        }
    }
}