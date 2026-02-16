package com.picktrick.lectureproject.meta;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDateTime;

public record Task(
        @Null
        Long id,

        @NotNull
        Long creatorId,

        Long assignedUserId,

        TaskStatus status,

        LocalDateTime createDateTime,

        @NotNull
        @Future
        LocalDateTime deadlineDate,

        LocalDateTime doneDateTime,

        @NotNull
        TaskPriority priority
){}
