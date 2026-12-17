package com.taskflow.dto;

import com.taskflow.entity.TaskType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitTaskRequest(@NotNull TaskType type, @Size(max=2000) String message, Long firstNumber,
                                Long secondNumber, Long durationMillis) {}
