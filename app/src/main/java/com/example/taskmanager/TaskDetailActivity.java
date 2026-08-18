// TaskDetailActivity.java
package com.example.taskmanager;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TaskDetailActivity extends AppCompatActivity {
    private TextView tvTitle, tvDescription, tvStatus, tvDateCreated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        initViews();

        Task task = (Task) getIntent().getSerializableExtra("task");
        if (task != null) {
            displayTaskDetails(task);
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvStatus = findViewById(R.id.tvStatus);
        tvDateCreated = findViewById(R.id.tvDateCreated);
    }

    private void displayTaskDetails(Task task) {
        tvTitle.setText(task.getTitle());
        tvDescription.setText(task.getDescription());

        if (task.getStatus().equals("Pending")) {
            tvStatus.setText("Status: ⚠️ Pending");
            tvStatus.setTextColor(getColor(android.R.color.holo_orange_dark));
        } else {
            tvStatus.setText("Status: ✅ Completed");
            tvStatus.setTextColor(getColor(android.R.color.holo_green_dark));
        }

        tvDateCreated.setText("Created: " + task.getDateCreated());
    }
}