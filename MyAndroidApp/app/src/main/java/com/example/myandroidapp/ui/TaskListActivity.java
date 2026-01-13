package com.example.myandroidapp.ui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myandroidapp.R;
import com.example.myandroidapp.data.AppDatabase;
import com.example.myandroidapp.data.Task;
import com.example.myandroidapp.data.TaskRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private TaskAdapter adapter;
    private ExecutorService exec = Executors.newSingleThreadExecutor();
    private TaskRepository repo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);
        repo = new TaskRepository(this);

        rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(new ArrayList<>(), this::onTaskClicked, this::onCompleteClicked);
        rv.setAdapter(adapter);

        Button add = findViewById(R.id.btn_add);
        add.setOnClickListener(v -> startActivity(new Intent(this, TaskEditActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        exec.execute(() -> {
            List<Task> list = AppDatabase.getInstance(this).taskDao().getAll();
            runOnUiThread(() -> adapter.setItems(list));
        });
    }

    private void onTaskClicked(Task t) {
        Intent i = new Intent(this, TaskEditActivity.class);
        i.putExtra("taskId", t.id);
        startActivity(i);
    }

    private void onCompleteClicked(Task t) {
        repo.markCompletedAndSync(t, "Completed via app", () -> {
            Toast.makeText(this, "Task marked complete and synced", Toast.LENGTH_SHORT).show();
            scheduleCancelReminder(t.id);
            loadTasks();
        });
    }

    private void scheduleCancelReminder(long taskId) {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, com.example.myandroidapp.reminder.ReminderReceiver.class);
        intent.putExtra("taskId", taskId);
        PendingIntent pi = PendingIntent.getBroadcast(this, (int) taskId, intent, PendingIntent.FLAG_IMMUTABLE);
        if (am != null) am.cancel(pi);
    }
}
