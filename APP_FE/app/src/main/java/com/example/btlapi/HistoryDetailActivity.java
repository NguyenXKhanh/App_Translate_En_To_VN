package com.example.btlapi;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryDetailActivity extends AppCompatActivity {

    ImageButton backButton;
    TextView originalTextView, translatedTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        backButton = findViewById(R.id.backButton);
        originalTextView = findViewById(R.id.originalTextView);
        translatedTextView = findViewById(R.id.translatedTextView);

        // Lấy dữ liệu từ Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String originalText = extras.getString("originalText");
            String translatedText = extras.getString("translatedText");

            originalTextView.setText(originalText);
            translatedTextView.setText(translatedText);
        } else {
            Toast.makeText(this, "Không có dữ liệu để hiển thị", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Xử lý nút quay lại
        backButton.setOnClickListener(v -> finish());
    }
}