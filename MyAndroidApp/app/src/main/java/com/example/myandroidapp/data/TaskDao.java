package com.example.myandroidapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    long insert(Task task);

    @Update
    void update(Task task);

    @Query("SELECT * FROM tasks ORDER BY dueAt ASC")
    List<Task> getAll();

    @Query("SELECT * FROM tasks WHERE dueAt < :now AND completed = 0")
    List<Task> getOverdue(long now);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    Task getById(long id);
}
