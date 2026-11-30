package com.todo.app;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "todos")
public class Todo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, length = 2000)
    private String description = "";
    @Column(nullable = false)
    private boolean completed;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Todo() {}
    public Todo(String title, String description, boolean completed) {
        update(title, description, completed);
    }
    public void update(String title, String description, boolean completed) {
        this.title = title.strip();
        this.description = description == null ? "" : description.strip();
        this.completed = completed;
    }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public Instant getCreatedAt() { return createdAt; }
}
