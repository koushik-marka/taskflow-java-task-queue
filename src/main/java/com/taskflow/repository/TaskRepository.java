package com.taskflow.repository;

import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    @Modifying @Query("update Task t set t.status = :status, t.updatedAt = CURRENT_TIMESTAMP where t.id = :id and t.status = :expected")
    int transition(@Param("id") UUID id, @Param("expected") TaskStatus expected, @Param("status") TaskStatus status);
}
