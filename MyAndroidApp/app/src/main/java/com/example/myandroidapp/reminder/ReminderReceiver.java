package com.example.myandroidapp.reminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.myandroidapp.R;
import com.example.myandroidapp.data.AppDatabase;

public class ReminderReceiver extends BroadcastReceiver {
    private static final String CH_ID = "todo_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra("taskId", -1);
        String title = intent.getStringExtra("title");

        createChannel(context);

        Intent tap = new Intent(context, com.example.myandroidapp.ui.TaskListActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, tap, PendingIntent.FLAG_IMMUTABLE);

        String content = "Reminder: " + (title != null ? title : "Task") ;

        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, CH_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("To-Do Reminder")
                .setContentText(content)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify((int) (taskId == -1 ? System.currentTimeMillis() : taskId), nb.build());
    }

    private void createChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CH_ID, "ToDo Reminders", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(ch);
        }
    }
}
