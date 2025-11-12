package com.example.empty_news.newfits;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class newfits extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private ListView listView;
    private List<String> optionsList;
    private Map<String, Runnable> optionActions;
    private Map<String, String> optionPermissions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 初始化数据和逻辑
        initializeOptionsAndActions();

        // 2. 创建UI
        listView = new ListView(this);
        // --- 添加这行来设置背景颜色为白色 ---
        listView.setBackgroundColor(android.graphics.Color.WHITE);
        // --- 或者使用 getResources().getColor(R.color.your_white_color) 如果你定义了颜色资源 ---
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, optionsList);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String option = optionsList.get(position);
                handleOptionClick(option);
            }
        });

        setContentView(listView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    // ... 其余代码保持不变 ...
    private void initializeOptionsAndActions() {
        optionsList = new ArrayList<>();
        optionsList.add("拨打电话 (电话)");
        optionsList.add("查看联系人");
        optionsList.add("发送短信");
        optionsList.add("查看媒体 (图库/音乐)");
        optionsList.add("打开相机");
        optionsList.add("查看下载管理");
        optionsList.add("打开指南针 (可能需要安装)");
        optionsList.add("打开闹钟");
        optionsList.add("查看日历");
        optionsList.add("录音机");
        optionsList.add("查看文本文件");
        optionsList.add("邮件");
        optionsList.add("相册");
        optionsList.add("浏览器");

        optionActions = new HashMap<>();
        optionActions.put("拨打电话 (电话)", () -> {
            checkPermissionAndRun(Manifest.permission.CALL_PHONE, () -> {
                Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:10086")); // 示例号码
                startActivitySafely(intent);
            });
        });
        optionActions.put("查看联系人", () -> {
            checkPermissionAndRun(Manifest.permission.READ_CONTACTS, () -> {
                Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
                startActivitySafely(intent);
            });
        });
        optionActions.put("发送短信", () -> {
            // 使用方法一：ACTION_SEND with Chooser
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain"); // 设置数据类型为纯文本
            intent.putExtra(Intent.EXTRA_TEXT, ""); // 可以预先填入短信内容
            intent.putExtra("address", "10086"); // 预设收件人号码
            // 使用 Intent.createChooser 强制显示选择器，即使只有一个应用匹配
            Intent chooser = Intent.createChooser(intent, "选择发送方式");
            startActivitySafely(chooser);
        });
        optionActions.put("查看媒体 (图库/音乐)", () -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setType("image/* video/* audio/*"); // 尝试打开图片、视频或音乐
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            startActivitySafely(intent);
        });
        optionActions.put("打开相机", () -> {
            Intent intent = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
            startActivitySafely(intent);
        });
        optionActions.put("查看下载管理", () -> {
            Intent intent;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            } else {
                intent = new Intent("com.android.settings.action.MANAGE_DOWNLOADS");
            }
            startActivitySafely(intent);
        });
        optionActions.put("打开指南针 (可能需要安装)", () -> {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setComponent(new android.content.ComponentName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity"));
            // Note: This is a common package, but not guaranteed. A more robust search might be needed.
            intent = intent.resolveActivity(getPackageManager()) != null ? intent : new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.maps"));
            startActivitySafely(intent);
        });
        optionActions.put("打开闹钟", () -> {
            // 直接尝试启动指定包名的闹钟应用主界面
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            String packageName = "com.android.deskclock"; // 您指定的包名
            String className = "com.android.deskclock.DeskClock"; // 常见的主Activity类名

            // 可能的其他类名 (如果上面的不工作，可以尝试注释掉当前className行，启用下面的某一行)
            // String className = "com.android.deskclock.AlarmsMainActivity";
            // String className = "com.android.deskclock.ClockActivity";

            intent.setComponent(new android.content.ComponentName(packageName, className));
            startActivitySafely(intent);
        });
        // --- 修改：查看日历的 Intent ---
        optionActions.put("查看日历", () -> {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            String packageName = "com.example.empty_news.system"; // 您指定的包名
            String className = "com.example.empty_news.system.calendar"; // 您指定的 Activity 类名

            intent.setComponent(new android.content.ComponentName(packageName, className));
            startActivitySafely(intent);
        });
        // --- 结束修改 ---
        optionActions.put("录音机", () -> {
            // 直接尝试启动指定包名的录音机应用主界面
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            // 尝试常见的录音机主Activity类名
            String packageName = "com.android.soundrecorder";
            String className = "com.android.soundrecorder.SoundRecorder"; // 常见类名，可能需要根据实际情况调整

            // 另一些可能的类名 (可选，可以注释掉或替换上面的className):
            // String className = "com.android.soundrecorder.MainActivity";
            // String className = "com.android.soundrecorder.RecorderActivity";
            // String className = "com.android.soundrecorder.ui.MainActivity";

            intent.setComponent(new android.content.ComponentName(packageName, className));
            startActivitySafely(intent);
        });
        optionActions.put("查看文本文件", () -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setType("text/plain");
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            startActivitySafely(intent);
        });
        optionActions.put("邮件", () -> {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_APP_EMAIL);
            startActivitySafely(intent);
        });
        optionActions.put("相册", () -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setType("image/*");
            startActivitySafely(intent);
        });
        optionActions.put("浏览器", () -> {
            // 直接尝试启动指定包名的浏览器应用主界面
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            String packageName = "com.android.browser"; // 您指定的包名
            String className = "com.android.browser.BrowserActivity"; // 常见的主Activity类名

            // 可能的其他类名 (如果上面的不工作，可以尝试注释掉当前className行，启用下面的某一行)
            // String className = "com.android.browser.BrowserActivityMain";
            // String className = "com.android.browser.Main";

            intent.setComponent(new android.content.ComponentName(packageName, className));
            startActivitySafely(intent);
        });

        optionPermissions = new HashMap<>();
        optionPermissions.put("拨打电话 (电话)", Manifest.permission.CALL_PHONE);
        optionPermissions.put("查看联系人", Manifest.permission.READ_CONTACTS);
        // Note: SMS does not always require runtime permission for ACTION_SENDTO, but SEND_SMS does.
        // optionPermissions.put("发送短信", Manifest.permission.SEND_SMS);
        // MediaStore requires READ_EXTERNAL_STORAGE (or newer alternatives like MANAGE_EXTERNAL_STORAGE)
        // For simplicity in this demo, we assume basic access is granted or not needed for ACTION_VIEW.
        // optionPermissions.put("查看媒体 (图库/音乐)", Manifest.permission.READ_EXTERNAL_STORAGE);
        // Camera launch does not require storage permission for the launch itself.
        // optionPermissions.put("打开相机", Manifest.permission.CAMERA); // Launching camera app itself might not need permission here, but the camera app will request it.
    }

    private void handleOptionClick(String option) {
        Runnable action = optionActions.get(option);
        if (action != null) {
            action.run();
        } else {
            Toast.makeText(this, "功能未实现: " + option, Toast.LENGTH_SHORT).show();
        }
    }

    private void startActivitySafely(Intent intent) {
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(intent);
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "无法打开此功能，请确保相关应用已安装。", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "无法找到处理此操作的应用。", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkPermissionAndRun(String permission, Runnable runnable) {
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            // 直接请求权限，不再区分 shouldShowRequestPermissionRationale
            ActivityCompat.requestPermissions(newfits.this, new String[]{permission}, PERMISSION_REQUEST_CODE);
            // 注意：这里请求后，runnable 不会立即执行，
            // 需要在 onRequestPermissionsResult 中根据结果决定是否执行
        } else {
            // 权限已授予，执行操作
            runnable.run();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "权限已授予", Toast.LENGTH_SHORT).show();
                // 权限授予后，可以在此处执行之前因权限不足而未执行的操作
                // 但这需要知道是哪个操作触发的权限请求，原代码中runnable未保存
                // 为了简单起见，可以提示用户再次点击选项来执行操作
                // 或者，可以将runnable存储起来，在这里调用
            } else {
                Toast.makeText(this, "权限被拒绝，功能可能无法使用", Toast.LENGTH_SHORT).show();
            }
        }
    }
}