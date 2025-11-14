package com.example.empty_news.system;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class email extends AppCompatActivity {

    private static final String PREFS_NAME = "EmailPrefs";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private LinearLayout mainLayout;
    private SharedPreferences sharedPreferences;
    private EditText emailInput;
    private EditText passwordInput;
    private Button loginButton;
    private Button logoutButton;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 初始化SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // 创建主布局
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(android.graphics.Color.WHITE);

        // 创建滚动视图容器
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(mainLayout);
        setContentView(scrollView);

        // 检查是否已登录
        boolean isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);

        if (isLoggedIn) {
            showLoggedInView();
        } else {
            showLoginView();
        }
    }

    private void showLoginView() {
        // 清空当前布局
        mainLayout.removeAllViews();

        // 创建邮箱输入框
        TextView emailLabel = new TextView(this);
        emailLabel.setText("邮箱地址:");
        emailLabel.setTextSize(16);
        emailLabel.setPadding(50, 50, 50, 10);
        mainLayout.addView(emailLabel);

        emailInput = new EditText(this);
        emailInput.setHint("请输入邮箱地址");
        emailInput.setPadding(50, 30, 50, 30);
        emailInput.setTextSize(16);
        mainLayout.addView(emailInput);

        // 创建密码输入框
        TextView passwordLabel = new TextView(this);
        passwordLabel.setText("密码:");
        passwordLabel.setTextSize(16);
        passwordLabel.setPadding(50, 30, 50, 10);
        mainLayout.addView(passwordLabel);

        passwordInput = new EditText(this);
        passwordInput.setHint("请输入密码");
        passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setPadding(50, 30, 50, 30);
        passwordInput.setTextSize(16);
        mainLayout.addView(passwordInput);

        // 创建登录按钮
        loginButton = new Button(this);
        loginButton.setText("登录");
        loginButton.setPadding(50, 40, 50, 40);
        loginButton.setTextSize(18);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });
        mainLayout.addView(loginButton);

        // 尝试从SharedPreferences中恢复已保存的邮箱
        String savedEmail = sharedPreferences.getString(KEY_EMAIL, "");
        if (!TextUtils.isEmpty(savedEmail)) {
            emailInput.setText(savedEmail);
        }
    }

    private void showLoggedInView() {
        // 清空当前布局
        mainLayout.removeAllViews();

        // 创建状态文本
        statusText = new TextView(this);
        String savedEmail = sharedPreferences.getString(KEY_EMAIL, "未知邮箱");
        statusText.setText("已登录邮箱: " + savedEmail);
        statusText.setTextSize(18);
        statusText.setPadding(50, 100, 50, 50);
        statusText.setTextColor(android.graphics.Color.BLUE);
        mainLayout.addView(statusText);

        // 创建邮箱功能区域（这里只是示例，实际应用中会集成邮箱API）
        TextView functionalityText = new TextView(this);
        functionalityText.setText("邮箱功能区域\n\n" +
                "• 收件箱\n" +
                "• 发件箱\n" +
                "• 草稿箱\n" +
                "• 已发送\n" +
                "• 已删除");
        functionalityText.setTextSize(16);
        functionalityText.setPadding(50, 50, 50, 50);
        functionalityText.setTextColor(android.graphics.Color.BLACK);
        mainLayout.addView(functionalityText);

        // 创建登出按钮
        logoutButton = new Button(this);
        logoutButton.setText("登出");
        logoutButton.setPadding(50, 40, 50, 40);
        logoutButton.setTextSize(18);
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });
        mainLayout.addView(logoutButton);
    }

    private void performLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "请输入邮箱地址", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
            return;
        }

        // 这里应该调用实际的邮箱登录API
        // 为了演示，我们直接认为登录成功
        // 实际应用中需要验证邮箱和密码
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASSWORD, password); // 注意：实际应用中不应明文存储密码
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();

        Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
        showLoggedInView();
    }

    private void performLogout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();

        Toast.makeText(this, "已登出", Toast.LENGTH_SHORT).show();
        showLoginView();
    }
}