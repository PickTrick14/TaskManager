package com.picktrick.lectureproject.controller;

import com.picktrick.lectureproject.service.TaskService;
import com.picktrick.lectureproject.meta.Task;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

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
        try {
            Task foundTask = taskService.getTaskById(id);
            log.info("Task with `id`={} found", id);
            return ResponseEntity.status(HttpStatus.OK).body(foundTask);
        } catch (EntityNotFoundException e) {
            log.info("Error `NoSuchElementException`: No such task with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task newTask) {
        log.info("Called `createTask`");
        try {
            Task task = taskService.createTask(newTask);
            log.info("Task created successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(task);
        } catch (IllegalArgumentException e) {
            log.info("Some parameters are not available. {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task updateTask) {
        log.info("Called `updateTask`");
        try {
            Task newTask = taskService.updateTask(id, updateTask);
            log.info("Task with `id`={} updated successfully", id);
            return ResponseEntity.status(HttpStatus.OK).body(newTask);
        } catch (EntityNotFoundException e) {
            log.info("Update failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.info("Illegal operation. {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Task> deleteTask(@PathVariable Long id) {
        log.info("Called `deleteTask`");
        try {
            taskService.deleteTask(id);
        } catch (NoSuchElementException e) {
            log.info("Error `NoSuchElementException`: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        log.info("Task with `id`={} deleted successfully", id);
        return ResponseEntity.ok().build();
    }
}
