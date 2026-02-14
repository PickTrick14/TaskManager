package com.picktrick.lectureproject.service;

import com.picktrick.lectureproject.db.entity.*;
import com.picktrick.lectureproject.db.repository.TaskRepository;
import com.picktrick.lectureproject.meta.Task;
import com.picktrick.lectureproject.meta.TaskStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task getTaskById(Long id) {
        TaskEntity task = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        return toTask(task);
    }

    public List<Task> getAllTasks() {
        return repository.findAll().stream().map(this::toTask).toList();
    }

    public Task createTask(Task newTask) {
        if (newTask.id() != null) {
            throw new IllegalArgumentException("Id is not empty");
        }

        if (newTask.status() != null) {
            throw new IllegalArgumentException("Task is not empty");
        }

        TaskEntity task = new TaskEntity(
                null,
                newTask.creatorId(),
                newTask.assignedUserId(),
                TaskStatus.CREATED,
                newTask.createDateTime(),
                newTask.deadlineDate(),
                newTask.priority()
        );

        repository.save(task);
        return toTask(task);
    }

    public Task updateTask(Long id, Task updateTask) {
        TaskEntity oldTask = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        if (oldTask.getStatus() == TaskStatus.DONE && updateTask.status() == TaskStatus.CREATED) {
            throw new IllegalArgumentException("Can't change status from `DONE` to `CREATED`");
        }

        TaskEntity newTask = new TaskEntity(
                oldTask.getId(),
                updateTask.creatorId(),
                updateTask.assignedUserId(),
                updateTask.status(),
                updateTask.createDateTime(),
                updateTask.deadlineDate(),
                updateTask.priority()
        );

        TaskEntity saveTask = repository.save(newTask);
        return toTask(saveTask);
    }

    public void deleteTask(Long id) {
        TaskEntity oldTask = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        repository.delete(oldTask);
    }

    public Task toTask(TaskEntity task) {
        return new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                task.getStatus(),
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getPriority()
        );
    }

    public Task startTask(Long id) {
        TaskEntity task = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        if (task.getAssignedUserId() == null) {
            throw new IllegalArgumentException("For task with `id`=" + id + "user is not assigned");
        }

        List<TaskEntity> userTasks = repository.findAllByAssignedUserId(task.getAssignedUserId());

        if (userTasks.size() > 4) {
            throw new IllegalStateException("User with `id`=" + task.getAssignedUserId() + "is too busy (have more than 5 tasks");
        }

        task.setStatus(TaskStatus.IN_PROGRESS);

        TaskEntity saveTask = repository.save(task);
        return toTask(saveTask);
    }
}
