package com.example.myandroidapp.ui;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myandroidapp.R;
import com.example.myandroidapp.data.AppDatabase;
import com.example.myandroidapp.data.Task;
import com.example.myandroidapp.data.TaskRepository;

import java.util.Calendar;
import java.text.DateFormat;

public class TaskEditActivity extends AppCompatActivity {
    private EditText titleEt, detailsEt;
    private TextView dueTv;
    private ImageView photoIv;
    private Button btnSave, btnPick;
    private long dueAt = System.currentTimeMillis() + 24*3600*1000;
    private Uri photoUri;
    private TaskRepository repo;
    private Task editing;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_edit);
        repo = new TaskRepository(this);

        titleEt = findViewById(R.id.et_title);
        detailsEt = findViewById(R.id.et_details);
        dueTv = findViewById(R.id.tv_due);
        photoIv = findViewById(R.id.iv_photo);
        btnSave = findViewById(R.id.btn_save);
        btnPick = findViewById(R.id.btn_pick);

        btnPick.setOnClickListener(v -> pickPhoto());
        dueTv.setOnClickListener(v -> pickDate());

        long taskId = getIntent().getLongExtra("taskId", -1);
        if (taskId != -1) {
            new Thread(() -> {
                editing = AppDatabase.getInstance(this).taskDao().getById(taskId);
                runOnUiThread(() -> {
                    if (editing != null) {
                        titleEt.setText(editing.title);
                        detailsEt.setText(editing.details);
                        dueAt = editing.dueAt;
                        dueTv.setText(DateFormat.getDateTimeInstance().format(dueAt));
                        if (editing.photoPath != null) photoIv.setImageURI(Uri.parse(editing.photoPath));
                    }
                });
            }).start();
        } else dueTv.setText(DateFormat.getDateTimeInstance().format(dueAt));

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void pickPhoto() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*");
        startActivityForResult(i, 42);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 42 && data != null && data.getData() != null) {
            photoUri = data.getData();
            photoIv.setImageURI(photoUri);
        }
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dueAt);
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar sel = Calendar.getInstance();
            sel.set(year, month, dayOfMonth, 9, 0);
            dueAt = sel.getTimeInMillis();
            dueTv.setText(DateFormat.getDateTimeInstance().format(dueAt));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String title = titleEt.getText().toString().trim();
        String details = detailsEt.getText().toString().trim();
        if (title.isEmpty()) { titleEt.setError("Required"); return; }

        if (editing != null) {
            editing.title = title; editing.details = details; editing.dueAt = dueAt;
            if (photoUri != null) editing.photoPath = photoUri.toString();
            repo.update(editing, () -> {
                scheduleReminder(editing);
                finish();
            });
        } else {
            Task t = new Task(title, details, dueAt);
            if (photoUri != null) t.photoPath = photoUri.toString();
            repo.insert(t, () -> {
                scheduleReminder(t);
                finish();
            });
        }
    }

    private void scheduleReminder(Task t) {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, com.example.myandroidapp.reminder.ReminderReceiver.class);
        intent.putExtra("taskId", t.id);
        intent.putExtra("title", t.title);
        PendingIntent pi = PendingIntent.getBroadcast(this, (int) t.id, intent, PendingIntent.FLAG_IMMUTABLE);
        if (am != null) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.dueAt, pi);
    }
}
