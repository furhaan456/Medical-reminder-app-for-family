package com.example.medicinereminder;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * DateAdapter — Horizontal date strip adapter for the 7-day selector.
 * Highlights the currently selected day in blue.
 */
public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateViewHolder> {

    public interface OnDateClickListener {
        void onDateClick(int position);
    }

    private Context context;
    private List<String> dayLetters;   // ["M","T","W","T","F","S","S"]
    private List<Integer> dateNumbers; // [1,2,3,4,5,6,7]
    private int selectedPosition;
    private OnDateClickListener listener;

    public DateAdapter(Context context, List<String> dayLetters,
                       List<Integer> dateNumbers, int selectedPosition,
                       OnDateClickListener listener) {
        this.context = context;
        this.dayLetters = dayLetters;
        this.dateNumbers = dateNumbers;
        this.selectedPosition = selectedPosition;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_date, parent, false);
        return new DateViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DateViewHolder holder, int position) {
        holder.tvDayLetter.setText(dayLetters.get(position));
        holder.tvDateNumber.setText(String.valueOf(dateNumbers.get(position)));

        boolean isSelected = (position == selectedPosition);

        if (isSelected) {
            // Blue circle with white text
            holder.tvDateNumber.setBackground(
                    context.getResources().getDrawable(R.drawable.bg_date_selected, context.getTheme()));
            holder.tvDateNumber.setTextColor(Color.WHITE);
        } else {
            // No background, dark text
            holder.tvDateNumber.setBackground(null);
            holder.tvDateNumber.setTextColor(
                    context.getResources().getColor(R.color.text_dark, context.getTheme()));
        }

        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            if (listener != null) listener.onDateClick(selectedPosition);
        });
    }

    @Override
    public int getItemCount() {
        return dayLetters.size();
    }

    public static class DateViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayLetter, tvDateNumber;

        public DateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayLetter = itemView.findViewById(R.id.tv_day_letter);
            tvDateNumber = itemView.findViewById(R.id.tv_date_number);
        }
    }
}
