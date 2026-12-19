package com.taskflow.repository;

import com.taskflow.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import java.util.UUID;
import java.time.Instant;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    Page<Task> findAll(Pageable pageable);
    @Modifying @Query("update Task t set t.status = com.taskflow.entity.TaskStatus.RUNNING, t.updatedAt = :updatedAt where t.id = :id and t.status = com.taskflow.entity.TaskStatus.PENDING")
    int claimPending(@Param("id") UUID id, @Param("updatedAt") Instant updatedAt);
    @Modifying @Query("update Task t set t.status = com.taskflow.entity.TaskStatus.CANCELLED, t.updatedAt = :updatedAt where t.id = :id and t.status = com.taskflow.entity.TaskStatus.PENDING")
    int cancelPending(@Param("id") UUID id, @Param("updatedAt") Instant updatedAt);
}
