package com.picktrick.lectureproject.service;

import com.picktrick.lectureproject.configuration.PageConfiguration;
import com.picktrick.lectureproject.db.entity.*;
import com.picktrick.lectureproject.db.repository.TaskFilter;
import com.picktrick.lectureproject.db.repository.TaskRepository;
import com.picktrick.lectureproject.meta.Task;
import com.picktrick.lectureproject.meta.TaskMapper;
import com.picktrick.lectureproject.meta.TaskStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private final TaskRepository repository;
    private final TaskMapper mapper;
    private final PageConfiguration pageConf;

    public TaskService(TaskRepository repository, TaskMapper mapper, PageConfiguration pageConf) {
        this.repository = repository;
        this.mapper = mapper;
        this.pageConf = pageConf;
    }

    public Task getTaskById(Long id) {
        TaskEntity task = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        return mapper.toTask(task);
    }

    public List<Task> getTasksByFilter(TaskFilter filter) {
        Integer pageSize = filter.pageSize() != null ? filter.pageSize() : pageConf.defaultSize();
        Integer pageNum = filter.pageNum() != null ? filter.pageNum() : pageConf.defaultNum();

        Pageable page = Pageable.ofSize(pageSize).withPage(pageNum);

        List<TaskEntity> tasks = repository.findAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                page
        );

        return tasks.stream().map(mapper::toTask).toList();
    }

    public Task createTask(Task newTask) {
        if (newTask.status() != null) {
            throw new IllegalArgumentException("Status is not empty");
        }

        if (newTask.createDateTime().isAfter(newTask.deadlineDate())) {
            throw new IllegalArgumentException("Deadline date is after than creation date");
        }

        TaskEntity task = mapper.toEntity(newTask);

        repository.save(task);
        return mapper.toTask(task);
    }

    public Task updateTask(Long id, Task updateTask) {
        TaskEntity oldTask = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        if (oldTask.getStatus() == TaskStatus.DONE && updateTask.status() == TaskStatus.CREATED) {
            throw new IllegalArgumentException("Can't change status from `DONE` to `CREATED`");
        }

        TaskEntity newTask = mapper.toEntity(updateTask);
        newTask.setId(oldTask.getId());

        TaskEntity saveTask = repository.save(newTask);
        return mapper.toTask(saveTask);
    }

    public void deleteTask(Long id) {
        TaskEntity oldTask = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        repository.delete(oldTask);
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
        return mapper.toTask(saveTask);
    }

    public Task completeTask(Long id) {
        TaskEntity task = repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No task with `id`=" + id)
        );

        if (task.getAssignedUserId() == null) {
            throw new IllegalArgumentException("For task with `id`=" + id + "user is not assigned");
        }

        if (task.getDeadlineDate() == null) {
            throw new IllegalArgumentException("For task with `id`=" + id + "no deadline date");
        }

        task.setStatus(TaskStatus.DONE);
        task.setDoneDateTime(LocalDateTime.now());

        repository.save(task);
        return mapper.toTask(task);
    }
}
