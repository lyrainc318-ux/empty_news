package com.example.empty_news.a;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.empty_news.R;
import com.example.empty_news.a.writer.thirteen;
import com.example.empty_news.a.writer.twelve;
import com.example.empty_news.a.writer.two;
import com.example.empty_news.more;
import com.example.empty_news.newmess.NotificationActivity;
import com.example.empty_news.notice.DailyNotificationScheduler;
import com.example.empty_news.notice.NotificationUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;

public class start extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.start);

        // 复制 assets 文件夹下的文件
        copyAssetsAboutToCopy(this);

        initNotificationSettings();
        setupClickListeners();
        checkNewNotifications();
    }

    // 复制 assets 文件夹下的文件
    private void copyAssetsAboutToCopy(Context context) {
        try {
            // 获取 copy 文件夹下的所有文件名
            String[] fileNames = context.getAssets().list("copy");
            if (fileNames != null) {
                for (String fileName : fileNames) {
                    // 源文件输入流
                    InputStream in = context.getAssets().open("copy/" + fileName);

                    // 目标文件输出流
                    File outDir = context.getFilesDir();
                    File outFile = new File(outDir, fileName);

                    // 为了避免覆盖已有文件，添加副本后缀
                    int copyCount = 1;
                    while (outFile.exists()) {
                        String baseName = fileName.substring(0, fileName.lastIndexOf("."));
                        String extension = fileName.substring(fileName.lastIndexOf("."));
                        outFile = new File(outDir, baseName + "_副本" + copyCount + extension);
                        copyCount++;
                    }

                    OutputStream out = new FileOutputStream(outFile);

                    // 复制文件
                    copyFile(in, out);

                    // 关闭流
                    in.close();
                    out.flush();
                    out.close();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void copyFile(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1024];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    // 正确的 checkNewNotifications 方法实现
    private void checkNewNotifications() {
        WeakReference<start> weakActivity = new WeakReference<>(this);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                NotificationActivity.SERVER_URL,
                null,
                response -> handleNotificationResponse(weakActivity, response),
                error -> Log.e("NetworkError", "通知检查失败: " + error.getMessage())
        );

        Volley.newRequestQueue(this).add(request);
    }

    // 正确的 handleNotificationResponse 方法
    private void handleNotificationResponse(WeakReference<start> weakActivity, JSONArray response) {
        start activity = weakActivity.get();
        if (activity == null || activity.isFinishing()) return;

        try {
            if (response.length() == 0) return;

            JSONObject latestNotification = response.getJSONObject(0);
            String serverTimestamp = latestNotification.getString("timestamp");

            SharedPreferences prefs = getSharedPreferences(
                    NotificationActivity.PREFS_NAME, MODE_PRIVATE);
            String localTimestamp = prefs.getString(NotificationActivity.LAST_VIEWED_KEY, "");

            if (!serverTimestamp.equals(localTimestamp)) {
                activity.runOnUiThread(() -> {
                    startActivity(new Intent(activity, NotificationActivity.class));
                    Toast.makeText(activity, "发现新通知！", Toast.LENGTH_SHORT).show();
                });
            }
        } catch (JSONException e) {
            Log.e("JSONError", "解析通知数据异常", e);
        }
    }

    // 其他保持不变的方法
    private void initNotificationSettings() {
        NotificationUtils.createNotificationChannel(this);
        DailyNotificationScheduler.scheduleDailyNotification(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }
    }

    private void setupClickListeners() {
        setupClickListener(R.id.textLine1, lycn.class);
        setupClickListener(R.id.textLine2, two.class);
        setupClickListener(R.id.textLine3, three.class);
        setupClickListener(R.id.textLine5, com.example.empty_news.fu.shop.class);
        setupClickListener(R.id.textLine6, six.class);
        setupClickListener(R.id.textLine7, com.example.empty_news.profile.set.class);
        setupClickListener(R.id.textLine8, link.class);
        setupClickListener(R.id.textLine9, com.example.empty_news.profile.up.class);
        setupClickListener(R.id.textLine11, com.example.empty_news.source.so.class);
        setupClickListener(R.id.textLine12, twelve.class);
        setupClickListener(R.id.textLine13, thirteen.class);
        setupClickListener(R.id.textLine14, more.class);
        setupClickListener(R.id.textLine15, com.example.empty_news.webkit.mainpage.class);
    }

    private void setupClickListener(int viewId, Class<?> targetClass) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> startActivity(new Intent(start.this, targetClass)));
        } else {
            Log.w("ClickSetup", "视图未找到: " + getResources().getResourceEntryName(viewId));
        }
    }
}