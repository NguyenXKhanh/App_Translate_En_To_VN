package com.example.btlapi;

public class HistoryItem {
    private String originalText;
    private String translatedText;

    public HistoryItem(String originalText, String translatedText) {
        this.originalText = originalText;
        this.translatedText = translatedText;
    }

    public String getOriginalText() {
        return originalText;
    }

    public String getTranslatedText() {
        return translatedText;
    }
}