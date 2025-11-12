package com.example.empty_news.chinese;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class chinese extends AppCompatActivity {

    private static final String TAG = "ChineseIMEActivity";
    private static final String INPUT_METHOD_SERVICE_NAME = "com.example.empty_news.chinese.ChineseInputMethodService";
    private TextView statusTextView;
    private Button enableButton;
    private Button settingsButton;
    private Button checkStatusButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- 使用 Java 代码创建页面布局 ---
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        // 状态显示 TextView
        statusTextView = new TextView(this);
        statusTextView.setText("正在检查状态...");
        statusTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusTextView.setPadding(0, 0, 0, dpToPx(16)); // 底部留空
        statusTextView.setId(View.generateViewId()); // 生成唯一 ID

        // 刷新状态按钮
        checkStatusButton = new Button(this);
        checkStatusButton.setText("刷新状态");
        checkStatusButton.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        LinearLayout.LayoutParams checkStatusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        checkStatusParams.setMargins(0, 0, 0, dpToPx(8)); // 设置底部 margin
        checkStatusButton.setLayoutParams(checkStatusParams);
        checkStatusButton.setOnClickListener(v -> updateStatus());

        // 启用输入法按钮
        enableButton = new Button(this);
        enableButton.setText("启用输入法");
        enableButton.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        LinearLayout.LayoutParams enableButtonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        enableButtonParams.setMargins(0, 0, 0, dpToPx(8)); // 设置底部 margin
        enableButton.setLayoutParams(enableButtonParams);
        enableButton.setOnClickListener(v -> {
            if (!isServiceRegistered()) {
                Toast.makeText(this, "错误：输入法服务未在 AndroidManifest.xml 中注册！", Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
            startActivity(intent);
        });

        // 系统输入法设置按钮
        settingsButton = new Button(this);
        settingsButton.setText("系统输入法设置");
        settingsButton.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        LinearLayout.LayoutParams settingsButtonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        settingsButtonParams.setMargins(0, 0, 0, dpToPx(8)); // 设置底部 margin
        settingsButton.setLayoutParams(settingsButtonParams);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            startActivity(intent);
        });

        // 将组件添加到主布局
        mainLayout.addView(statusTextView);
        mainLayout.addView(checkStatusButton);
        mainLayout.addView(enableButton);
        mainLayout.addView(settingsButton);

        // 将主布局设置为 Activity 的内容视图
        ScrollView scrollView = new ScrollView(this); // 添加 ScrollView 以防内容过长
        scrollView.addView(mainLayout);
        setContentView(scrollView);
        // --- 布局创建完成 ---

        updateStatus(); // 初始检查状态
    }

    /**
     * 更新 UI 上的状态显示
     */
    private void updateStatus() {
        Log.d(TAG, "Checking status...");
        StringBuilder status = new StringBuilder();

        // 1. 检查服务是否在 AndroidManifest.xml 中注册
        if (!isServiceRegistered()) {
            status.append("错误：输入法服务 (").append(INPUT_METHOD_SERVICE_NAME)
                    .append(") 未在 AndroidManifest.xml 中注册或配置不正确！\n");
            status.append("请检查：\n");
            status.append("- <service> 标签是否正确声明\n");
            status.append("- 是否有 BIND_INPUT_METHOD 权限\n");
            status.append("- 是否有正确的 intent-filter (action: android.view.InputMethod)\n");
            status.append("- 是否有正确的 meta-data (name: android.view.im)\n");
            status.append("\n");
            // 如果服务未注册，其他检查没有意义，直接显示错误
            statusTextView.setText(status.toString());
            statusTextView.setTextColor(Color.parseColor("#CC0000")); // 设置错误颜色
            enableButton.setEnabled(false); // 禁用可能无效的按钮
            return; // 直接返回，不再进行后续检查
        } else {
            status.append("✓ 服务已在 AndroidManifest.xml 中注册。\n");
        }

        // 2. 检查服务是否已在系统输入法设置中启用
        if (isInputMethodEnabled()) {
            status.append("✓ 输入法已在系统设置中启用。\n");
        } else {
            status.append("✗ 输入法尚未在系统设置中启用。\n");
            status.append("请前往设置 > 系统 > 语言和输入法 > 虚拟键盘，启用本应用。\n");
            status.append("点击上方 '启用输入法' 按钮可快速跳转。\n");
        }

        // 3. 检查服务是否是当前正在使用的输入法
        if (isCurrentInputMethod()) {
            status.append("✓ 输入法当前正在被使用。\n");
            status.append("现在可以在文本框中看到键盘了！\n");
            statusTextView.setTextColor(Color.parseColor("#008800")); // 设置成功颜色
        } else {
            status.append("✗ 输入法未被设置为当前使用的输入法。\n");
            status.append("请在需要输入的文本框中，长按或点击弹出菜单，选择本输入法。\n");
            if (!isInputMethodEnabled()) {
                // 如果尚未启用，提示先启用
                status.append("（请先启用输入法）\n");
            }
            statusTextView.setTextColor(Color.parseColor("#FF8800")); // 设置警告颜色
        }

        statusTextView.setText(status.toString());
        enableButton.setEnabled(true); // 服务已注册，启用按钮
    }

    /**
     * 检查输入法服务是否在 AndroidManifest.xml 中注册
     */
    private boolean isServiceRegistered() {
        try {
            PackageManager pm = getPackageManager();
            var services = pm.queryIntentServices(
                    new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS),
                    PackageManager.GET_SERVICES | PackageManager.GET_META_DATA
            );

            for (var serviceInfo : services) {
                if (INPUT_METHOD_SERVICE_NAME.equals(serviceInfo.serviceInfo.name)) {
                    Log.d(TAG, "Service " + INPUT_METHOD_SERVICE_NAME + " is registered.");
                    if (serviceInfo.serviceInfo.metaData != null &&
                            serviceInfo.serviceInfo.metaData.containsKey("android.view.im")) {
                        Log.d(TAG, "Service " + INPUT_METHOD_SERVICE_NAME + " has required metadata.");
                        return true;
                    } else {
                        Log.e(TAG, "Service " + INPUT_METHOD_SERVICE_NAME + " is registered but missing required metadata 'android.view.im'.");
                        return false;
                    }
                }
            }
            Log.e(TAG, "Service " + INPUT_METHOD_SERVICE_NAME + " is NOT registered in AndroidManifest.xml or missing required metadata.");
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error checking service registration: ", e);
            return false;
        }
    }

    /**
     * 检查输入法是否已在系统设置中启用
     */
    private boolean isInputMethodEnabled() {
        String enabledInputMethods = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ENABLED_INPUT_METHODS
        );
        Log.d(TAG, "Enabled input methods: " + enabledInputMethods);
        if (enabledInputMethods != null) {
            return enabledInputMethods.contains(getPackageName() + "/" + INPUT_METHOD_SERVICE_NAME);
        }
        return false;
    }

    /**
     * 检查输入法是否是当前正在使用的输入法
     */
    private boolean isCurrentInputMethod() {
        String currentInputMethod = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.DEFAULT_INPUT_METHOD
        );
        Log.d(TAG, "Current input method: " + currentInputMethod);
        return currentInputMethod != null &&
                currentInputMethod.equals(getPackageName() + "/" + INPUT_METHOD_SERVICE_NAME);
    }

    /**
     * 将 dp 转换为 px
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}