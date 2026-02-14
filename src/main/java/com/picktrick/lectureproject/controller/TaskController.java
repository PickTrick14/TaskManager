package com.picktrick.lectureproject.controller;

import com.picktrick.lectureproject.service.TaskService;
import com.picktrick.lectureproject.meta.Task;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.action.internal.EntityActionVetoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final Logger log = LoggerFactory.getLogger(TaskController.class);
    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Called `getAllTasks`");
        return ResponseEntity.status(HttpStatus.OK).body(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        log.info("Called `getTaskById` with parameter {}", id);
        Task foundTask;
        try {
            foundTask = taskService.getTaskById(id);
        } catch (EntityNotFoundException e) {
            log.info("Getting task failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        log.info("Task with `id`={} found", id);
        return ResponseEntity.status(HttpStatus.OK).body(foundTask);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task newTask) {
        log.info("Called `createTask`");
        Task task;
        try {
            task = taskService.createTask(newTask);
        } catch (IllegalArgumentException e) {
            log.info("Some parameters are not available. {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        log.info("Task created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task updateTask) {
        log.info("Called `updateTask`");
        Task newTask;
        try {
            newTask = taskService.updateTask(id, updateTask);
        } catch (EntityNotFoundException e) {
            log.info("Update failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.info("Illegal operation. {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        log.info("Task with `id`={} updated successfully", id);
        return ResponseEntity.status(HttpStatus.OK).body(newTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Task> deleteTask(@PathVariable Long id) {
        log.info("Called `deleteTask`");
        try {
            taskService.deleteTask(id);
        } catch (EntityNotFoundException e) {
            log.info("Deleting failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        log.info("Task with `id`={} deleted successfully", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable Long id) {
        log.info("Called `startTask` with parameter `id`={}", id);
        Task startedTask;
        try {
            startedTask = taskService.startTask(id);
        } catch (EntityActionVetoException | EntityNotFoundException | IllegalStateException e) {
            log.info("Starting task failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(startedTask);
    }
}
