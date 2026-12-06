package com.desktopsticky.model;
import java.time.LocalDateTime;
import java.util.UUID;
public class Task {
    public String id = UUID.randomUUID().toString(); public String content; public boolean completed;
    public String groupDate = "오늘";
    public LocalDateTime createdAt = LocalDateTime.now(); public LocalDateTime updatedAt = createdAt;
    public Task() {} public Task(String content){this.content=content;}
}
