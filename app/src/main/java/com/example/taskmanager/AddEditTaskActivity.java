// AddEditTaskActivity.java
package com.example.taskmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditTaskActivity extends AppCompatActivity {
    private EditText etTitle, etDescription;
    private Button btnSave, btnCancel;
    private TaskDatabaseHelper dbHelper;
    private Task editingTask;
    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        dbHelper = new TaskDatabaseHelper(this);

        initViews();

        mode = getIntent().getStringExtra("mode");
        if (mode != null && mode.equals("edit")) {
            editingTask = (Task) getIntent().getSerializableExtra("task");
            if (editingTask != null) {
                setTitle("Edit Task");
                etTitle.setText(editingTask.getTitle());
                etDescription.setText(editingTask.getDescription());
            }
        } else {
            setTitle("Add New Task");
        }

        btnSave.setOnClickListener(v -> saveTask());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title cannot be empty");
            etTitle.requestFocus();
            return;
        }

        if (description.length() < 10) {
            etDescription.setError("Description must be at least 10 characters");
            etDescription.requestFocus();
            return;
        }

        if (mode != null && mode.equals("edit")) {
            // Update existing task
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            dbHelper.updateTask(editingTask);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        } else {
            // Add new task
            Task newTask = new Task(
                    title,
                    description,
                    "Pending",
                    Task.getCurrentDate()
            );
            long id = dbHelper.addTask(newTask);
            if (id > 0) {
                Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        setResult(RESULT_OK);
        finish();
    }
}