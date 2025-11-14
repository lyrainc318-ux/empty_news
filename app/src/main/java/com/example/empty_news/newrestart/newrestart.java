package com.example.empty_news.newrestart;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;
import com.example.empty_news.add.code;
import com.example.empty_news.add.huihua;
import com.example.empty_news.add.music;
import com.example.empty_news.add.photo;
import com.example.empty_news.add.shebei;
import com.example.empty_news.add.story;
import com.example.empty_news.add.video;
import com.example.empty_news.add.xiaoshuo;
import com.example.empty_news.add.xiaoshuoxiezuo;
import com.example.empty_news.add.xiaoshuoyuedu;
import com.example.empty_news.add.xunbao;
import com.example.empty_news.add.yinyue;
import com.example.empty_news.add.search;
import com.example.empty_news.ai.ai_button;
import com.example.empty_news.ai.alice;
import com.example.empty_news.ai.ceshi;
import com.example.empty_news.ai.inc;
import com.example.empty_news.ai.nai;
import com.example.empty_news.profile.settime.pay;
import com.example.empty_news.system.phonenumber;

import java.util.HashMap;
import java.util.Map;

public class newrestart extends AppCompatActivity {

    // 映射关系：TextView ID -> 目标Activity类
    private static final Map<String, Class<?>> CLICK_MAP = new HashMap<String, Class<?>>() {{
        put("textLine2", com.example.empty_news.system.news.class);
        put("textLine3", pay.class);
        put("textLine4", search.class);
        put("textLine5", shebei.class);
        put("textLine6", alice.class);
        put("textLine7", phonenumber.class);
        put("textLine8", com.example.empty_news.system.alarm.alarm.class);
        put("textLine9", com.example.empty_news.system.email.class);
        put("textLine10", com.example.empty_news.system.compass.class);
        put("textLine11", com.example.empty_news.system.novel.class);
        put("textLine12", com.example.empty_news.system.paste.class);
        put("textLine30", com.example.empty_news.add.jisuan.class);
        put("textLine31", com.example.empty_news.system.document.class);
        put("textLine32", com.example.empty_news.add.trans.class);
        put("textLine33", com.example.empty_news.add.map.class);
        put("textLine34", com.example.empty_news.system.softstore.class);
        put("textLine37", com.example.empty_news.add.zhibo.class);
        put("textLine38", com.example.empty_news.system.video.class);
        put("textLine39", com.example.empty_news.add.weather.class);
        put("textLine40", com.example.empty_news.system.calendar.class);
        put("textLine44", com.example.empty_news.add.xiaozujian.class);
        put("textLine45", com.example.empty_news.gif.gif.class);
        put("textLine47", com.example.empty_news.webkit.mainpage.class);
        put("textLine51", com.example.empty_news.add.rizhi.class);
        put("textLine53", com.example.empty_news.a.link.class);
        put("textLine54", com.example.empty_news.add.version.class);
        put("textLine56", com.example.empty_news.add.weixin.class);
        put("textLine57", com.example.empty_news.add.FileBrowserActivity.class);
        put("textLine58", com.example.empty_news.profile.set.class);
        put("textLine59", com.example.empty_news.add.DeviceInfoActivity.class);
        put("textLine60", com.example.empty_news.newfits.newfits.class);
        put("textLine61", com.example.empty_news.system.apk.class);
        put("textLine62", com.example.empty_news.system.permissionrequest.class);
        put("textLine63", com.example.empty_news.system.yellow.class);
        put("textLine64", com.example.empty_news.system.musicnet.class);
        put("textLine65", com.example.empty_news.system.twitter.class);
        put("textLine66", com.example.empty_news.system.github.class);
        put("textLine67", com.example.empty_news.system.message.class);
        put("textLine68", com.example.empty_news.system.movie.class);
        put("textLine69", com.example.empty_news.system.vpn.class);
    }};

    private Map<String, TextView> textViewMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建 ScrollView
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        // 创建主 LinearLayout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.WHITE);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        mainLayout.setPadding(padding, padding, padding, padding);

        // 创建边框样式
        GradientDrawable borderDrawable = createBorderDrawable();

