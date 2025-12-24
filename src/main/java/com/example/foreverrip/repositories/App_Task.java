package com.example.foreverrip.repositories;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.time.LocalDate;

@Entity
@Table(name = "app_task")
public class App_Task {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long task_id;

    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "start_time")
    private LocalTime start_time;
    
    @Column(name = "end_time")
    private LocalTime end_time;
    
    @Column(name = "start_date")
    private LocalDate start_date;
    
    @Column(name = "end_date")
    private LocalDate end_date;
    
    @Column(name = "is_done")
    private Boolean is_done = false;
    
    @Column(name = "is_important")
    private Boolean is_important = false;

    @Column(name = "user_id", nullable = false)
    private Long user_id;

    // Геттеры и сеттеры
    public Long getTask_id() { return task_id; }
    public void setTask_id(Long task_id) { this.task_id = task_id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalTime getStart_time() { return start_time; }
    public void setStart_time(LocalTime start_time) { this.start_time = start_time; }
    
    public LocalTime getEnd_time() { return end_time; }
    public void setEnd_time(LocalTime end_time) { this.end_time = end_time; }
    
    public LocalDate getStart_date() { return start_date; }
    public void setStart_date(LocalDate start_date) { this.start_date = start_date; }
    
    public LocalDate getEnd_date() { return end_date; }
    public void setEnd_date(LocalDate end_date) { this.end_date = end_date; }
    
    public Boolean getIs_done() { return is_done; }
    public void setIs_done(Boolean is_done) { this.is_done = is_done; }
    
    public Boolean getIs_important() { return is_important; }
    public void setIs_important(Boolean is_important) { this.is_important = is_important; }
    
    public Long getUser_id() { return user_id; }
    public void setUser_id(Long user_id) { this.user_id = user_id; }
}