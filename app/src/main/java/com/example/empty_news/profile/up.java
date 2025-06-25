package com.example.empty_news.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;
import com.example.empty_news.newerror;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class up extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.up);

        String url = "http://43.140.246.235:10000/1.apk";
        checkUrlAvailability(url);
    }

    private void checkUrlAvailability(String urlString) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            boolean isReachable = false;
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("HEAD");
                connection.setConnectTimeout(5000); // 5秒连接超时
                connection.setReadTimeout(5000);    // 5秒读取超时
                int responseCode = connection.getResponseCode();
                isReachable = (responseCode == HttpURLConnection.HTTP_OK);
            } catch (IOException e) {
                e.printStackTrace();
            }

            boolean finalIsReachable = isReachable;
            runOnUiThread(() -> handleCheckResult(finalIsReachable));
        });
    }

    private void handleCheckResult(boolean isReachable) {
        if (isReachable) {
            // 网页可访问，执行原跳转
            String url = "http://43.140.246.235:10000/1.apk";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } else {
            // 网页不可访问，跳转错误页面
            Intent errorIntent = new Intent(this, newerror.class);
            startActivity(errorIntent);
        }
        finish(); // 无论成功与否都关闭当前Activity
    }
}