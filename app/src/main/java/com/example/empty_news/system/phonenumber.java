package com.example.empty_news.system;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class phonenumber extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CALL_PHONE = 1;
    private EditText phoneNumberEditText;
    private Button callButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(android.graphics.Color.WHITE);

        // 设置边距
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        // 创建电话号码输入框
        phoneNumberEditText = new EditText(this);
        phoneNumberEditText.setHint("请输入电话号码");
        phoneNumberEditText.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layout.addView(phoneNumberEditText);

        // 创建拨号按钮
        callButton = new Button(this);
        callButton.setText("拨打电话");
        callButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall();
            }
        });

        // 添加按钮到布局
        layout.addView(callButton);

        // 设置布局为内容视图
        setContentView(layout);
    }

    private void makePhoneCall() {
        String phoneNumber = phoneNumberEditText.getText().toString().trim();

        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "请输入电话号码", Toast.LENGTH_SHORT).show();
            return;
        }

        // 检查拨打电话权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            // 请求拨打电话权限
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    PERMISSION_REQUEST_CALL_PHONE
            );
        } else {
            // 权限已授予，直接拨打电话
            initiateCall(phoneNumber);
        }
    }

    private void initiateCall(String phoneNumber) {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + phoneNumber));

        if (callIntent.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(callIntent);
            } catch (SecurityException e) {
                Toast.makeText(this, "拨打电话失败", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "没有可用的拨号应用", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case PERMISSION_REQUEST_CALL_PHONE: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 权限被授予，执行拨打电话操作
                    String phoneNumber = phoneNumberEditText.getText().toString().trim();
                    if (!phoneNumber.isEmpty()) {
                        initiateCall(phoneNumber);
                    }
                } else {
                    // 权限被拒绝
                    Toast.makeText(this, "权限被拒绝，无法拨打电话", Toast.LENGTH_SHORT).show();
                }
                return;
            }
        }
    }
}