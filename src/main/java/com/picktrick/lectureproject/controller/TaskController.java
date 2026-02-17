package com.picktrick.lectureproject.controller;

import com.picktrick.lectureproject.db.repository.TaskFilter;
import com.picktrick.lectureproject.meta.TaskPriority;
import com.picktrick.lectureproject.meta.TaskStatus;
import com.picktrick.lectureproject.service.TaskService;
import com.picktrick.lectureproject.meta.Task;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.action.internal.EntityActionVetoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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
    public ResponseEntity<List<Task>> getTasksByFilter(
            @RequestParam Long creatorId,
            @RequestParam Long assignedUserId,
            @RequestParam TaskStatus status,
            @RequestParam LocalDateTime createDateTime,
            @RequestParam LocalDateTime deadlineDateTime,
            @RequestParam LocalDateTime doneDateTime,
            @RequestParam TaskPriority priority,
            @RequestParam Integer pageSize,
            @RequestParam Integer pageNum
    ) {
        log.info("Called `getTasksByFilter` with parameters `creatorId`:{}, `assignedUserId`:{}, `status`:{}," +
                "createDateTime`:{}, `deadlineDateTime`:{}, `doneDateTime`:{}, `priority`:{}, " +
                "`pageSize`:{}, `pageNum`:{}", creatorId, assignedUserId, status, createDateTime, deadlineDateTime,
                doneDateTime, priority, pageSize, pageNum);

        TaskFilter filter = new TaskFilter(
                creatorId,
                assignedUserId,
                status,
                createDateTime,
                deadlineDateTime,
                doneDateTime,
                priority,
                pageSize,
                pageNum
        );

        return ResponseEntity.status(HttpStatus.OK).body(taskService.getTasksByFilter(filter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        log.info("Called `getTaskById` with parameter {}", id);
        Task foundTask = taskService.getTaskById(id);
        log.info("Task with `id`={} found", id);

        return ResponseEntity.status(HttpStatus.OK).body(foundTask);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody @Validated Task newTask) {
        log.info("Called `createTask`");
        Task task = taskService.createTask(newTask);
        log.info("Task created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody @Validated Task updateTask) {
        log.info("Called `updateTask`");
        Task newTask = taskService.updateTask(id, updateTask);

        log.info("Task with `id`={} updated successfully", id);
        return ResponseEntity.status(HttpStatus.OK).body(newTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Task> deleteTask(@PathVariable Long id) {
        log.info("Called `deleteTask`");
        taskService.deleteTask(id);
        log.info("Task with `id`={} deleted successfully", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable Long id) {
        log.info("Called `startTask` with parameter `id`={}", id);
        Task startedTask = taskService.startTask(id);

        return ResponseEntity.status(HttpStatus.OK).body(startedTask);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable Long id) {
        log.info("Called `completeTask` with parameter `id`={}", id);
        Task completedTask = taskService.completeTask(id);

        return ResponseEntity.ok(completedTask);
    }
}
