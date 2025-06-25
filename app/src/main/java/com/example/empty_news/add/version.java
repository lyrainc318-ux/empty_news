package com.example.empty_news.add;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class version extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.WHITE); // 设置主布局背景为白色

        // 创建信息展示框
        LinearLayout infoBox = new LinearLayout(this);
        infoBox.setOrientation(LinearLayout.VERTICAL);
        infoBox.setBackgroundColor(0xFF3498DB); // 蓝色背景
        infoBox.setPadding(dp2px(16), dp2px(16), dp2px(16), dp2px(16));

        // 设置圆角边框（需要drawable资源，这里用普通背景）
        infoBox.setBackground(getRoundedBackground());

        // 设置布局参数
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int margin = dp2px(16);
        boxParams.setMargins(margin, margin, margin, 0);
        infoBox.setLayoutParams(boxParams);

        // 获取应用信息
        String versionName = getAppVersionName();
        long installTime = getAppInstallTime();
        long updateTime = getAppUpdateTime();

        // 创建信息文本
        TextView versionText = new TextView(this);
        versionText.setText("版本号: " + versionName);
        versionText.setTextColor(0xFFFFFFFF); // 白色文字
        versionText.setTextSize(16);

        TextView installText = new TextView(this);
        installText.setText("安装时间: " + formatTime(installTime));
        installText.setTextColor(0xFFFFFFFF);
        installText.setTextSize(16);

        TextView updateText = new TextView(this);
        updateText.setText("更新时间: " + formatTime(updateTime));
        updateText.setTextColor(0xFFFFFFFF);
        updateText.setTextSize(16);

        TextView authorText = new TextView(this);
        authorText.setText("作者: LyraInc");
        authorText.setTextColor(0xFFFFFFFF);
        authorText.setTextSize(16);

        TextView contactText = new TextView(this);
        contactText.setText("联系方式: pashpon@qq.com");
        contactText.setTextColor(0xFFFFFFFF);
        contactText.setTextSize(16);

        // 添加到展示框
        infoBox.addView(versionText);
        infoBox.addView(installText);
        infoBox.addView(updateText);
        infoBox.addView(authorText);
        infoBox.addView(contactText);

        // 添加到主布局
        mainLayout.addView(infoBox);

        // 使用ScrollView以支持滚动
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(mainLayout);

        setContentView(scrollView);
    }

    private String getAppVersionName() {
        try {
            PackageManager pm = getPackageManager();
            PackageInfo pInfo = pm.getPackageInfo(getPackageName(), 0);
            return pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "未知";
        }
    }

    private long getAppInstallTime() {
        try {
            PackageManager pm = getPackageManager();
            PackageInfo pInfo = pm.getPackageInfo(getPackageName(), 0);
            return pInfo.firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    private long getAppUpdateTime() {
        try {
            PackageManager pm = getPackageManager();
            PackageInfo pInfo = pm.getPackageInfo(getPackageName(), 0);
            return pInfo.lastUpdateTime;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    private String formatTime(long time) {
        if (time == 0) return "未知";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date(time));
    }

    private int dp2px(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private android.graphics.drawable.Drawable getRoundedBackground() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(0xFF3498DB); // 蓝色背景
        drawable.setCornerRadius(dp2px(8)); // 轻微圆角
        return drawable;
    }
}