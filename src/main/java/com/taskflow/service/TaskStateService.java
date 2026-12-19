package com.taskflow.service;

import com.taskflow.entity.Task;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.time.Instant;

@Service
public class TaskStateService {
    private final TaskRepository repository;
    public TaskStateService(TaskRepository repository) { this.repository=repository; }

    @Transactional
    public Task claim(UUID id) {
        if(repository.claimPending(id,Instant.now())==0) return null;
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
    @Transactional
    public Task finish(UUID id,String result,String error) {
        Task task=repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        if(error==null) task.complete(result); else task.fail(error);
        return task;
    }
}
