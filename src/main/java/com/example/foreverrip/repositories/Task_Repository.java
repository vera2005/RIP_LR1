package com.example.foreverrip.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface Task_Repository extends JpaRepository<App_Task, Long> {
    @Query("SELECT t FROM App_Task t WHERE t.user_id = :userId ORDER BY t.start_date DESC, t.start_time ASC")
    List<App_Task> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT t FROM App_Task t WHERE t.user_id = :userId AND t.is_done = :isDone ORDER BY t.start_date DESC, t.start_time ASC")
    List<App_Task> findByUserIdAndIsDone(@Param("userId") Long userId, @Param("isDone") Boolean isDone);
    
    @Query("SELECT t FROM App_Task t WHERE t.user_id = :userId AND t.is_important = :isImportant ORDER BY t.start_date DESC, t.start_time ASC")
    List<App_Task> findByUserIdAndIsImportant(@Param("userId") Long userId, @Param("isImportant") Boolean isImportant);
    
    // УДАЛИТЕ ЭТУ СТРОКУ - она вызывает проблемы:
    // Optional<App_Task> findByTaskIdAndUserId(Long taskId, Long userId);
    
    @Query("SELECT COUNT(t) FROM App_Task t WHERE t.user_id = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM App_Task t WHERE t.user_id = :userId AND t.is_done = true")
    Long countCompletedTasksByUserId(@Param("userId") Long userId);
}