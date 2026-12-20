package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class WorkoutHistoryAdapter extends RecyclerView.Adapter<WorkoutHistoryAdapter.ViewHolder> {

    public interface OnRecordActionListener {
        void onEdit(WorkoutRecord record);
        void onDelete(WorkoutRecord record);
    }

    private ArrayList<WorkoutRecord> records;
    private final OnRecordActionListener listener;

    public WorkoutHistoryAdapter(ArrayList<WorkoutRecord> records, OnRecordActionListener listener) {
        this.records = records;
        this.listener = listener;
    }

    public void updateData(ArrayList<WorkoutRecord> newRecords) {
        this.records = newRecords;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutRecord record = records.get(position);

        holder.exerciseText.setText(record.getExercise());
        holder.categoryBadge.setText(record.getCategory());
        holder.durationText.setText("⏱ " + record.getDuration() + " mins");
        holder.dateText.setText("📅 " + record.getDate());

        if (record.getNotes() != null && !record.getNotes().trim().isEmpty()) {
            holder.notesText.setText("Notes: " + record.getNotes());
            holder.notesText.setVisibility(View.VISIBLE);
        } else {
            holder.notesText.setVisibility(View.GONE);
        }

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(record);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records != null ? records.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView exerciseText, categoryBadge, durationText, dateText, notesText;
        Button editButton, deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            exerciseText = itemView.findViewById(R.id.recordExercise);
            categoryBadge = itemView.findViewById(R.id.recordCategoryBadge);
            durationText = itemView.findViewById(R.id.recordDuration);
            dateText = itemView.findViewById(R.id.recordDate);
            notesText = itemView.findViewById(R.id.recordNotes);
            editButton = itemView.findViewById(R.id.editRecordButton);
            deleteButton = itemView.findViewById(R.id.deleteRecordButton);
        }
    }
}
