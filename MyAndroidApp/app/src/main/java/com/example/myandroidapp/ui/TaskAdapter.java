package com.example.myandroidapp.ui;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myandroidapp.R;
import com.example.myandroidapp.data.Task;

import java.text.DateFormat;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {
    private List<Task> items;
    private final OnClick onClick;
    private final OnComplete onComplete;
    private final Context ctx;

    public interface OnClick { void onClick(Task t); }
    public interface OnComplete { void onComplete(Task t); }

    public TaskAdapter(List<Task> items, OnClick onClick, OnComplete onComplete) {
        this.items = items;
        this.onClick = onClick;
        this.onComplete = onComplete;
        this.ctx = null;
    }

    public void setItems(List<Task> newItems) { items = newItems; notifyDataSetChanged(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task t = items.get(position);
        holder.title.setText(t.title);
        holder.subtitle.setText(DateFormat.getDateTimeInstance().format(t.dueAt));

        if (t.completed) holder.root.setBackgroundColor(Color.parseColor("#D3D3D3"));
        else if (t.dueAt < System.currentTimeMillis()) holder.root.setBackgroundColor(Color.parseColor("#FFCDD2"));
        else holder.root.setBackgroundColor(Color.parseColor("#C8E6C9"));

        if (t.photoPath != null) {
            Glide.with(holder.itemView.getContext()).load(Uri.parse(t.photoPath)).into(holder.thumb);
        } else holder.thumb.setImageResource(R.drawable.ic_photo_placeholder);

        holder.itemView.setOnClickListener(v -> onClick.onClick(t));
        holder.btnComplete.setOnClickListener(v -> onComplete.onComplete(t));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        View root;
        TextView title, subtitle;
        ImageView thumb;
        Button btnComplete;
        VH(View itemView) {
            super(itemView);
            root = itemView;
            title = itemView.findViewById(R.id.item_title);
            subtitle = itemView.findViewById(R.id.item_sub);
            thumb = itemView.findViewById(R.id.item_thumb);
            btnComplete = itemView.findViewById(R.id.btn_complete);
        }
    }
}
