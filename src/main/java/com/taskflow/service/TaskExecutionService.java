package com.taskflow.service;

import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.processor.TaskProcessor;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class TaskExecutionService {
    private final TaskRepository repository;
    private final TaskProcessor processor;
    public TaskExecutionService(TaskRepository repository, TaskProcessor processor) { this.repository=repository; this.processor=processor; }

    public Task execute(UUID id) {
        Task task=claim(id);
        if(task==null) return null;
        try { return finish(id,processor.process(task),null); }
        catch(Exception e) { return finish(id,null,e.getMessage()==null ? e.getClass().getSimpleName() : e.getMessage()); }
    }
    @Transactional
    public Task claim(UUID id) {
        if(repository.transition(id,TaskStatus.PENDING,TaskStatus.RUNNING)==0) return null;
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
    @Transactional
    public Task finish(UUID id,String result,String error) {
        Task task=repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        if(error==null) task.complete(result); else task.fail(error);
        return task;
    }
}
