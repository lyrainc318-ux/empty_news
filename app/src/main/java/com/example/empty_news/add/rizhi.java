package com.example.empty_news.add;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class rizhi extends Activity {

    private TextView logTextView;
    private ScrollView scrollView;
    private StringBuilder logBuffer = new StringBuilder();
    private BroadcastReceiver batteryReceiver;
    private BroadcastReceiver connectivityReceiver;
    private static final String LOG_FILE_NAME = "app_log.txt";

    // 添加系统资源监控相关变量
    private long lastTotalTime = 0;
    private long lastIdleTime = 0;
    private Thread monitoringThread;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主容器
        FrameLayout rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(Color.WHITE);

        // 创建展示框容器
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(Color.WHITE);
        container.setPadding(40, 80, 40, 80); // 左上右下边距

        // 设置展示框容器布局参数
        FrameLayout.LayoutParams containerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        containerParams.setMargins(30, 120, 30, 120); // 左上右下外边距
        rootLayout.addView(container, containerParams);

        // 创建ScrollView用于滚动
        scrollView = new ScrollView(this);
        container.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // 创建日志显示TextView
        logTextView = new TextView(this);
        logTextView.setBackgroundColor(Color.WHITE);
        logTextView.setTextColor(Color.BLACK);
        logTextView.setTextSize(12);
        logTextView.setPadding(20, 20, 20, 20);

        // 设置边框样式（通过自定义Drawable实现边框）
        logTextView.setBackground(new BorderDrawable());

        scrollView.addView(logTextView, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // 设置根布局
        setContentView(rootLayout);

        // 加载历史日志数据
        loadHistoricalLogs();

        // 添加初始日志
        addLog("=== App Status Log Started ===", "INFO");
        addLog("Activity created successfully", "INFO");
        addLog("Current time: " + SimpleDateFormat.getTimeInstance().format(new java.util.Date()), "DEBUG");

        // 注册广播接收器
        registerReceivers();

        // 启动实时状态监控
        startRealTimeMonitoring();
    }

    // 自定义边框Drawable
    private static class BorderDrawable extends Drawable {
        private Paint paint = new Paint();

        public BorderDrawable() {
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4); // 2dp边框（假设屏幕密度为2）
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            canvas.drawRect(bounds, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private void loadHistoricalLogs() {
        try {
            FileInputStream fis = openFileInput(LOG_FILE_NAME);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder historicalLogs = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                historicalLogs.append(line).append("\n");
            }
            reader.close();

            if (historicalLogs.length() > 0) {
                logBuffer.append(historicalLogs.toString());
                runOnUiThread(() -> {
                    logTextView.setText(logBuffer.toString());
                    // 滚动到底部
                    scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
                });
            }
        } catch (IOException e) {
            // 文件不存在或读取失败，这很正常（首次运行）
            addLog("No historical logs found, starting fresh", "INFO");
        }
    }

    private void saveLogToFile(String logEntry) {
        try {
            FileOutputStream fos = openFileOutput(LOG_FILE_NAME, Context.MODE_APPEND);
            OutputStreamWriter writer = new OutputStreamWriter(fos);
            writer.write(logEntry + "\n");
            writer.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addLog(String message, String level) {
        String timestamp = SimpleDateFormat.getTimeInstance().format(new Date());
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);

        logBuffer.append(logEntry).append("\n");

        // 限制日志在内存中的数量，但保留完整的文件存储
        if (logBuffer.length() > 10000) {
            int start = logBuffer.indexOf("\n", logBuffer.length() - 5000);
            if (start > 0) {
                logBuffer.delete(0, start + 1);
            }
        }

        // 保存到文件
        saveLogToFile(logEntry);

        runOnUiThread(() -> {
            logTextView.setText(logBuffer.toString());
            // 滚动到底部
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        });
    }

    private void registerReceivers() {
        // 电池状态变化接收器
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
                    int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                    float batteryPct = level * 100 / (float) scale;
                    addLog("Battery level: " + Math.round(batteryPct) + "%", "INFO");
                }
            }
        };

        IntentFilter batteryFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(batteryReceiver, batteryFilter);

        // 网络连接状态变化接收器
        connectivityReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if ("android.net.conn.CONNECTIVITY_CHANGE".equals(action)) {
                    boolean isConnected = intent.getBooleanExtra("noConnection", false);
                    if (isConnected) {
                        addLog("Network disconnected", "WARN");
                    } else {
                        addLog("Network connected", "INFO");
                    }
                }
            }
        };

        IntentFilter connectivityFilter = new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE");
        registerReceiver(connectivityReceiver, connectivityFilter);
    }

    private void startRealTimeMonitoring() {
        monitoringThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // 检查当前时间
                    String currentTime = SimpleDateFormat.getTimeInstance().format(new Date());

                    // 获取系统资源使用情况
                    double cpuUsage = getCpuUsage();
                    double memoryUsage = getMemoryUsage();
                    double storageUsage = getStorageUsage();
                    float batteryLevel = getBatteryLevel();

                    // 记录系统资源使用情况
                    String systemStatus = String.format(
                            "System Status - CPU: %.2f%% | Memory: %.2f%% | Storage: %.2f%% | Battery: %.1f%%",
                            cpuUsage, memoryUsage, storageUsage, batteryLevel
                    );
                    addLog(systemStatus, "SYSTEM");

                    Thread.sleep(5000); // 每5秒更新一次
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        monitoringThread.start();
    }

    // 获取CPU使用率
    private double getCpuUsage() {
        try {
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("/proc/stat"));
            String line = reader.readLine();
            reader.close();

            if (line != null && line.startsWith("cpu ")) {
                String[] tokens = line.split("\\s+");
                long user = Long.parseLong(tokens[1]);
                long nice = Long.parseLong(tokens[2]);
                long system = Long.parseLong(tokens[3]);
                long idle = Long.parseLong(tokens[4]);
                long iowait = Long.parseLong(tokens[5]);
                long irq = Long.parseLong(tokens[6]);
                long softirq = Long.parseLong(tokens[7]);

                long totalTime = user + nice + system + idle + iowait + irq + softirq;
                long totalIdle = idle + iowait;

                if (lastTotalTime == 0) {
                    lastTotalTime = totalTime;
                    lastIdleTime = totalIdle;
                    return 0.0;
                }

                long totalTimeDiff = totalTime - lastTotalTime;
                long totalIdleDiff = totalIdle - lastIdleTime;

                lastTotalTime = totalTime;
                lastIdleTime = totalIdle;

                if (totalTimeDiff == 0) {
                    return 0.0;
                }

                return (double) (totalTimeDiff - totalIdleDiff) / totalTimeDiff * 100.0;
            }
        } catch (Exception e) {
            addLog("Error getting CPU usage: " + e.getMessage(), "ERROR");
        }
        return 0.0;
    }

    // 获取内存使用率
    private double getMemoryUsage() {
        try {
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = runtime.totalMemory() - runtime.freeMemory();
            long maxMemory = runtime.maxMemory();

            if (maxMemory == 0) {
                return 0.0;
            }

            return (double) usedMemory / maxMemory * 100;
        } catch (Exception e) {
            addLog("Error getting memory usage: " + e.getMessage(), "ERROR");
            return 0.0;
        }
    }

    // 获取存储使用率
    private double getStorageUsage() {
        try {
            android.os.StatFs statFs = new android.os.StatFs(Environment.getDataDirectory().getAbsolutePath());
            long totalBytes = statFs.getTotalBytes();
            long availableBytes = statFs.getAvailableBytes();
            long usedBytes = totalBytes - availableBytes;

            if (totalBytes == 0) {
                return 0.0;
            }

            return (double) usedBytes / totalBytes * 100;
        } catch (Exception e) {
            addLog("Error getting storage usage: " + e.getMessage(), "ERROR");
            return 0.0;
        }
    }

    // 获取电池电量
    private float getBatteryLevel() {
        try {
            IntentFilter intentFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryIntent = registerReceiver(null, intentFilter);

            if (batteryIntent != null) {
                int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

                if (level != -1 && scale != -1) {
                    return (float) level / scale * 100;
                }
            }
        } catch (Exception e) {
            addLog("Error getting battery level: " + e.getMessage(), "ERROR");
        }
        return 0.0f;
    }

    @Override
    protected void onResume() {
        super.onResume();
        addLog("Activity resumed", "INFO");
    }

    @Override
    protected void onPause() {
        super.onPause();
        addLog("Activity paused", "INFO");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        addLog("Activity destroyed", "INFO");

        // 停止监控线程
        if (monitoringThread != null) {
            monitoringThread.interrupt();
        }

        // 注销广播接收器
        if (batteryReceiver != null) {
            unregisterReceiver(batteryReceiver);
        }
        if (connectivityReceiver != null) {
            unregisterReceiver(connectivityReceiver);
        }
    }
}