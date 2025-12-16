package com.example.btlapi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditTextActivity extends AppCompatActivity {

    private EditText editText;
    private Button saveButton, cancelButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_text);

        editText = findViewById(R.id.editText);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);

        // Nhận văn bản trích xuất từ MainActivity
        String extractedText = getIntent().getStringExtra("EXTRACTED_TEXT");
        if (extractedText != null) {
            editText.setText(extractedText);
        } else {
            Toast.makeText(this, "Không nhận được văn bản để chỉnh sửa", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Sự kiện nhấn nút "Lưu" (dịch văn bản)
        saveButton.setOnClickListener(v -> {
            String editedText = editText.getText().toString();
            if (editedText.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập văn bản", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent resultIntent = new Intent();
            resultIntent.putExtra("EDITED_TEXT", editedText);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        // Sự kiện nhấn nút "Hủy"
        cancelButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}