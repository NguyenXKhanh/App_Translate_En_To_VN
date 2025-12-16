package com.example.btlapi;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    ImageButton backButton;
    TextView emptyTextView;
    RecyclerView historyRecyclerView;
    HistoryAdapter historyAdapter;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        backButton = findViewById(R.id.backButton);
        emptyTextView = findViewById(R.id.emptyTextView);
        historyRecyclerView = findViewById(R.id.historyRecyclerView);

        dbHelper = new DatabaseHelper(this);

        // Lấy danh sách lịch sử từ cơ sở dữ liệu
        List<HistoryItem> historyList = new ArrayList<>();
        List<HistoryItem> dbHistory = dbHelper.getAllHistory();
        if (dbHistory != null) {
            historyList.addAll(dbHistory);
        }

        // Kiểm tra nếu danh sách rỗng
        if (historyList.isEmpty()) {
            emptyTextView.setVisibility(View.VISIBLE);
            historyRecyclerView.setVisibility(View.GONE);
        } else {
            emptyTextView.setVisibility(View.GONE);
            historyRecyclerView.setVisibility(View.VISIBLE);

            // Thiết lập RecyclerView
            historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            historyAdapter = new HistoryAdapter(this, historyList);
            historyRecyclerView.setAdapter(historyAdapter);
        }

        // Xử lý nút quay lại
        backButton.setOnClickListener(v -> finish());
    }
}