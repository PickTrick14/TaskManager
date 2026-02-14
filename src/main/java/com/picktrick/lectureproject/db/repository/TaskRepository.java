package com.picktrick.lectureproject.db.repository;


import com.picktrick.lectureproject.db.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    List<TaskEntity> findAllByAssignedUserId(Long assignedUserId);
}
