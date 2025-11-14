package com.example.empty_news.system;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Date;

public class message extends Activity {

    private static final int REQUEST_SMS_PERMISSION = 100;
    private ListView smsListView;
    private ArrayList<SMSItem> smsList;
    private SMSListAdapter adapter;
    private LinearLayout detailLayout;
    private boolean isDetailMode = false;

    // 详情页组件
    private TextView detailAddressView;
    private TextView detailBodyView;
    private TextView detailDateView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查并请求权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_SMS},
                    REQUEST_SMS_PERMISSION);
        } else {
            // 权限已授予，加载短信
            loadSMS();
        }
    }

    private void loadSMS() {
        smsList = new ArrayList<>();
        ContentResolver contentResolver = getContentResolver();
        Uri uri = Uri.parse("content://sms/inbox"); // 读取收件箱
        String[] projection = new String[]{"_id", "address", "body", "date", "type"};
        String sortOrder = "date DESC";

        try {
            Cursor cursor = contentResolver.query(uri, projection, null, null, sortOrder);
            if (cursor != null && cursor.moveToFirst()) {
                int addressIndex = cursor.getColumnIndex("address");
                int bodyIndex = cursor.getColumnIndex("body");
                int dateIndex = cursor.getColumnIndex("date");
                int idIndex = cursor.getColumnIndex("_id");
                int typeIndex = cursor.getColumnIndex("type");

                do {
                    String id = cursor.getString(idIndex);
                    String address = cursor.getString(addressIndex);
                    String body = cursor.getString(bodyIndex);
                    long date = cursor.getLong(dateIndex);
                    int type = cursor.getInt(typeIndex);

                    String preview = body.length() > 50 ? body.substring(0, 50) + "..." : body;

                    smsList.add(new SMSItem(id, address, body, preview, date, type));
                } while (cursor.moveToNext());
                cursor.close();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "无法加载短信，权限被拒绝。", Toast.LENGTH_LONG).show();
            return;
        }

        setupUI();
    }

    private void setupUI() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(android.graphics.Color.WHITE);

        // 列表视图
        smsListView = new ListView(this);
        adapter = new SMSListAdapter(this, smsList);
        smsListView.setAdapter(adapter);

        smsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SMSItem item = smsList.get(position);
                showDetail(item); // 切换到详情模式
            }
        });

        // 详情视图容器
        detailLayout = new LinearLayout(this);
        detailLayout.setOrientation(LinearLayout.VERTICAL);
        detailLayout.setBackgroundColor(android.graphics.Color.WHITE);
        detailLayout.setVisibility(View.GONE); // 初始隐藏

        detailAddressView = new TextView(this);
        detailBodyView = new TextView(this);
        detailDateView = new TextView(this);

        detailAddressView.setPadding(16, 16, 16, 8);
        detailBodyView.setPadding(16, 8, 16, 8);
        detailDateView.setPadding(16, 8, 16, 16);

        detailLayout.addView(detailAddressView);
        detailLayout.addView(detailBodyView);
        detailLayout.addView(detailDateView);

        // 添加返回按钮到详情页
        TextView backButton = new TextView(this);
        backButton.setText("<< 返回列表");
        backButton.setPadding(16, 16, 16, 8);
        backButton.setOnClickListener(v -> showList()); // 切换回列表模式
        detailLayout.addView(backButton, 0); // 将backButton插入到索引为0的位置（顶部）

        // 将列表和详情都添加到主布局
        mainLayout.addView(smsListView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        mainLayout.addView(detailLayout, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(mainLayout);
    }

    private void showList() {
        smsListView.setVisibility(View.VISIBLE);
        detailLayout.setVisibility(View.GONE);
        isDetailMode = false;
    }

    private void showDetail(SMSItem item) {
        detailAddressView.setText("发件人: " + item.getAddress());
        detailBodyView.setText("内容: " + item.getBody());
        String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new Date(item.getDate()));
        detailDateView.setText("时间: " + dateStr);

        smsListView.setVisibility(View.GONE);
        detailLayout.setVisibility(View.VISIBLE);
        isDetailMode = true;
    }

    @Override
    public void onBackPressed() {
        if (isDetailMode) {
            // 如果当前在详情页，按返回键应返回列表页
            showList();
        } else {
            // 否则正常退出
            super.onBackPressed();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadSMS();
            } else {
                Toast.makeText(this, "需要短信权限才能查看短信。", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    // 短信数据模型
    public static class SMSItem {
        private String id;
        private String address;
        private String body;
        private String preview;
        private long date;
        private int type;

        public SMSItem(String id, String address, String body, String preview, long date, int type) {
            this.id = id;
            this.address = address;
            this.body = body;
            this.preview = preview;
            this.date = date;
            this.type = type;
        }

        public String getId() { return id; }
        public String getAddress() { return address; }
        public String getBody() { return body; }
        public String getPreview() { return preview; }
        public long getDate() { return date; }
        public int getType() { return type; }
    }

    // 自定义适配器
    public class SMSListAdapter extends ArrayAdapter<SMSItem> {
        private Context context;
        private ArrayList<SMSItem> smsItems;

        public SMSListAdapter(Context context, ArrayList<SMSItem> smsItems) {
            super(context, 0, smsItems);
            this.context = context;
            this.smsItems = smsItems;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = new LinearLayout(context);
                ((LinearLayout) convertView).setOrientation(LinearLayout.HORIZONTAL);

                TextView addressView = new TextView(context);
                addressView.setId(1);
                addressView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                addressView.setPadding(16, 16, 8, 16);

                TextView previewView = new TextView(context);
                previewView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f));
                previewView.setPadding(8, 16, 16, 16);

                ((LinearLayout) convertView).addView(addressView);
                ((LinearLayout) convertView).addView(previewView);
            }

            SMSItem currentItem = smsItems.get(position);

            TextView addressView = convertView.findViewById(1);
            TextView previewView = (TextView) ((LinearLayout) convertView).getChildAt(1);

            addressView.setText(currentItem.getAddress());
            previewView.setText(currentItem.getPreview());

            return convertView;
        }
    }
}