package com.example.btlapi;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DictionaryResultActivity extends AppCompatActivity {

    TextView wordTextView, phoneticTextView, meaningTextView, partOfSpeechTextView;
    ImageButton speakWordButton;
    Button backButton;
    TextToSpeech textToSpeech;
    String word;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dictionary_result);

        wordTextView = findViewById(R.id.wordTextView);
        phoneticTextView = findViewById(R.id.phoneticTextView);
        meaningTextView = findViewById(R.id.meaningTextView);
        partOfSpeechTextView = findViewById(R.id.partOfSpeechTextView);
        speakWordButton = findViewById(R.id.speakWordButton);
        backButton = findViewById(R.id.backButton);

        // Khởi tạo TextToSpeech
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Ngôn ngữ không được hỗ trợ");
                    Toast.makeText(DictionaryResultActivity.this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show();
                } else {
                    Log.d("TTS", "TextToSpeech khởi tạo thành công");
                }
            } else {
                Log.e("TTS", "Khởi tạo TextToSpeech thất bại");
                Toast.makeText(DictionaryResultActivity.this, "Không thể khởi tạo TextToSpeech", Toast.LENGTH_SHORT).show();
            }
        });

        // Lấy dữ liệu từ Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            word = extras.getString("word");
            String phonetic = extras.getString("phonetic");
            String meanings = extras.getString("meanings");
            String partOfSpeech = extras.getString("partOfSpeech");

            wordTextView.setText("Từ: " + word);
            phoneticTextView.setText("Phát âm: " + phonetic);
            meaningTextView.setText("Ý nghĩa: \n" + meanings);
            partOfSpeechTextView.setText("Loại từ: " + partOfSpeech);
        } else {
            Toast.makeText(this, "Không có dữ liệu để hiển thị", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Xử lý nút phát âm
        speakWordButton.setOnClickListener(v -> {
            if (word != null && !word.isEmpty()) {
                if (!textToSpeech.isSpeaking()) {
                    textToSpeech.speak(word, TextToSpeech.QUEUE_FLUSH, null, null);
                }
            } else {
                Toast.makeText(DictionaryResultActivity.this, "Không có từ để phát âm", Toast.LENGTH_SHORT).show();
            }
        });

        // Xử lý nút quay lại
        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }
}