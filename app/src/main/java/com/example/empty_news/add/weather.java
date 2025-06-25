package com.example.empty_news.add;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.Nullable;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class weather extends Activity {

    private LinearLayout layout;
    private TextView weatherText;
    private ProgressBar loadingBar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFFFFFFFF); // 白色背景

        weatherText = new TextView(this);
        weatherText.setTextSize(18);
        weatherText.setText("正在获取天气信息...");

        loadingBar = new ProgressBar(this);
        loadingBar.setVisibility(View.VISIBLE);

        layout.addView(weatherText, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        ));
        layout.addView(loadingBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.0f
        ));

        setContentView(layout);

        fetchWeatherData();
    }

    private void fetchWeatherData() {
        new Thread(() -> {
            try {
                // 使用HTTPS的天气API
                URL url = new URL("https://wttr.in/?format=j1");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONObject currentCondition = jsonResponse.getJSONArray("current_condition").getJSONObject(0);
                String temperature = currentCondition.getString("temp_C") + "°C";
                String description = currentCondition.getString("weatherDesc").split(",")[0];
                String location = jsonResponse.getJSONArray("nearest_area").getJSONObject(0).getString("areaName");

                String weatherInfo = location + "\n温度: " + temperature + "\n天气: " + description;

                new Handler(Looper.getMainLooper()).post(() -> {
                    weatherText.setText(weatherInfo);
                    loadingBar.setVisibility(View.GONE);
                });

            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    weatherText.setText("获取天气信息失败: " + e.getMessage());
                    loadingBar.setVisibility(View.GONE);
                });
            }
        }).start();
    }
}