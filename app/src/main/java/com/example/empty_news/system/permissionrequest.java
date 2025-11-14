package com.example.empty_news.system;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class permissionrequest extends Activity {

    private static final int PERMISSION_REQUEST_CODE = 1000;
    private ListView permissionListView;
    private List<String> permissionDisplayList;
    private List<String> permissionList;
    private Map<String, String> permissionDescriptions;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initializePermissions();
        setupUI();
    }

    private void initializePermissions() {
        permissionList = new ArrayList<>();
        permissionDisplayList = new ArrayList<>();
        permissionDescriptions = new HashMap<>();

        // 电话权限
        String callPermission = Manifest.permission.CALL_PHONE;
        permissionList.add(callPermission);
        permissionDescriptions.put(callPermission, "拨打电话");
        updatePermissionDisplay(callPermission);

        // 读取联系人权限
        String readContactsPermission = Manifest.permission.READ_CONTACTS;
        permissionList.add(readContactsPermission);
        permissionDescriptions.put(readContactsPermission, "读取联系人");
        updatePermissionDisplay(readContactsPermission);

        // 发送短信权限
        String sendSmsPermission = Manifest.permission.SEND_SMS;
        permissionList.add(sendSmsPermission);
        permissionDescriptions.put(sendSmsPermission, "发送短信");
        updatePermissionDisplay(sendSmsPermission);

        // 读取短信权限
        String readSmsPermission = Manifest.permission.READ_SMS;
        permissionList.add(readSmsPermission);
        permissionDescriptions.put(readSmsPermission, "读取短信");
        updatePermissionDisplay(readSmsPermission);

        // 相机权限
        String cameraPermission = Manifest.permission.CAMERA;
        permissionList.add(cameraPermission);
        permissionDescriptions.put(cameraPermission, "使用相机");
        updatePermissionDisplay(cameraPermission);

        // 读取外部存储权限
        String readExternalStoragePermission = Manifest.permission.READ_EXTERNAL_STORAGE;
        permissionList.add(readExternalStoragePermission);
        permissionDescriptions.put(readExternalStoragePermission, "读取外部存储");
        updatePermissionDisplay(readExternalStoragePermission);

        // 写入外部存储权限
        String writeExternalStoragePermission = Manifest.permission.WRITE_EXTERNAL_STORAGE;
        permissionList.add(writeExternalStoragePermission);
        permissionDescriptions.put(writeExternalStoragePermission, "写入外部存储");
        updatePermissionDisplay(writeExternalStoragePermission);

        // 录音权限
        String recordAudioPermission = Manifest.permission.RECORD_AUDIO;
        permissionList.add(recordAudioPermission);
        permissionDescriptions.put(recordAudioPermission, "录音");
        updatePermissionDisplay(recordAudioPermission);

        // 精确定位权限
        String fineLocationPermission = Manifest.permission.ACCESS_FINE_LOCATION;
        permissionList.add(fineLocationPermission);
        permissionDescriptions.put(fineLocationPermission, "精确定位");
        updatePermissionDisplay(fineLocationPermission);

        // 粗略定位权限
        String coarseLocationPermission = Manifest.permission.ACCESS_COARSE_LOCATION;
        permissionList.add(coarseLocationPermission);
        permissionDescriptions.put(coarseLocationPermission, "粗略定位");
        updatePermissionDisplay(coarseLocationPermission);

        // 读取电话状态权限
        String readPhoneStatePermission = Manifest.permission.READ_PHONE_STATE;
        permissionList.add(readPhoneStatePermission);
        permissionDescriptions.put(readPhoneStatePermission, "读取电话状态");
        updatePermissionDisplay(readPhoneStatePermission);

        // 振动权限
        String vibratePermission = Manifest.permission.VIBRATE;
        permissionList.add(vibratePermission);
        permissionDescriptions.put(vibratePermission, "振动");
        updatePermissionDisplay(vibratePermission);

        // 互联网权限 (通常预授权，但列出来供参考)
        String internetPermission = Manifest.permission.INTERNET;
        permissionList.add(internetPermission);
        permissionDescriptions.put(internetPermission, "访问互联网");
        updatePermissionDisplay(internetPermission);

        // 读取日历权限
        String readCalendarPermission = Manifest.permission.READ_CALENDAR;
        permissionList.add(readCalendarPermission);
        permissionDescriptions.put(readCalendarPermission, "读取日历");
        updatePermissionDisplay(readCalendarPermission);

        // 写入日历权限
        String writeCalendarPermission = Manifest.permission.WRITE_CALENDAR;
        permissionList.add(writeCalendarPermission);
        permissionDescriptions.put(writeCalendarPermission, "写入日历");
        updatePermissionDisplay(writeCalendarPermission);

        // 读取通话记录权限
        String readCallLogPermission = Manifest.permission.READ_CALL_LOG;
        permissionList.add(readCallLogPermission);
        permissionDescriptions.put(readCallLogPermission, "读取通话记录");
        updatePermissionDisplay(readCallLogPermission);

        // 写入通话记录权限
        String writeCallLogPermission = Manifest.permission.WRITE_CALL_LOG;
        permissionList.add(writeCallLogPermission);
        permissionDescriptions.put(writeCallLogPermission, "写入通话记录");
        updatePermissionDisplay(writeCallLogPermission);

        // 添加 Android 13+ 的新权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            String postNotificationsPermission = Manifest.permission.POST_NOTIFICATIONS;
            permissionList.add(postNotificationsPermission);
            permissionDescriptions.put(postNotificationsPermission, "发送通知");
            updatePermissionDisplay(postNotificationsPermission);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            String nearbyWifiDevicesPermission = Manifest.permission.NEARBY_WIFI_DEVICES;
            permissionList.add(nearbyWifiDevicesPermission);
            permissionDescriptions.put(nearbyWifiDevicesPermission, "访问附近WIFI设备");
            updatePermissionDisplay(nearbyWifiDevicesPermission);
        }
    }

    private void updatePermissionDisplay(String permission) {
        String status = isPermissionGranted(permission) ? "✓ 已授权" : "✗ 未授权";
        String displayText = permissionDescriptions.get(permission) + " - " + status;

        // 查找并替换现有的显示文本
        for (int i = 0; i < permissionDisplayList.size(); i++) {
            if (permissionDisplayList.get(i).startsWith(permissionDescriptions.get(permission))) {
                permissionDisplayList.set(i, displayText);
                return;
            }
        }
        // 如果没找到，添加新的
        permissionDisplayList.add(displayText);
    }

    private void refreshPermissionDisplay() {
        for (int i = 0; i < permissionList.size(); i++) {
            String permission = permissionList.get(i);
            String status = isPermissionGranted(permission) ? "✓ 已授权" : "✗ 未授权";
            String displayText = permissionDescriptions.get(permission) + " - " + status;
            permissionDisplayList.set(i, displayText);
        }
        adapter.notifyDataSetChanged();
    }

    private boolean isPermissionGranted(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private void setupUI() {
        // 创建主布局容器
        android.widget.LinearLayout mainLayout = new android.widget.LinearLayout(this);
        mainLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(0xFFFFFFFF); // 白色背景

        // 创建标题
        TextView title = new TextView(this);
        title.setText("权限管理");
        title.setTextSize(20);
        title.setPadding(50, 50, 50, 20);
        title.setBackgroundColor(0xFFE0E0E0); // 浅灰色背景
        mainLayout.addView(title);

        // 创建ListView
        permissionListView = new ListView(this);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, permissionDisplayList);
        permissionListView.setAdapter(adapter);

        permissionListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedPermission = permissionList.get(position);
                if (!isPermissionGranted(selectedPermission)) {
                    showPermissionRequestDialog(selectedPermission);
                } else {
                    Toast.makeText(permissionrequest.this,
                            permissionDescriptions.get(selectedPermission) + " 权限已拥有",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        mainLayout.addView(permissionListView);

        setContentView(mainLayout);
    }

    private void showPermissionRequestDialog(String permission) {
        new AlertDialog.Builder(this)
                .setTitle("请求权限")
                .setMessage("此应用需要 " + permissionDescriptions.get(permission) + " 权限才能正常工作。\n是否允许？")
                .setPositiveButton("允许", (dialog, which) -> {
                    requestPermission(permission);
                })
                .setNegativeButton("拒绝", (dialog, which) -> {
                    Toast.makeText(permissionrequest.this,
                            "您拒绝了 " + permissionDescriptions.get(permission) + " 权限",
                            Toast.LENGTH_SHORT).show();
                })
                .create()
                .show();
    }

    private void requestPermission(String permission) {
        ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "权限已授予", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "权限被拒绝", Toast.LENGTH_SHORT).show();
            }
            // 刷新权限状态显示
            refreshPermissionDisplay();
        }
    }
}