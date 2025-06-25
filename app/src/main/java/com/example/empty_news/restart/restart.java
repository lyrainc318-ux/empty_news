package com.example.empty_news.restart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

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

public class restart extends AppCompatActivity {

    // 映射关系：TextView ID -> 目标Activity类
    private static final Map<Integer, Class<?>> CLICK_MAP = new HashMap<Integer, Class<?>>() {{
        put(R.id.textLine2, xunbao.class);
        put(R.id.textLine3, pay.class);
        put(R.id.textLine4, search.class);
        put(R.id.textLine5, shebei.class);
        put(R.id.textLine6, alice.class);
        put(R.id.textLine7, inc.class);
        put(R.id.textLine9, nai.class);
        put(R.id.textLine10, ai_button.class);
        put(R.id.textLine11, ceshi.class);
        put(R.id.textLine12, huihua.class);
        put(R.id.textLine13, xiaoshuo.class);
        put(R.id.textLine14, yinyue.class);
        put(R.id.textLine15, code.class);
        put(R.id.textLine16, video.class);
        put(R.id.textLine17, story.class);
        put(R.id.textLine18, music.class);
        put(R.id.textLine19, photo.class);
        put(R.id.textLine20, xiaoshuoyuedu.class);
        put(R.id.textLine21, xiaoshuoxiezuo.class);
        put(R.id.textLine22, com.example.empty_news.a.lycn.class);
        put(R.id.textLine23, com.example.empty_news.video.video.class);
        put(R.id.textLine24, com.example.empty_news.add.arcstore.class);
        put(R.id.textLine25, com.example.empty_news.fu.shop.class);
        put(R.id.textLine26, com.example.empty_news.a.news.class);
        put(R.id.textLine27, com.example.empty_news.kit.notice.class);
        put(R.id.textLine28, com.example.empty_news.add.read.class);
        put(R.id.textLine29, com.example.empty_news.add.runcode.class);
        put(R.id.textLine30, com.example.empty_news.add.jisuan.class);
        put(R.id.textLine31, com.example.empty_news.add.page.class);
        put(R.id.textLine32, com.example.empty_news.add.trans.class);
        put(R.id.textLine33, com.example.empty_news.add.map.class);
        put(R.id.textLine34, com.example.empty_news.add.soft.class);
        put(R.id.textLine35, com.example.empty_news.add.develop.class);
        put(R.id.textLine36, com.example.empty_news.add.phone.class);
        put(R.id.textLine37, com.example.empty_news.add.zhibo.class);
        put(R.id.textLine38, com.example.empty_news.add.word.class);
        put(R.id.textLine39, com.example.empty_news.add.weather.class);
        put(R.id.textLine40, com.example.empty_news.add.daily.class);
        put(R.id.textLine41, com.example.empty_news.add.ipay.class);
        put(R.id.textLine42, com.example.empty_news.add.ps.class);
        put(R.id.textLine43, com.example.empty_news.add.waimai.class);
        put(R.id.textLine44, com.example.empty_news.add.xiaozujian.class);
        put(R.id.textLine45, com.example.empty_news.gif.gif.class);
        put(R.id.textLine46, com.example.empty_news.a.writer.photo.class);
        put(R.id.textLine47, com.example.empty_news.webkit.mainpage.class);
        put(R.id.textLine48, com.example.empty_news.add.gexing.class);
        put(R.id.textLine50, com.example.empty_news.add.pingtai.class);
        put(R.id.textLine51, com.example.empty_news.add.rizhi.class);
        put(R.id.textLine52, com.example.empty_news.add.fabu.class);
        put(R.id.textLine53, com.example.empty_news.a.link.class);
        put(R.id.textLine54, com.example.empty_news.add.version.class);
        put(R.id.textLine55, com.example.empty_news.add.update.class);
        put(R.id.textLine56, com.example.empty_news.add.weixin.class);
        put(R.id.textLine57, com.example.empty_news.add.FileBrowserActivity.class);
        put(R.id.textLine58, com.example.empty_news.profile.set.class);
        put(R.id.textLine59, com.example.empty_news.add.DeviceInfoActivity.class);
        put(R.id.textLine60, com.example.empty_news.newfits.newfits.class);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.restart);

        // 初始化所有TextView并设置点击事件
        for (Map.Entry<Integer, Class<?>> entry : CLICK_MAP.entrySet()) {
            View view = findViewById(entry.getKey());
            if (view != null) {
                view.setOnClickListener(v -> startActivity(
                        new Intent(restart.this, entry.getValue())
                ));
            } else {
                Log.e("setActivity", "View not found for ID: " + entry.getKey());
            }
        }
    }
}