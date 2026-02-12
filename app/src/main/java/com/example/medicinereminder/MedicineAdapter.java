package com.example.medicinereminder;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private Context context;
    private List<Medicine> medicineList;
    private DatabaseHelper db;

    public MedicineAdapter(Context context, List<Medicine> medicineList) {
        this.context = context;
        this.medicineList = medicineList;
        this.db = new DatabaseHelper(context);
    }

    public void updateList(List<Medicine> newList) {
        this.medicineList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_medicine, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        
        holder.textName.setText(medicine.getName());
        holder.textTime.setText(String.format(Locale.getDefault(), "%02d:%02d", medicine.getHour(), medicine.getMinute()));
        holder.textDosage.setText(medicine.getDosage() != null && !medicine.getDosage().isEmpty() ? medicine.getDosage() : "No dosage info");

        if (medicine.isTakenToday()) {
            holder.btnMarkTaken.setText(R.string.taken);
            holder.btnMarkTaken.setEnabled(false);
            holder.btnMarkTaken.setBackgroundResource(R.drawable.bg_card_rounded); // Use a gray/white background
            holder.btnMarkTaken.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GRAY));
        } else {
            holder.btnMarkTaken.setText("Take");
            holder.btnMarkTaken.setEnabled(true);
            holder.btnMarkTaken.setBackgroundResource(R.drawable.bg_button_rounded);
            holder.btnMarkTaken.setBackgroundTintList(null); // Clear tint to use drawable color
            
            holder.btnMarkTaken.setOnClickListener(v -> {
                db.markTaken(medicine.getId());
                medicine.setTakenToday(true);
                notifyItemChanged(position);
            });
        }
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    public static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textTime, textDosage;
        Button btnMarkTaken;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text_medicine_name);
            textTime = itemView.findViewById(R.id.text_medicine_time);
            textDosage = itemView.findViewById(R.id.text_medicine_dosage);
            btnMarkTaken = itemView.findViewById(R.id.btn_mark_taken);
        }
    }
}
