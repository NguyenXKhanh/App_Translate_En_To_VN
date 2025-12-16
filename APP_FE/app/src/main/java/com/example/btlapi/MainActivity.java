package com.example.btlapi;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.*;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText inputText, dictionaryInput;
    Button translateButton, historyButton, dictionarySearchButton;
    ImageButton speakButton, imageSearchButton;
    TextView outputText;
    ProgressBar progressBar;
    DatabaseHelper dbHelper;
    TextToSpeech textToSpeech;

    String apiUrl = "http://10.0.2.2:5000/translate";
    String dictionaryApiUrl = "http://10.0.2.2:5000/dictionary";

    private ActivityResultLauncher<String> pickImageLauncher;
    private static final int STORAGE_PERMISSION_CODE = 100;
    private static final int EDIT_TEXT_REQUEST_CODE = 400;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        translateButton = findViewById(R.id.translateButton);
        speakButton = findViewById(R.id.speakButton);
        imageSearchButton = findViewById(R.id.imageSearchButton);
        outputText = findViewById(R.id.outputText);
        progressBar = findViewById(R.id.progressBar);
        historyButton = findViewById(R.id.historyButton);
        dictionaryInput = findViewById(R.id.dictionaryInput);
        dictionarySearchButton = findViewById(R.id.dictionarySearchButton);

        dbHelper = new DatabaseHelper(this);

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Ngôn ngữ không được hỗ trợ");
                    Toast.makeText(MainActivity.this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show();
                } else {
                    Log.d("TTS", "TextToSpeech khởi tạo thành công");
                }
            } else {
                Log.e("TTS", "Khởi tạo TextToSpeech thất bại");
                Toast.makeText(MainActivity.this, "Không thể khởi tạo TextToSpeech", Toast.LENGTH_SHORT).show();
            }
        });

        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                    if (bitmap != null) {
                        bitmap = scaleDownBitmap(bitmap, 1000);
                        extractTextFromImage(bitmap);
                    } else {
                        Toast.makeText(this, "Không thể tải ảnh", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Log.e("ImageSearch", "Lỗi khi xử lý ảnh: " + e.getMessage());
                    Toast.makeText(MainActivity.this, "Lỗi khi xử lý ảnh: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        translateButton.setOnClickListener(v -> {
            String text = inputText.getText().toString();
            if (text.isEmpty()) {
                outputText.setText("Vui lòng nhập văn bản để dịch");
                return;
            }
            translate(text);
        });

        speakButton.setOnClickListener(v -> {
            String text = inputText.getText().toString();
            if (text.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng nhập văn bản để đọc", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!textToSpeech.isSpeaking()) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });

        imageSearchButton.setOnClickListener(v -> {
            String permissionToRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? Manifest.permission.READ_MEDIA_IMAGES
                    : Manifest.permission.READ_EXTERNAL_STORAGE;

            if (ContextCompat.checkSelfPermission(this, permissionToRequest)
                    != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permissionToRequest)) {
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Yêu cầu quyền truy cập bộ nhớ")
                            .setMessage("Ứng dụng cần quyền truy cập bộ nhớ để chọn ảnh và dịch văn bản từ ảnh. Vui lòng cấp quyền để tiếp tục.")
                            .setPositiveButton("Đồng ý", (dialog, which) -> {
                                ActivityCompat.requestPermissions(this,
                                        new String[]{permissionToRequest},
                                        STORAGE_PERMISSION_CODE);
                            })
                            .setNegativeButton("Hủy", (dialog, which) -> {
                                Toast.makeText(this, "Tính năng không khả dụng do thiếu quyền", Toast.LENGTH_SHORT).show();
                            })
                            .show();
                } else {
                    ActivityCompat.requestPermissions(this,
                            new String[]{permissionToRequest},
                            STORAGE_PERMISSION_CODE);
                }
            } else {
                pickImageLauncher.launch("image/*");
            }
        });

        historyButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        dictionarySearchButton.setOnClickListener(v -> {
            String word = dictionaryInput.getText().toString().trim();
            if (word.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng nhập từ để tra cứu", Toast.LENGTH_SHORT).show();
                return;
            }
            lookupWord(word);
        });
    }

    private Bitmap scaleDownBitmap(Bitmap source, int maxDimension) {
        int width = source.getWidth();
        int height = source.getHeight();
        float ratio = Math.min((float) maxDimension / width, (float) maxDimension / height);
        if (ratio >= 1) {
            return source;
        }
        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);
        return Bitmap.createScaledBitmap(source, newWidth, newHeight, true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImageLauncher.launch("image/*");
            } else {
                String permissionToRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ? Manifest.permission.READ_MEDIA_IMAGES
                        : Manifest.permission.READ_EXTERNAL_STORAGE;
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permissionToRequest)) {
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Quyền bị từ chối")
                            .setMessage("Bạn đã từ chối quyền truy cập bộ nhớ và chọn không hỏi lại. Vui lòng vào cài đặt ứng dụng để cấp quyền thủ công.")
                            .setPositiveButton("Đi tới cài đặt", (dialog, which) -> {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package", getPackageName(), null);
                                intent.setData(uri);
                                startActivity(intent);
                            })
                            .setNegativeButton("Hủy", (dialog, which) -> {
                                Toast.makeText(this, "Tính năng không khả dụng do thiếu quyền", Toast.LENGTH_SHORT).show();
                            })
                            .show();
                } else {
                    Toast.makeText(this, "Quyền truy cập bộ nhớ bị từ chối. Vui lòng cấp quyền để sử dụng tính năng.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_TEXT_REQUEST_CODE) {
            if (resultCode == RESULT_OK && data != null) {
                String editedText = data.getStringExtra("EDITED_TEXT");
                if (editedText != null && !editedText.isEmpty()) {
                    inputText.setText(editedText);
                    translate(editedText);
                } else {
                    Toast.makeText(this, "Không nhận được văn bản đã chỉnh sửa", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    private void extractTextFromImage(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String extractedText = visionText.getText();
                    if (extractedText.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Không tìm thấy văn bản trong ảnh", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(MainActivity.this, EditTextActivity.class);
                    intent.putExtra("EXTRACTED_TEXT", extractedText);
                    startActivityForResult(intent, EDIT_TEXT_REQUEST_CODE);
                })
                .addOnFailureListener(e -> {
                    Log.e("TextRecognition", "Lỗi khi trích xuất văn bản: " + e.getMessage());
                    Toast.makeText(MainActivity.this, "Lỗi khi trích xuất văn bản: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    void translate(String text) {
        runOnUiThread(() -> {
            progressBar.setVisibility(View.VISIBLE);
            outputText.setText("Đang dịch...");
        });

        String[] sentences = text.split("\\. ");
        List<String> translatedSentences = new ArrayList<>();

        new Thread(() -> {
            for (String sentence : sentences) {
                if (sentence.trim().isEmpty()) continue;

                int maxRetries = 3;
                int retryCount = 0;
                String translatedSentence = null;

                while (retryCount < maxRetries) {
                    BufferedReader in = null;
                    try {
                        JSONObject json = new JSONObject();
                        json.put("text", sentence);
                        Log.d("Translate", "Sending JSON: " + json.toString());

                        URL url = new URL(apiUrl);
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setRequestMethod("POST");
                        connection.setRequestProperty("Content-Type", "application/json");
                        connection.setDoOutput(true);
                        connection.setConnectTimeout(60000);
                        connection.setReadTimeout(60000);

                        OutputStream os = connection.getOutputStream();
                        os.write(json.toString().getBytes("UTF-8"));
                        os.close();

                        int responseCode = connection.getResponseCode();
                        Log.d("Translate", "Response Code: " + responseCode);

                        if (responseCode >= 200 && responseCode < 300) {
                            in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        } else {
                            in = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
                        }

                        StringBuilder response = new StringBuilder();
                        String inputLine;
                        while ((inputLine = in.readLine()) != null) {
                            response.append(inputLine);
                        }

                        String responseString = response.toString();
                        Log.d("Translate", "Response: " + responseString);

                        if (!responseString.trim().startsWith("{")) {
                            Log.e("Translate", "Phản hồi không phải JSON: " + responseString);
                            runOnUiThread(() -> {
                                outputText.setText("Lỗi: Phản hồi không phải JSON - " + responseString);
                                progressBar.setVisibility(View.GONE);
                            });
                            return;
                        }

                        JSONObject responseJson = new JSONObject(responseString);
                        if (responseJson.has("error")) {
                            String error = responseJson.getString("error");
                            runOnUiThread(() -> {
                                outputText.setText("Lỗi từ server: " + error);
                                progressBar.setVisibility(View.GONE);
                            });
                            return;
                        } else {
                            translatedSentence = responseJson.getString("translated_text");
                            translatedSentences.add(translatedSentence);
                            break;
                        }

                    } catch (java.net.SocketTimeoutException e) {
                        retryCount++;
                        Log.e("TranslateError", "Timeout lần " + retryCount + " cho câu: " + sentence);
                        if (retryCount == maxRetries) {
                            runOnUiThread(() -> {
                                outputText.setText("Lỗi: Hết thời gian chờ. Vui lòng thử lại sau.");
                                Toast.makeText(MainActivity.this, "Hết thời gian chờ. Vui lòng kiểm tra kết nối mạng.", Toast.LENGTH_LONG).show();
                                progressBar.setVisibility(View.GONE);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ie) {
                            ie.printStackTrace();
                        }
                    } catch (Exception e) {
                        retryCount++;
                        Log.e("TranslateError", "Lỗi lần " + retryCount + " cho câu: " + sentence);
                        if (retryCount == maxRetries) {
                            runOnUiThread(() -> {
                                outputText.setText("Lỗi: " + e.getMessage());
                                progressBar.setVisibility(View.GONE);
                            });
                            return;
                        }
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ie) {
                            ie.printStackTrace();
                        }
                    } finally {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (Exception e) {
                                Log.e("TranslateError", "Lỗi khi đóng stream: " + e.getMessage());
                            }
                        }
                    }
                }
            }

            String finalTranslatedText = String.join(". ", translatedSentences);
            runOnUiThread(() -> {
                Log.d("Translate", "Updating UI with: " + finalTranslatedText);
                outputText.setText(finalTranslatedText);
                progressBar.setVisibility(View.GONE);
            });

            dbHelper.addHistory(text, finalTranslatedText);
        }).start();
    }

    private void lookupWord(String word) {
        new Thread(() -> {
            BufferedReader in = null;
            try {
                JSONObject json = new JSONObject();
                json.put("word", word);

                URL url = new URL(dictionaryApiUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                OutputStream os = connection.getOutputStream();
                os.write(json.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = connection.getResponseCode();
                if (responseCode >= 200 && responseCode < 300) {
                    in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Không tìm thấy từ: " + word, Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                String responseString = response.toString();
                JSONObject jsonResponse = new JSONObject(responseString);

                if (jsonResponse.has("error")) {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, jsonResponse.optString("error"), Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                String wordResult = jsonResponse.getString("word");
                String phonetic = jsonResponse.getString("phonetic");
                JSONArray meanings = jsonResponse.getJSONArray("meanings");
                String partOfSpeech = jsonResponse.getString("partOfSpeech");

                StringBuilder meaningBuilder = new StringBuilder();
                for (int i = 0; i < meanings.length(); i++) {
                    meaningBuilder.append(meanings.getString(i)).append("\n");
                }

                String finalWord = wordResult;
                String finalPhonetic = phonetic;
                String finalMeaning = meaningBuilder.toString();
                String finalPartOfSpeech = partOfSpeech;

                runOnUiThread(() -> {
                    Intent intent = new Intent(MainActivity.this, DictionaryResultActivity.class);
                    intent.putExtra("word", finalWord);
                    intent.putExtra("phonetic", finalPhonetic);
                    intent.putExtra("meanings", finalMeaning);
                    intent.putExtra("partOfSpeech", finalPartOfSpeech);
                    startActivity(intent);
                });

            } catch (Exception e) {
                Log.e("DictionaryError", "Lỗi khi tra từ: " + e.getMessage());
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Lỗi khi tra từ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (Exception e) {
                        Log.e("DictionaryError", "Lỗi khi đóng stream: " + e.getMessage());
                    }
                }
            }
        }).start();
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