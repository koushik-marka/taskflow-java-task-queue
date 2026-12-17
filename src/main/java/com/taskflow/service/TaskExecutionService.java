package com.taskflow.service;

import com.taskflow.entity.Task;
import com.taskflow.processor.TaskProcessor;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.UUID;

@Service
public class TaskExecutionService {
    private static final Logger log=LoggerFactory.getLogger(TaskExecutionService.class);
    private final TaskStateService taskStateService;
    private final TaskProcessor processor;
    public TaskExecutionService(TaskStateService taskStateService, TaskProcessor processor) { this.taskStateService=taskStateService; this.processor=processor; }

    public Task execute(UUID id) {
        Task task=taskStateService.claim(id);
        if(task==null) return null;
        String result;
        try { result=processor.process(task); }
        catch(Exception e) {
            log.warn("Task {} failed with {}",id,e.toString());
            Task failed=taskStateService.finish(id,null,"Task execution failed ("+e.getClass().getSimpleName()+")");
            if(e instanceof InterruptedException) Thread.currentThread().interrupt();
            return failed;
        }
        return taskStateService.finish(id,result,null);
    }
}
