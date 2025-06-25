package com.example.empty_news.profile;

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

import java.util.HashMap;
import java.util.Map;

public class set extends AppCompatActivity {

    // 映射关系：TextView ID -> 目标Activity类
    private static final Map<String, Class<?>> CLICK_MAP = new HashMap<String, Class<?>>() {{
        put("textLine3", com.example.empty_news.newrestart.newrestart.class);
        put("textLine4", com.example.empty_news.chinese.chinese.class);
        put("textLine5", com.example.empty_news.system.files.class);
        put("textLine6", com.example.empty_news.system.background.background.class);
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
        createTextViewItem(mainLayout, "textLine3", "新版界面", borderDrawable);
        createTextViewItem(mainLayout, "textLine4", "中文键盘", borderDrawable);
        createTextViewItem(mainLayout, "textLine5", "私有文件", borderDrawable);
        createTextViewItem(mainLayout, "textLine6", "视频背景", borderDrawable);

        // 添加底部TextView
        TextView bottomTextView = new TextView(this);
        bottomTextView.setText("LyraInc");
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
                        new Intent(set.this, targetActivity)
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