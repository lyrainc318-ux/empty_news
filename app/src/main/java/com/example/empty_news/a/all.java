package com.example.empty_news.a;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.MainActivity;
import com.example.empty_news.R;

public class all extends AppCompatActivity {

    private EditText etKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all);

        etKey = findViewById(R.id.et_key);

        etKey.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                String inputKey = etKey.getText().toString().trim();

                if (inputKey.equals("2929")) {
                    // 修改点：直接跳转到 web Activity
                    Intent intent = new Intent(all.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(all.this, "密钥错误，请重新输入", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });
    }
}