package com.taskflow.dto;

import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import com.taskflow.entity.TaskType;
import java.time.Instant;
import java.util.UUID;

public record TaskResponse(UUID id, TaskType type, TaskStatus status, String message, Long firstNumber,
                           Long secondNumber, Long durationMillis, String result, String error,
                           Instant createdAt, Instant updatedAt) {
    public static TaskResponse from(Task t) { return new TaskResponse(t.getId(),t.getType(),t.getStatus(),t.getMessage(),t.getFirstNumber(),t.getSecondNumber(),t.getDurationMillis(),t.getResult(),t.getError(),t.getCreatedAt(),t.getUpdatedAt()); }
}
