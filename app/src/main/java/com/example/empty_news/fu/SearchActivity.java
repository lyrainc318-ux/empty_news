package com.example.empty_news.fu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;
import com.example.empty_news.profile.book;
import com.example.empty_news.profile.future;
import com.example.empty_news.profile.me;
import com.example.empty_news.profile.settime.pay;
import com.example.empty_news.profile.qudao;
import com.example.empty_news.profile.set;
import com.example.empty_news.profile.unial;
import com.example.empty_news.profile.update;
import com.example.empty_news.profile.version;
import com.example.empty_news.video.video;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class SearchActivity extends AppCompatActivity {
    private static final int SEARCH_LOCAL = 0;
    private static final int SEARCH_WEB = 1;

    private int currentSearchMode = SEARCH_LOCAL;
    private final Map<String, Class<?>> keywordMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_bar);

        // 初始化关键词映射
        keywordMap.put("设置", set.class);
        keywordMap.put("帮助", com.example.empty_news.ai.ai_button.class);
        keywordMap.put("关于", me.class);
        keywordMap.put("疑难解答", book.class);
        keywordMap.put("论坛", com.example.empty_news.fu.club.class);
        keywordMap.put("群", com.example.empty_news.fu.group.class);
        keywordMap.put("商城", com.example.empty_news.fu.shop.class);
        keywordMap.put("工具", com.example.empty_news.kit.kit.class);
        keywordMap.put("邮件", com.example.empty_news.kit.ma.class);
        keywordMap.put("笔记本", com.example.empty_news.kit.notice.class);
        keywordMap.put("预览", future.class);
        keywordMap.put("完整", com.example.empty_news.more.class);
        keywordMap.put("服务", pay.class);
        keywordMap.put("客服", qudao.class);
        keywordMap.put("通用", unial.class);
        keywordMap.put("版本", version.class);
        keywordMap.put("视频", video.class);
        keywordMap.put("日志", update.class);

        setupSearchTypeSelector();
        setupSearchButton();
    }

    private void setupSearchTypeSelector() {
        ImageButton btnType = findViewById(R.id.ib_search_type);
        btnType.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenuInflater().inflate(R.drawable.search_mode_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.menu_local) {
                    currentSearchMode = SEARCH_LOCAL;
                    return true;
                } else if (id == R.id.menu_web) {
                    currentSearchMode = SEARCH_WEB;
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void setupSearchButton() {
        ImageButton btnConfirm = findViewById(R.id.ib_search_confirm);
        EditText etSearch = findViewById(R.id.et_search);

        btnConfirm.setOnClickListener(v -> performSearch(etSearch.getText().toString()));

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.getText().toString());
                return true;
            }
            return false;
        });
    }

    private void performSearch(String query) {
        if (query.isEmpty()) {
            Toast.makeText(this, "请输入搜索内容", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentSearchMode == SEARCH_LOCAL) {
            handleLocalSearch(query);
        } else {
            handleWebSearch(query);
        }
    }

    private void handleLocalSearch(String query) {
        for (Map.Entry<String, Class<?>> entry : keywordMap.entrySet()) {
            if (query.toLowerCase().contains(entry.getKey().toLowerCase())) {
                startActivity(new Intent(this, entry.getValue()));
                return;
            }
        }
        Toast.makeText(this, "未找到本地相关内容", Toast.LENGTH_SHORT).show();
    }

    private void handleWebSearch(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            Uri uri = Uri.parse("https://www.baidu.com/s?wd=" + encodedQuery);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }
}