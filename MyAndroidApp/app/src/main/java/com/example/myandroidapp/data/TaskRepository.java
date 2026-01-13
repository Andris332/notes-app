package com.example.myandroidapp.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class TaskRepository {
    private final TaskDao dao;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final OkHttpClient http = new OkHttpClient();
    private final Gson gson = new Gson();
    private final Context context;

    public TaskRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dao = AppDatabase.getInstance(context).taskDao();
    }

    public void insert(Task t, Runnable onDone) {
        exec.execute(() -> {
            dao.insert(t);
            if (onDone != null) new Handler(Looper.getMainLooper()).post(onDone);
        });
    }

    public void update(Task t, Runnable onDone) {
        exec.execute(() -> {
            dao.update(t);
            if (onDone != null) new Handler(Looper.getMainLooper()).post(onDone);
        });
    }

    public void markCompletedAndSync(Task t, String userNotes, Runnable onDone) {
        t.completed = true;
        long completedAt = System.currentTimeMillis();
        exec.execute(() -> {
            dao.update(t);

            // Build POST body
            String json = gson.toJson(new Object() {
                public long taskId = t.id;
                public String completedAtStr = String.valueOf(completedAt);
                public String userNotesField = userNotes;
            });

            RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
            Request req = new Request.Builder().url("https://httpbin.org/post").post(body).build();
            try (Response resp = http.newCall(req).execute()) {
                String respBody = resp.body() != null ? resp.body().string() : "";
                // mark synced true
                t.synced = true;
                dao.update(t);
                String finalResp = respBody;
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(context, "Server response received", Toast.LENGTH_SHORT).show();
                    // Show raw response in toast (short) and call onDone
                    if (onDone != null) onDone.run();
                });
            } catch (IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, "Sync failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
