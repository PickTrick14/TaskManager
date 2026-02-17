package com.picktrick.lectureproject.db.repository;

import com.picktrick.lectureproject.meta.TaskPriority;
import com.picktrick.lectureproject.meta.TaskStatus;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

public record TaskFilter(
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        LocalDateTime createDateTime,
        LocalDateTime deadlineDateTime,
        LocalDateTime doneDateTime,
        TaskPriority priority,
        Integer pageSize,
        Integer pageNum
){}
