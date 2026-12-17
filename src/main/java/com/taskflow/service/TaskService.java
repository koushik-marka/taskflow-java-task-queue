package com.taskflow.service;

import com.taskflow.dto.SubmitTaskRequest;
import com.taskflow.entity.*;
import com.taskflow.exception.*;
import com.taskflow.processor.TaskProcessor;
import com.taskflow.queue.TaskQueue;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService {
    private final TaskRepository repository; private final TaskQueue queue; private final TaskExecutionService executionService;
    public TaskService(TaskRepository repository, TaskQueue queue, TaskExecutionService executionService) { this.repository=repository; this.queue=queue; this.executionService=executionService; }

    @Transactional
    public Task create(SubmitTaskRequest request) {
        validate(request);
        Task task = repository.save(new Task(UUID.randomUUID(),request.type(),request.message(),request.firstNumber(),request.secondNumber(),request.durationMillis()));
        UUID taskId=task.getId();
        if(TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { queue.enqueue(taskId); }
            });
        } else queue.enqueue(taskId);
        return task;
    }
    @Transactional(readOnly=true) public List<Task> list() { return repository.findAll(); }
    @Transactional(readOnly=true) public Task get(UUID id) { return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id)); }
    @Transactional public Task cancel(UUID id) {
        int changed=repository.transition(id,TaskStatus.PENDING,TaskStatus.CANCELLED);
        if(changed==1) queue.remove(id);
        return get(id);
    }
    public Task execute(UUID id) { return executionService.execute(id); }
    private void validate(SubmitTaskRequest r) {
        if (r.type()==null) throw new InvalidTaskRequestException("type is required");
        switch(r.type()) {
            case PRINT_MESSAGE -> { if (r.message()==null || r.message().isBlank()) throw new InvalidTaskRequestException("message is required for PRINT_MESSAGE"); }
            case ADD -> { if (r.firstNumber()==null || r.secondNumber()==null) throw new InvalidTaskRequestException("firstNumber and secondNumber are required for ADD"); }
            case SIMULATE -> { if (r.durationMillis()==null || r.durationMillis()<1 || r.durationMillis()>30000) throw new InvalidTaskRequestException("durationMillis must be between 1 and 30000 for SIMULATE"); }
        }
    }
}
