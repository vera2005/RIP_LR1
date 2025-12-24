package com.example.foreverrip.controllers;

import com.example.foreverrip.repositories.App_Task;
import com.example.foreverrip.repositories.App_User;
import com.example.foreverrip.repositories.Task_Repository;
import com.example.foreverrip.repositories.User_Repository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/tasks")
public class Task_Controller {
    private final Task_Repository task_rep;
    private final User_Repository userRepo;

    public Task_Controller(Task_Repository task_rep, User_Repository userRepo) {
        this.task_rep = task_rep;
        this.userRepo = userRepo;
        System.out.println("DEBUG: Task_Controller initialized");
    }

    // Метод для получения ID текущего пользователя
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("DEBUG: Authentication object in getCurrentUserId: " + authentication);
        
        if (authentication == null) {
            System.out.println("ERROR: Authentication is null");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        
        String username = authentication.getName();
        System.out.println("DEBUG: Username from authentication: " + username);
        
        if (username == null || username.equals("anonymousUser")) {
            System.out.println("ERROR: Username is null or anonymousUser");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        
        Optional<App_User> user = userRepo.findByLogin(username);
        if (user.isEmpty()) {
            System.out.println("ERROR: User not found in database for username: " + username);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
        }
        
        Long userId = user.get().getUser_id(); // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
        System.out.println("DEBUG: Found user ID: " + userId);
        return userId;
    }

    // 1. Получить все задачи текущего пользователя
    @GetMapping
    public List<App_Task> getAllTasks() {
        System.out.println("DEBUG: Getting all tasks for current user");
        Long currentUserId = getCurrentUserId();
        return task_rep.findByUserId(currentUserId);
    }

    // 2. Получить задачу по ID (только если принадлежит пользователю)
    @GetMapping("/{id}")
    public App_Task getTaskById(@PathVariable long id) {
        System.out.println("DEBUG: Getting task by ID: " + id);
        Long currentUserId = getCurrentUserId();
        return task_rep.findById(id)
            .filter(task -> task.getUser_id().equals(currentUserId)) // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found or access denied"));
    }

    // 3. СОЗДАТЬ новую задачу
    @PostMapping
    public ResponseEntity<App_Task> createTask(@RequestBody App_Task task) {
        System.out.println("DEBUG: Creating new task");
        System.out.println("DEBUG: Task data: " + task.getName());
        
        // Базовая валидация
        if (task.getName() == null || task.getName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task name is required");
        }
        
        // Установка user_id текущего пользователя
        Long currentUserId = getCurrentUserId();
        System.out.println("DEBUG: Setting user_id to: " + currentUserId);
        task.setUser_id(currentUserId); // ИСПРАВЛЕНО: setUser_id() вместо setUserId()
        
        // Установка дефолтных значений, если не переданы
        if (task.getStart_date() == null) { // ИСПРАВЛЕНО: getStart_date() вместо getStartDate()
            task.setStart_date(LocalDate.now()); // ИСПРАВЛЕНО: setStart_date() вместо setStartDate()
        }
        
        if (task.getStart_time() == null) { // ИСПРАВЛЕНО: getStart_time() вместо getStartTime()
            task.setStart_time(LocalTime.of(9, 0)); // ИСПРАВЛЕНО: setStart_time() вместо setStartTime()
        }
        
        if (task.getIs_done() == null) { // ИСПРАВЛЕНО: getIs_done() вместо getIsDone()
            task.setIs_done(false); // ИСПРАВЛЕНО: setIs_done() вместо setIsDone()
        }
        
        if (task.getIs_important() == null) { // ИСПРАВЛЕНО: getIs_important() вместо getIsImportant()
            task.setIs_important(false); // ИСПРАВЛЕНО: setIs_important() вместо setIsImportant()
        }
        
        // Сохраняем задачу
        App_Task savedTask = task_rep.save(task);
        System.out.println("DEBUG: Task saved with ID: " + savedTask.getTask_id()); // ИСПРАВЛЕНО: getTask_id() вместо getTaskId()
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    // 4. ОБНОВИТЬ существующую задачу (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<App_Task> updateTask(@PathVariable long id, @RequestBody App_Task taskDetails) {
        System.out.println("DEBUG: Updating task with ID: " + id);
        
        // Получаем ID текущего пользователя
        Long currentUserId = getCurrentUserId();
        
        // Находим задачу и проверяем принадлежность
        Optional<App_Task> taskOptional = task_rep.findById(id);
        if (taskOptional.isEmpty()) {
            System.out.println("ERROR: Task not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        App_Task task = taskOptional.get();
        
        // Проверяем, что задача принадлежит текущему пользователю
        if (!task.getUser_id().equals(currentUserId)) { // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
            System.out.println("ERROR: Task belongs to another user. Task user ID: " + task.getUser_id() + ", current user ID: " + currentUserId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        System.out.println("DEBUG: Task found and belongs to current user");
        
        // Обновляем поля задачи
        if (taskDetails.getName() != null) {
            task.setName(taskDetails.getName());
            System.out.println("DEBUG: Updated name to: " + taskDetails.getName());
        }
        
        if (taskDetails.getDescription() != null) {
            task.setDescription(taskDetails.getDescription());
            System.out.println("DEBUG: Updated description");
        }
        
        if (taskDetails.getStart_time() != null) { // ИСПРАВЛЕНО: getStart_time() вместо getStartTime()
            task.setStart_time(taskDetails.getStart_time()); // ИСПРАВЛЕНО: setStart_time() вместо setStartTime()
            System.out.println("DEBUG: Updated start_time to: " + taskDetails.getStart_time());
        }
        
        if (taskDetails.getEnd_time() != null) { // ИСПРАВЛЕНО: getEnd_time() вместо getEndTime()
            task.setEnd_time(taskDetails.getEnd_time()); // ИСПРАВЛЕНО: setEnd_time() вместо setEndTime()
            System.out.println("DEBUG: Updated end_time to: " + taskDetails.getEnd_time());
        }
        
        if (taskDetails.getStart_date() != null) { // ИСПРАВЛЕНО: getStart_date() вместо getStartDate()
            task.setStart_date(taskDetails.getStart_date()); // ИСПРАВЛЕНО: setStart_date() вместо setStartDate()
            System.out.println("DEBUG: Updated start_date to: " + taskDetails.getStart_date());
        }
        
        if (taskDetails.getEnd_date() != null) { // ИСПРАВЛЕНО: getEnd_date() вместо getEndDate()
            task.setEnd_date(taskDetails.getEnd_date()); // ИСПРАВЛЕНО: setEnd_date() вместо setEndDate()
            System.out.println("DEBUG: Updated end_date to: " + taskDetails.getEnd_date());
        }
        
        if (taskDetails.getIs_done() != null) { // ИСПРАВЛЕНО: getIs_done() вместо getIsDone()
            task.setIs_done(taskDetails.getIs_done()); // ИСПРАВЛЕНО: setIs_done() вместо setIsDone()
            System.out.println("DEBUG: Updated is_done to: " + taskDetails.getIs_done());
        }
        
        if (taskDetails.getIs_important() != null) { // ИСПРАВЛЕНО: getIs_important() вместо getIsImportant()
            task.setIs_important(taskDetails.getIs_important()); // ИСПРАВЛЕНО: setIs_important() вместо setIsImportant()
            System.out.println("DEBUG: Updated is_important to: " + taskDetails.getIs_important());
        }
        
        // Сохраняем обновленную задачу
        App_Task updatedTask = task_rep.save(task);
        System.out.println("DEBUG: Task updated successfully");
        
        return ResponseEntity.ok(updatedTask);
    }

    // 5. УДАЛИТЬ задачу (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable long id) {
        System.out.println("DEBUG: Deleting task with ID: " + id);
        
        // Получаем ID текущего пользователя
        Long currentUserId = getCurrentUserId();
        
        // Находим задачу и проверяем принадлежность
        Optional<App_Task> taskOptional = task_rep.findById(id);
        if (taskOptional.isEmpty()) {
            System.out.println("ERROR: Task not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        App_Task task = taskOptional.get();
        
        // Проверяем, что задача принадлежит текущему пользователю
        if (!task.getUser_id().equals(currentUserId)) { // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
            System.out.println("ERROR: Task belongs to another user. Task user ID: " + task.getUser_id() + ", current user ID: " + currentUserId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        System.out.println("DEBUG: Task found and belongs to current user, deleting...");
        
        // Удаляем задачу
        task_rep.delete(task);
        System.out.println("DEBUG: Task deleted successfully");
        
        return ResponseEntity.noContent().build();
    }

    // 6. ПЕРЕКЛЮЧИТЬ статус выполнения задачи (PATCH)
    @PatchMapping("/{id}/toggle-done")
    public ResponseEntity<App_Task> toggleTaskDone(@PathVariable long id) {
        System.out.println("DEBUG: Toggling done status for task ID: " + id);
        
        // Получаем ID текущего пользователя
        Long currentUserId = getCurrentUserId();
        
        // Находим задачу и проверяем принадлежность
        Optional<App_Task> taskOptional = task_rep.findById(id);
        if (taskOptional.isEmpty()) {
            System.out.println("ERROR: Task not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        App_Task task = taskOptional.get();
        
        // Проверяем, что задача принадлежит текущему пользователю
        if (!task.getUser_id().equals(currentUserId)) { // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
            System.out.println("ERROR: Task belongs to another user");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Переключаем статус выполнения
        boolean currentStatus = task.getIs_done() != null ? task.getIs_done() : false; // ИСПРАВЛЕНО: getIs_done() вместо getIsDone()
        task.setIs_done(!currentStatus); // ИСПРАВЛЕНО: setIs_done() вместо setIsDone()
        System.out.println("DEBUG: Toggled is_done from " + currentStatus + " to " + task.getIs_done());
        
        // Сохраняем изменения
        App_Task updatedTask = task_rep.save(task);
        System.out.println("DEBUG: Task toggled successfully");
        
        return ResponseEntity.ok(updatedTask);
    }

    // 7. ПЕРЕКЛЮЧИТЬ статус важности задачи (PATCH)
    @PatchMapping("/{id}/toggle-important")
    public ResponseEntity<App_Task> toggleTaskImportant(@PathVariable long id) {
        System.out.println("DEBUG: Toggling important status for task ID: " + id);
        
        // Получаем ID текущего пользователя
        Long currentUserId = getCurrentUserId();
        
        // Находим задачу и проверяем принадлежность
        Optional<App_Task> taskOptional = task_rep.findById(id);
        if (taskOptional.isEmpty()) {
            System.out.println("ERROR: Task not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        App_Task task = taskOptional.get();
        
        // Проверяем, что задача принадлежит текущему пользователю
        if (!task.getUser_id().equals(currentUserId)) { // ИСПРАВЛЕНО: getUser_id() вместо getUserId()
            System.out.println("ERROR: Task belongs to another user");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Переключаем статус важности
        boolean currentStatus = task.getIs_important() != null ? task.getIs_important() : false; // ИСПРАВЛЕНО: getIs_important() вместо getIsImportant()
        task.setIs_important(!currentStatus); // ИСПРАВЛЕНО: setIs_important() вместо setIsImportant()
        System.out.println("DEBUG: Toggled is_important from " + currentStatus + " to " + task.getIs_important());
        
        // Сохраняем изменения
        App_Task updatedTask = task_rep.save(task);
        System.out.println("DEBUG: Task toggled successfully");
        
        return ResponseEntity.ok(updatedTask);
    }
}