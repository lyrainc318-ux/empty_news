package com.example.empty_news.html;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.empty_news.R;

public class FileBrowserActivity extends AppCompatActivity {

    private static final String[] LIST_ITEMS = {"System", "Import"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_browser);

        ListView listView = findViewById(R.id.list_view);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, LIST_ITEMS);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String clickedItem = LIST_ITEMS[position];

                if ("System".equals(clickedItem)) {
                    Intent intent = new Intent(FileBrowserActivity.this, com.example.empty_news.desktop.dwm.class);
                    startActivity(intent);
                } else if ("Import".equals(clickedItem)) {
                    Intent intent = new Intent(FileBrowserActivity.this, com.example.empty_news.add.FileBrowserActivity.class);
                    startActivity(intent);
                }
            }
        });
    }
}