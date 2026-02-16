package com.picktrick.lectureproject.db.entity;

import com.picktrick.lectureproject.meta.TaskPriority;
import com.picktrick.lectureproject.meta.TaskStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks", schema = "public")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "creatorId", nullable = false)
    private Long creatorId;

    @Column(name = "assignedUserId")
    private Long assignedUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TaskStatus status;

    @NotNull
    @Column(name = "createDateTime")
    private LocalDateTime createDateTime;

    @Column(name = "deadlineDate")
    private LocalDateTime deadlineDate;

    @Column(name = "doneDateTime")
    private LocalDateTime doneDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    private TaskPriority priority;

    @PrePersist
    public void prePersist() {
        if (status == null) status = TaskStatus.CREATED;
        if (priority == null) priority = TaskPriority.Low;
        if (createDateTime == null) createDateTime = LocalDateTime.now();
    }
}
