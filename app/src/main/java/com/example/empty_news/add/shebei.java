package com.example.empty_news.add;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class shebei extends AppCompatActivity {
    private static final int REQUEST_ENABLE_BT = 1001;
    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 1002;

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothManager bluetoothManager;
    private TextView statusText;
    private TextView connectionStatusText;
    private TextView deviceStatusText;
    private TextView pairedDevicesText;
    private TextView nearbyDevicesText;
    private Button refreshButton;
    private Button toggleBluetoothButton;

    private final List<BluetoothDevice> nearbyDevices = new ArrayList<>();
    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                updateBluetoothStatus();
                if (state == BluetoothAdapter.STATE_OFF) {
                    nearbyDevices.clear();
                    updateNearbyDevices();
                }
            } else if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                // 检查权限后才添加设备
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN)
                            == PackageManager.PERMISSION_GRANTED) {
                        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                        if (device != null && !nearbyDevices.contains(device)) {
                            nearbyDevices.add(device);
                            updateNearbyDevices();
                        }
                    }
                } else {
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (device != null && !nearbyDevices.contains(device)) {
                        nearbyDevices.add(device);
                        updateNearbyDevices();
                    }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                updateNearbyDevices();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createMainLayout());

        initializeBluetooth();
        checkPermissionsAndInitialize();
    }

    private LinearLayout createMainLayout() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);
        // 设置背景颜色为白色
        layout.setBackgroundColor(android.graphics.Color.WHITE);

        statusText = new TextView(this);
        statusText.setTextSize(16);
        layout.addView(statusText);

        connectionStatusText = new TextView(this);
        connectionStatusText.setTextSize(16);
        layout.addView(connectionStatusText);

        deviceStatusText = new TextView(this);
        deviceStatusText.setTextSize(16);
        layout.addView(deviceStatusText);

        pairedDevicesText = new TextView(this);
        pairedDevicesText.setTextSize(16);
        layout.addView(pairedDevicesText);

        nearbyDevicesText = new TextView(this);
        nearbyDevicesText.setTextSize(16);
        layout.addView(nearbyDevicesText);

        toggleBluetoothButton = new Button(this);
        toggleBluetoothButton.setText("开启/关闭蓝牙");
        toggleBluetoothButton.setOnClickListener(v -> toggleBluetooth());
        layout.addView(toggleBluetoothButton);

        refreshButton = new Button(this);
        refreshButton.setText("刷新设备");
        refreshButton.setOnClickListener(v -> startDeviceDiscovery());
        layout.addView(refreshButton);

        return layout;
    }

    private void initializeBluetooth() {
        bluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "设备不支持蓝牙", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void checkPermissionsAndInitialize() {
        String[] permissions = getRequiredPermissions();
        List<String> permissionsToRequest = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsToRequest.toArray(new String[0]),
                    REQUEST_BLUETOOTH_PERMISSIONS);
        } else {
            registerBluetoothReceiver();
            updateAllStatus();
        }
    }

    private String[] getRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
        } else {
            return new String[]{
                    Manifest.permission.BLUETOOTH,
                    Manifest.permission.BLUETOOTH_ADMIN,
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
        }
    }

    private void registerBluetoothReceiver() {
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
            filter.addAction(BluetoothDevice.ACTION_FOUND);
            filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
            registerReceiver(bluetoothReceiver, filter);
        } catch (SecurityException e) {
            Toast.makeText(this, "需要蓝牙权限才能使用此功能", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateAllStatus() {
        updateBluetoothStatus();
        updatePairedDevices();
        updateNearbyDevices();
    }

    private void updateBluetoothStatus() {
        if (bluetoothAdapter == null) return;

        String status = "蓝牙状态: " + (
                bluetoothAdapter.isEnabled() ? "已开启" : "已关闭"
        );
        statusText.setText(status);

        if (bluetoothAdapter.isEnabled()) {
            connectionStatusText.setText("连接状态: 未连接设备");
            deviceStatusText.setText("设备状态: 未连接");
        } else {
            connectionStatusText.setText("连接状态: 蓝牙已关闭");
            deviceStatusText.setText("设备状态: 不可用");
        }
    }

    private void updatePairedDevices() {
        if (bluetoothAdapter == null) return;

        // 检查权限后才获取配对设备
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED) {
                try {
                    Set<BluetoothDevice> bondedDevices = bluetoothAdapter.getBondedDevices();
                    displayPairedDevices(bondedDevices);
                } catch (SecurityException e) {
                    pairedDevicesText.setText("已配对设备:\n权限不足，无法获取配对设备");
                }
            } else {
                pairedDevicesText.setText("已配对设备:\n需要蓝牙连接权限");
            }
        } else {
            // Android 12以下版本
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH)
                    == PackageManager.PERMISSION_GRANTED) {
                try {
                    Set<BluetoothDevice> bondedDevices = bluetoothAdapter.getBondedDevices();
                    displayPairedDevices(bondedDevices);
                } catch (SecurityException e) {
                    pairedDevicesText.setText("已配对设备:\n权限不足，无法获取配对设备");
                }
            } else {
                pairedDevicesText.setText("已配对设备:\n需要蓝牙权限");
            }
        }
    }

    private void displayPairedDevices(Set<BluetoothDevice> bondedDevices) {
        StringBuilder sb = new StringBuilder("已配对设备:\n");
        if (bondedDevices.isEmpty()) {
            sb.append("无配对设备");
        } else {
            for (BluetoothDevice device : bondedDevices) {
                sb.append("- ").append(device.getName()).append(" (").append(device.getAddress()).append(")\n");
            }
        }
        pairedDevicesText.setText(sb.toString());
    }

    private void updateNearbyDevices() {
        StringBuilder sb = new StringBuilder("附近设备:\n");
        if (nearbyDevices.isEmpty()) {
            sb.append("无设备");
        } else {
            for (BluetoothDevice device : nearbyDevices) {
                sb.append("- ").append(device.getName()).append(" (").append(device.getAddress()).append(")\n");
            }
        }
        nearbyDevicesText.setText(sb.toString());
    }

    private void toggleBluetooth() {
        if (bluetoothAdapter == null) return;

        if (bluetoothAdapter.isEnabled()) {
            bluetoothAdapter.disable();
        } else {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            if (enableBtIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            }
        }
    }

    private void startDeviceDiscovery() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "请先开启蓝牙", Toast.LENGTH_SHORT).show();
            return;
        }

        // 检查扫描权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "需要蓝牙扫描权限", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "需要位置权限才能扫描设备", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }

        nearbyDevices.clear();
        updateNearbyDevices();

        // 开始扫描前再次检查权限
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                        == PackageManager.PERMISSION_GRANTED) {
                    bluetoothAdapter.startDiscovery();
                } else {
                    Toast.makeText(this, "需要蓝牙扫描权限", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    bluetoothAdapter.startDiscovery();
                } else {
                    Toast.makeText(this, "需要位置权限才能扫描设备", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "权限不足，无法开始扫描: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BT) {
            updateBluetoothStatus();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                registerBluetoothReceiver();
                updateAllStatus();
            } else {
                Toast.makeText(this, "需要蓝牙权限才能使用此功能", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(bluetoothReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver was not registered
        }
    }
}