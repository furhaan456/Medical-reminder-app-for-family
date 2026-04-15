package com.example.medicinereminder;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;

import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.medicinereminder.api.ApiClient;
import com.example.medicinereminder.api.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MedicineAdapter — Mendi redesign (MongoDB backend).
 *
 * TAKE  button → DELETE /api/medicines/{id}  (marks as done for this session)
 * LONG-PRESS   → DELETE /api/medicines/{id} with confirmation dialog
 *
 * The adapter receives SessionManager so it can authenticate API calls.
 */
public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private final Context context;
    private List<Medicine> medicineList;
    private final SessionManager sessionManager;

    public interface OnDataChangedListener {
        void onDataChanged();
    }
    private OnDataChangedListener dataChangedListener;

    public MedicineAdapter(Context context, List<Medicine> medicineList, SessionManager sessionManager) {
        this.context        = context;
        this.medicineList   = medicineList;
        this.sessionManager = sessionManager;
    }

    public void setOnDataChangedListener(OnDataChangedListener listener) {
        this.dataChangedListener = listener;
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
        holder.textTime.setText(medicine.getTime() != null ? medicine.getTime() : "--:--");
        holder.textDosage.setText(
                (medicine.getDosage() != null && !medicine.getDosage().isEmpty())
                        ? medicine.getDosage() : "No dosage info");

        // Show "Daily" badge for repeat daily medicines
        if (holder.badgeDaily != null)
            holder.badgeDaily.setVisibility(medicine.isRepeatDaily() ? View.VISIBLE : View.GONE);

        // TAKE button — call DELETE API (marks as taken/deleted for today)
        holder.btnMarkTaken.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_ID || pos < 0) return;
            deleteFromApi(medicine, pos, false);
        });

        // Click — Open Edit Screen
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditMedicineActivity.class);
            intent.putExtra("medicine_id",   medicine.getId());
            intent.putExtra("medicine_name", medicine.getName());
            intent.putExtra("dosage",        medicine.getDosage());
            intent.putExtra("time",          medicine.getTime());
            intent.putExtra("repeat_daily",  medicine.isRepeatDaily());
            intent.putExtra("image_url",     medicine.getImageUrl());
            context.startActivity(intent);
        });

        // Long-press — Options Menu
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos < 0) return false;

            String[] options = {"Edit", "Delete"};
            new AlertDialog.Builder(context)
                    .setTitle("Options for " + medicine.getName())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // Edit
                            holder.itemView.performClick();
                        } else {
                            // Delete
                            new AlertDialog.Builder(context)
                                    .setTitle("Delete Medicine")
                                    .setMessage("Permanently delete \"" + medicine.getName() + "\"?")
                                    .setPositiveButton("Delete", (d, w) -> deleteFromApi(medicine, pos, true))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }
                    })
                    .show();
            return true;
        });
    }


    // ── Delete via API ────────────────────────────────────────────────────────

    private void deleteFromApi(Medicine medicine, int position, boolean notifyListener) {
        String id = medicine.getId();
        if (id == null || id.isEmpty()) {
            // Fallback: just remove from local list
            removeItem(position, notifyListener);
            return;
        }

        ApiService api = ApiClient.getClient(sessionManager, context).create(ApiService.class);

        api.deleteMedicine(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                // Regardless of success (record might already be gone), we clean up locally
                // ✅ 1. Cancel the alarm and dismiss notification
                ReminderReceiver.cancelAlarm(context, id);
                ReminderReceiver.cancelNotification(context, id);

                // ✅ 2. Increment "Taken" count for the graph (only if this was 'Mark Taken')
                if (!notifyListener) { // notifyListener = false means it came from Mark Taken btn
                    sessionManager.incrementTakenCount(medicine.getDate());
                }


                // Remove from list
                if (position >= 0 && position < medicineList.size()) {
                    medicineList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, medicineList.size());
                }

                if (dataChangedListener != null) {
                    dataChangedListener.onDataChanged();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                // On network failure, remove locally so UI doesn't freeze
                removeItem(position, notifyListener);
            }
        });
    }

    private void removeItem(int position, boolean notifyListener) {
        if (position >= 0 && position < medicineList.size()) {
            medicineList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, medicineList.size());
        }
        if (notifyListener && dataChangedListener != null)
            dataChangedListener.onDataChanged();
    }

    @Override
    public int getItemCount() { return medicineList.size(); }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    public static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textTime, textDosage, badgeDaily;
        Button btnMarkTaken;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            textName    = itemView.findViewById(R.id.text_medicine_name);
            textTime    = itemView.findViewById(R.id.text_medicine_time);
            textDosage  = itemView.findViewById(R.id.text_medicine_dosage);
            badgeDaily  = itemView.findViewById(R.id.badge_daily);
            btnMarkTaken = itemView.findViewById(R.id.btn_mark_taken);
        }
    }
}
