package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppUsageDao {
    @Insert
    long insert(AppUsage usage);
    
    @Query("SELECT * FROM app_usage ORDER BY timestamp DESC")
    List<AppUsage> getAllUsage();
    
    @Query("SELECT * FROM app_usage WHERE action = :action ORDER BY timestamp DESC")
    List<AppUsage> getUsageByAction(String action);
    
    @Query("SELECT * FROM app_usage WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    List<AppUsage> getUsageSince(long startTime);
    
    @Query("SELECT COUNT(*) FROM app_usage WHERE timestamp >= :startTime AND timestamp <= :endTime")
    int getUsageCountBetween(long startTime, long endTime);
    
    @Query("DELETE FROM app_usage")
    void deleteAll();
} 