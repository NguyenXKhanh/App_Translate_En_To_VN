package com.example.btlapi;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private Context context;
    private List<HistoryItem> historyList;

    public HistoryAdapter(Context context, List<HistoryItem> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.history_item, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItem historyItem = historyList.get(position);
        holder.originalTextView.setText(historyItem.getOriginalText());
        holder.translatedTextView.setText(historyItem.getTranslatedText());

        // Xử lý sự kiện nhấn vào mục lịch sử
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HistoryDetailActivity.class);
            intent.putExtra("originalText", historyItem.getOriginalText());
            intent.putExtra("translatedText", historyItem.getTranslatedText());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView originalTextView, translatedTextView;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            originalTextView = itemView.findViewById(R.id.originalTextView);
            translatedTextView = itemView.findViewById(R.id.translatedTextView);
        }
    }
}