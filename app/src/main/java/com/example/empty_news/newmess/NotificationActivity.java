package com.example.empty_news.newmess;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.empty_news.R;
import com.example.empty_news.main.NotificationsAdapter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    public static final String SERVER_URL = "http://43.140.246.235:6677/api/notifications";
    public static final String PREFS_NAME = "notification_prefs";
    public static final String LAST_VIEWED_KEY = "last_viewed";

    private RecyclerView recyclerView;
    private NotificationsAdapter adapter;
    private List<Notification> notificationList = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        // 初始化视图
        recyclerView = findViewById(R.id.notificationRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationsAdapter(notificationList);
        recyclerView.setAdapter(adapter);

        // 设置刷新按钮
        findViewById(R.id.refreshButton).setOnClickListener(v -> refreshData());

        // 首次加载
        refreshData();
    }

    private void refreshData() {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, SERVER_URL, null,
                response -> {
                    notificationList.clear();
                    String latestTimestamp = "";
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            Notification notification = new Notification(
                                    obj.getString("title"),
                                    obj.getString("content"),
                                    obj.getString("timestamp")
                            );
                            notificationList.add(notification);

                            // 记录最新时间戳
                            if (i == 0) {
                                latestTimestamp = obj.getString("timestamp");
                            }
                        }

                        // 保存最新通知时间戳
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit().putString(LAST_VIEWED_KEY, latestTimestamp).apply();

                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "刷新失败", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }
}