// TaskAdapter.java
package com.example.taskmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<Task> tasks;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEditTask(Task task);
        void onDeleteTask(Task task);
        void onUpdateStatus(Task task);
        void onViewTask(Task task);
    }

    public TaskAdapter(List<Task> tasks, OnTaskActionListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription().length() > 50 ?
                task.getDescription().substring(0, 50) + "..." : task.getDescription());
        holder.tvDate.setText(task.getDateCreated());

        // Set status indicator
        if (task.getStatus().equals("Pending")) {
            holder.tvStatus.setText("🟡 Pending");
            holder.tvStatus.setBackgroundColor(0xFFFFF3E0);
            holder.btnEdit.setEnabled(true);
            holder.btnStatus.setText("Mark Complete");
        } else {
            holder.tvStatus.setText("✅ Completed");
            holder.tvStatus.setBackgroundColor(0xFFE8F5E9);
            holder.btnEdit.setEnabled(false);
            holder.btnStatus.setText("Reopen");
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditTask(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteTask(task));
        holder.btnStatus.setOnClickListener(v -> listener.onUpdateStatus(task));
        holder.itemView.setOnClickListener(v -> listener.onViewTask(task));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvStatus, tvDate;
        Button btnEdit, btnDelete, btnStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnStatus = itemView.findViewById(R.id.btnStatus);
        }
    }
}