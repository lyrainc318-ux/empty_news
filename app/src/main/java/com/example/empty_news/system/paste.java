package com.example.empty_news.system;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class paste extends Activity {

    private ClipboardManager clipboardManager;
    private ListView listView;
    private ClipboardAdapter adapter;
    private List<String> clipboardHistory;
    private Handler handler;
    private Runnable clipboardCheckRunnable;
    private static final int MAX_HISTORY_SIZE = 100; // 限制历史记录数量，避免内存溢出

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 初始化主布局
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.WHITE);
        setContentView(mainLayout);

        // 初始化数据结构
        clipboardHistory = new ArrayList<>();
        clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        handler = new Handler();

        // 创建ListView
        listView = new ListView(this);

        // 创建适配器
        adapter = new ClipboardAdapter(this, clipboardHistory);
        listView.setAdapter(adapter);

        // 添加ListView到主布局
        mainLayout.addView(listView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // 定义检查剪贴板的Runnable
        clipboardCheckRunnable = new Runnable() {
            @Override
            public void run() {
                checkClipboard();
                // 每隔1秒检查一次剪贴板
                handler.postDelayed(this, 1000);
            }
        };

        // 启动检查
        handler.post(clipboardCheckRunnable);
    }

    private void checkClipboard() {
        if (clipboardManager.hasPrimaryClip()) {
            ClipData clipData = clipboardManager.getPrimaryClip();
            if (clipData != null && clipData.getItemCount() > 0) {
                ClipData.Item item = clipData.getItemAt(0);
                CharSequence text = item.getText();
                if (text != null) {
                    String clipboardText = text.toString();

                    // 检查是否与上一条记录相同，避免重复添加
                    if (clipboardHistory.isEmpty() || !clipboardHistory.get(0).equals(clipboardText)) {
                        // 添加到历史记录的开头
                        clipboardHistory.add(0, clipboardText);

                        // 限制历史记录大小
                        if (clipboardHistory.size() > MAX_HISTORY_SIZE) {
                            clipboardHistory.remove(clipboardHistory.size() - 1);
                        }

                        // 通知适配器数据已更改
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 停止检查剪贴板，避免内存泄漏
        if (handler != null && clipboardCheckRunnable != null) {
            handler.removeCallbacks(clipboardCheckRunnable);
        }
    }

    // 自定义适配器
    private class ClipboardAdapter extends ArrayAdapter<String> {
        private Context context;
        private List<String> items;

        public ClipboardAdapter(Context context, List<String> items) {
            super(context, android.R.layout.simple_list_item_1, items);
            this.context = context;
            this.items = items;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            LinearLayout itemLayout;
            if (convertView == null) {
                itemLayout = new LinearLayout(context);
                itemLayout.setOrientation(LinearLayout.HORIZONTAL);

                // 创建文本视图
                final android.widget.TextView textView = new android.widget.TextView(context);
                textView.setId(android.R.id.text1);
                textView.setTextColor(Color.BLACK);
                textView.setTextSize(16);
                textView.setPadding(32, 32, 32, 32); // 设置内边距

                itemLayout.addView(textView);
            } else {
                itemLayout = (LinearLayout) convertView;
            }

            // 获取当前项的文本视图
            android.widget.TextView textView = (android.widget.TextView) itemLayout.findViewById(android.R.id.text1);
            String itemText = items.get(position);
            textView.setText(itemText);

            // 设置双击事件
            itemLayout.setOnTouchListener(new DoubleClickListener(new DoubleClickListener.DoubleClickCallback() {
                @Override
                public void onDoubleClick() {
                    String textToCopy = items.get(position);
                    copyToClipboard(textToCopy);
                }
            }));

            return itemLayout;
        }

        private void copyToClipboard(String text) {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Copied Text", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, "Text copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    // 双击检测器
    private static class DoubleClickListener implements View.OnTouchListener {
        private final DoubleClickCallback callback;
        private static final long DOUBLE_CLICK_TIME_DELTA = 300; // 双击时间间隔阈值（毫秒）
        private long lastClickTime = 0;

        public interface DoubleClickCallback {
            void onDoubleClick();
        }

        public DoubleClickListener(DoubleClickCallback callback) {
            this.callback = callback;
        }

        @Override
        public boolean onTouch(View v, android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                long clickTime = System.currentTimeMillis();

                if (clickTime - lastClickTime < DOUBLE_CLICK_TIME_DELTA) {
                    // 检测到双击
                    if (callback != null) {
                        callback.onDoubleClick();
                    }
                    lastClickTime = 0; // 重置，防止三击被算作一次双击
                    return true;
                } else {
                    lastClickTime = clickTime;
                }
            }
            return false;
        }
    }
}