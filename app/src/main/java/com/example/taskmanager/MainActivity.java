// MainActivity.java
package com.example.taskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {
    private static final int REQUEST_ADD_TASK = 1;
    private static final int REQUEST_EDIT_TASK = 2;

    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private TaskDatabaseHelper dbHelper;
    private List<Task> taskList;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new TaskDatabaseHelper(this);

        initViews();
        loadTasks();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQUEST_ADD_TASK);
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Add empty view handling
        if (recyclerView.getAdapter() == null) {
            // Empty state will be handled in loadTasks
        }
    }

    private void loadTasks() {
        taskList = dbHelper.getAllTasks();
        if (taskAdapter == null) {
            taskAdapter = new TaskAdapter(taskList, this);
            recyclerView.setAdapter(taskAdapter);
        } else {
            taskAdapter.updateTasks(taskList);
        }

        // Show empty state if no tasks
        if (taskList.isEmpty()) {
            Toast.makeText(this, "No tasks. Tap + to add a task.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onEditTask(Task task) {
        // Only pending tasks can be edited
        if (task.getStatus().equals("Pending")) {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("task", task);
            startActivityForResult(intent, REQUEST_EDIT_TASK);
        } else {
            Toast.makeText(this, "Completed tasks cannot be edited", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDeleteTask(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    loadTasks();
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onUpdateStatus(Task task) {
        String newStatus = task.getStatus().equals("Pending") ? "Completed" : "Pending";
        dbHelper.updateTaskStatus(task.getId(), newStatus);
        loadTasks();
        Toast.makeText(this, "Task status updated to " + newStatus, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onViewTask(Task task) {
        Intent intent = new Intent(MainActivity.this, TaskDetailActivity.class);
        intent.putExtra("task", task);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadTasks();
        }
    }

    // Option 1: Implement menu with try-catch
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            getMenuInflater().inflate(R.menu.main_menu, menu);
        } catch (Exception e) {
            // Menu resource not found, create programmatically
            menu.add(Menu.NONE, Menu.FIRST, Menu.NONE, "Refresh")
                    .setIcon(android.R.drawable.ic_menu_rotate)
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            return true;
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_refresh || item.getItemId() == Menu.FIRST) {
            loadTasks();
            Toast.makeText(this, "Tasks refreshed", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}