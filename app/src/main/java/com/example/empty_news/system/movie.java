package com.example.empty_news.system;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class movie extends Activity {
    private VideoView videoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 创建主布局
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(android.graphics.Color.WHITE);

        // 创建视频播放区域
        videoView = new VideoView(this);
        videoView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                400
        ));
        mainLayout.addView(videoView);

        // 创建滚动视图
        ScrollView scrollView = new ScrollView(this);
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(50, 50, 50, 50);

        // 标题
        TextView title = new TextView(this);
        title.setText("短视频应用");
        title.setTextSize(24);
        title.setPadding(0, 0, 0, 50);
        contentLayout.addView(title);

        // 播放视频按钮
        Button playVideoBtn = new Button(this);
        playVideoBtn.setText("自动播放视频");
        playVideoBtn.setOnClickListener(v -> {
            // 在新线程中获取视频URL
            new Thread(() -> {
                try {
                    String videoUrl = getFirstVideoUrl();
                    runOnUiThread(() -> {
                        if (videoUrl != null) {
                            // 尝试使用HTTPS
                            String httpsUrl = videoUrl.replace("http://", "https://");
                            videoView.setVideoURI(Uri.parse(httpsUrl));
                            videoView.start();
                            Toast.makeText(this, "开始播放视频", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "无法获取视频", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "获取视频失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });
        contentLayout.addView(playVideoBtn);

        // 添加一个使用不同API的按钮
        Button playVideoBtn2 = new Button(this);
        playVideoBtn2.setText("尝试播放其他视频");
        playVideoBtn2.setOnClickListener(v -> {
            // 使用一个公开的测试视频URL
            String testVideoUrl = "https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4";
            videoView.setVideoURI(Uri.parse(testVideoUrl));
            videoView.start();
            Toast.makeText(this, "播放测试视频", Toast.LENGTH_SHORT).show();
        });
        contentLayout.addView(playVideoBtn2);

        scrollView.addView(contentLayout);
        mainLayout.addView(scrollView);

        setContentView(mainLayout);
    }

    private String getFirstVideoUrl() {
        try {
            // 使用HTTPS请求
            URL url = new URL("https://baobab.kaiyanapp.com/api/v7/index/tab/allRec");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            connection.disconnect();

            // 解析JSON数据
            JSONObject jsonObject = new JSONObject(response.toString());
            JSONArray itemList = jsonObject.getJSONArray("itemList");

            for (int i = 0; i < itemList.length(); i++) {
                JSONObject item = itemList.getJSONObject(i);
                JSONObject data = item.getJSONObject("data");

                // 检查是否为视频类型
                if ("video".equals(data.getString("type"))) {
                    JSONArray playInfoArray = data.getJSONArray("playInfo");
                    if (playInfoArray.length() > 0) {
                        JSONObject playInfo = playInfoArray.getJSONObject(0);
                        String videoUrl = playInfo.getString("url");
                        // 尝试转换为HTTPS
                        return videoUrl.replace("http://", "https://");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // 如果没有找到视频，返回null
    }
}