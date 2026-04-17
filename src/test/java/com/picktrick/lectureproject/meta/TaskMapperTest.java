package com.picktrick.lectureproject.meta;

import com.picktrick.lectureproject.db.entity.TaskEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private final TaskMapper mapper = new TaskMapper();

    @Test
    void toTask_copiesAllFieldsFromEntity() {
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime deadline = LocalDateTime.of(2026, 2, 1, 10, 0);
        LocalDateTime done = LocalDateTime.of(2026, 1, 15, 10, 0);

        TaskEntity entity = new TaskEntity(
                7L,
                1L,
                2L,
                TaskStatus.IN_PROGRESS,
                created,
                deadline,
                done,
                TaskPriority.High
        );

        Task task = mapper.toTask(entity);

        assertThat(task.id()).isEqualTo(7L);
        assertThat(task.creatorId()).isEqualTo(1L);
        assertThat(task.assignedUserId()).isEqualTo(2L);
        assertThat(task.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(task.createDateTime()).isEqualTo(created);
        assertThat(task.deadlineDate()).isEqualTo(deadline);
        assertThat(task.doneDateTime()).isEqualTo(done);
        assertThat(task.priority()).isEqualTo(TaskPriority.High);
    }

    @Test
    void toEntity_copiesAllFieldsFromTask() {
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime deadline = LocalDateTime.of(2026, 2, 1, 10, 0);

        Task task = new Task(
                null,
                1L,
                2L,
                null,
                created,
                deadline,
                null,
                TaskPriority.Medium
        );

        TaskEntity entity = mapper.toEntity(task);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreatorId()).isEqualTo(1L);
        assertThat(entity.getAssignedUserId()).isEqualTo(2L);
        assertThat(entity.getStatus()).isNull();
        assertThat(entity.getCreateDateTime()).isEqualTo(created);
        assertThat(entity.getDeadlineDate()).isEqualTo(deadline);
        assertThat(entity.getDoneDateTime()).isNull();
        assertThat(entity.getPriority()).isEqualTo(TaskPriority.Medium);
    }

    @Test
    void roundTrip_taskToEntityToTask_preservesAllFields() {
        LocalDateTime created = LocalDateTime.of(2026, 3, 10, 9, 30);
        LocalDateTime deadline = LocalDateTime.of(2026, 4, 10, 9, 30);
        LocalDateTime done = LocalDateTime.of(2026, 3, 20, 9, 30);

        Task original = new Task(
                42L,
                11L,
                22L,
                TaskStatus.DONE,
                created,
                deadline,
                done,
                TaskPriority.Low
        );

        Task roundTripped = mapper.toTask(mapper.toEntity(original));

        assertThat(roundTripped).isEqualTo(original);
    }
}
