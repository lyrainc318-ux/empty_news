package com.example.empty_news.add;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class xunbao extends Activity {
    private LinearLayout container;
    private List<String> hotSearchList = new ArrayList<>();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        container = new LinearLayout(this);
        container.setBackgroundColor(Color.WHITE);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(40, 60, 40, 60);

        TextView title = new TextView(this);
        title.setText("实时新闻");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);
        container.addView(title);

        loadHotSearchData();
        setContentView(container);
    }

    private void loadHotSearchData() {
        new Thread(() -> {
            try {
                // 使用免费的新闻API - NewsAPI的top-headlines endpoint
                // 这里使用公共测试API key，实际项目中请申请自己的key
                URL url = new URL("https://newsapi.org/v2/top-headlines?country=cn&apiKey=YOUR_API_KEY");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                // 设置请求头
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray articlesArray = jsonResponse.getJSONArray("articles");

                    List<String> tempList = new ArrayList<>();
                    for (int i = 0; i < Math.min(articlesArray.length(), 20); i++) {
                        JSONObject article = articlesArray.getJSONObject(i);
                        String title = article.getString("title");
                        // 移除标题中的来源信息
                        if (title.contains(" - ")) {
                            title = title.substring(0, title.indexOf(" - "));
                        }
                        tempList.add((i + 1) + ". " + title);
                    }

                    final List<String> finalList = tempList;
                    mainHandler.post(() -> updateUI(finalList));
                } else {
                    // 如果上面的API不可用，可以尝试备用API
                    tryAlternativeAPI();
                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    Toast.makeText(this, "数据加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void tryAlternativeAPI() {
        // 尝试使用另一个免费API - 中国新闻
        new Thread(() -> {
            try {
                URL url = new URL("https://api.1528168280.xyz/api/ChinaNews");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray dataArray = jsonResponse.getJSONArray("data");

                    List<String> tempList = new ArrayList<>();
                    for (int i = 0; i < Math.min(dataArray.length(), 20); i++) {
                        JSONObject item = dataArray.getJSONObject(i);
                        String title = item.getString("title");
                        tempList.add((i + 1) + ". " + title);
                    }

                    final List<String> finalList = tempList;
                    mainHandler.post(() -> updateUI(finalList));
                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    Toast.makeText(this, "备用数据源加载失败", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateUI(List<String> data) {
        container.removeAllViews();

        TextView title = new TextView(this);
        title.setText("实时新闻");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);
        container.addView(title);

        if (data.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("暂无新闻数据");
            emptyView.setTextSize(18);
            emptyView.setTextColor(Color.GRAY);
            emptyView.setGravity(Gravity.CENTER);
            emptyView.setPadding(20, 40, 20, 40);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            emptyView.setLayoutParams(params);

            container.addView(emptyView);
            return;
        }

        for (String item : data) {
            TextView tv = new TextView(this);
            tv.setText(item);
            tv.setTextSize(16);
            tv.setTextColor(Color.BLACK);
            tv.setPadding(20, 30, 20, 30);
            tv.setBackgroundColor(Color.parseColor("#F5F5F5"));
            tv.setMaxLines(3);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 20);
            tv.setLayoutParams(params);

            container.addView(tv);
        }
    }
}