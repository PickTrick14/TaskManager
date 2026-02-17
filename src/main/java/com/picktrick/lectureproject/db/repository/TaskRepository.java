package com.picktrick.lectureproject.db.repository;


import com.picktrick.lectureproject.db.entity.TaskEntity;
import com.picktrick.lectureproject.meta.TaskPriority;
import com.picktrick.lectureproject.meta.TaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    @Query("""
            select t from TaskEntity t
                where t.creatorId = :creatorId
                and (:assignedUserId is null or t.assignedUserId = :assignedUserId)
                and (:priority is null or t.priority = :priority)
                and (:status is null or t.status = :status)
    """)
    public List<TaskEntity> findAllByFilter(
            @Param("creatorId") Long creatorId,
            @Param("assignedUserId") Long assignedUserId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            Pageable pageable
    );

    @Query("""
            select t from TaskEntity t
            where t.assignedUserId = :assignedUserId
    """)
    public List<TaskEntity> findAllByAssignedUserId(@Param("assignedUserId") Long assignedUserId);
}