        // 创建各个 FrameLayout 和 TextView
        createTextViewItem(mainLayout, "textLine2", "讯报", borderDrawable);
        createTextViewItem(mainLayout, "textLine3", "积分", borderDrawable);
        createTextViewItem(mainLayout, "textLine4", "搜索", borderDrawable);
        createTextViewItem(mainLayout, "textLine5", "设备", borderDrawable);
        createTextViewItem(mainLayout, "textLine6", "AI", borderDrawable);
        createTextViewItem(mainLayout, "textLine7", "电话", borderDrawable);
        createTextViewItem(mainLayout, "textLine8", "闹钟", borderDrawable);
        createTextViewItem(mainLayout, "textLine9", "邮件", borderDrawable);
        createTextViewItem(mainLayout, "textLine10", "指南针", borderDrawable);
        createTextViewItem(mainLayout, "textLine11", "小说", borderDrawable);
        createTextViewItem(mainLayout, "textLine12", "剪切板", borderDrawable);
        createTextViewItem(mainLayout, "textLine30", "Latex", borderDrawable);
        createTextViewItem(mainLayout, "textLine31", "文档", borderDrawable);
        createTextViewItem(mainLayout, "textLine32", "翻译", borderDrawable);
        createTextViewItem(mainLayout, "textLine33", "地图", borderDrawable);
        createTextViewItem(mainLayout, "textLine34", "应用市场", borderDrawable);
        createTextViewItem(mainLayout, "textLine37", "直播", borderDrawable);
        createTextViewItem(mainLayout, "textLine38", "本地视频", borderDrawable);
        createTextViewItem(mainLayout, "textLine39", "天气", borderDrawable);
        createTextViewItem(mainLayout, "textLine40", "日程", borderDrawable);
        createTextViewItem(mainLayout, "textLine44", "小组件", borderDrawable);
        createTextViewItem(mainLayout, "textLine45", "表情包", borderDrawable);
        createTextViewItem(mainLayout, "textLine47", "数字藏品", borderDrawable);
        createTextViewItem(mainLayout, "textLine51", "日志记录", borderDrawable);
        createTextViewItem(mainLayout, "textLine53", "联系我们", borderDrawable);
        createTextViewItem(mainLayout, "textLine54", "版本信息", borderDrawable);
        createTextViewItem(mainLayout, "textLine56", "微信支持", borderDrawable);
        createTextViewItem(mainLayout, "textLine57", "技术支持", borderDrawable);
        createTextViewItem(mainLayout, "textLine59", "设备信息", borderDrawable);
        createTextViewItem(mainLayout, "textLine60", "系统功能", borderDrawable);
        createTextViewItem(mainLayout, "textLine61", "分享软件", borderDrawable);
        createTextViewItem(mainLayout, "textLine62", "权限", borderDrawable);
        createTextViewItem(mainLayout, "textLine63", "成人专区", borderDrawable);
        createTextViewItem(mainLayout, "textLine64", "在线音乐", borderDrawable);
        createTextViewItem(mainLayout, "textLine65", "X", borderDrawable);
        createTextViewItem(mainLayout, "textLine66", "github", borderDrawable);
        createTextViewItem(mainLayout, "textLine67", "短信", borderDrawable);
        createTextViewItem(mainLayout, "textLine68", "开眼视频", borderDrawable);
        createTextViewItem(mainLayout, "textLine69", "VPN", borderDrawable);

        // 添加底部TextView
        TextView bottomTextView = new TextView(this);
        bottomTextView.setText("Rynx");
        bottomTextView.setTextSize(18);
        bottomTextView.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        LinearLayout.LayoutParams bottomParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bottomParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        mainLayout.addView(bottomTextView, bottomParams);

        // 设置主布局到 ScrollView
        scrollView.addView(mainLayout);
        setContentView(scrollView);

        // 设置所有 TextView 的点击事件
        for (Map.Entry<String, TextView> entry : textViewMap.entrySet()) {
            TextView textView = entry.getValue();
            String id = entry.getKey();

            Class<?> targetActivity = CLICK_MAP.get(id);
            if (targetActivity != null) {
                textView.setOnClickListener(v -> startActivity(
                        new Intent(newrestart.this, targetActivity)
                ));
            }
        }
    }

    private void createTextViewItem(LinearLayout parent, String id, String text, GradientDrawable borderDrawable) {
        FrameLayout frameLayout = new FrameLayout(this);

        // 设置 FrameLayout 的布局参数
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 100, getResources().getDisplayMetrics())
        );
        int marginBottom = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 15, getResources().getDisplayMetrics());
        frameParams.bottomMargin = marginBottom;
        frameLayout.setLayoutParams(frameParams);

        // 设置边框背景
        frameLayout.setBackground(borderDrawable);

        // 创建 TextView
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(18);
        textView.setGravity(Gravity.CENTER);

        // 设置 TextView 的布局参数
        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        textParams.gravity = Gravity.CENTER;
        textView.setLayoutParams(textParams);

        // 添加 TextView 到 FrameLayout
        frameLayout.addView(textView);

        // 将 TextView 添加到映射表
        textViewMap.put(id, textView);

        // 添加 FrameLayout 到父布局
        parent.addView(frameLayout);
    }

    private GradientDrawable createBorderDrawable() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.WHITE); // 背景色
        drawable.setStroke(2, Color.GRAY); // 边框宽度和颜色
        return drawable;
    }
}