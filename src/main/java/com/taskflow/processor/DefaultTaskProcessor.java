package com.taskflow.processor;

import com.taskflow.entity.Task;
import com.taskflow.entity.TaskType;
import org.springframework.stereotype.Component;

@Component
public class DefaultTaskProcessor implements TaskProcessor {
    @Override public String process(Task task) throws InterruptedException {
        return switch (task.getType()) {
            case PRINT_MESSAGE -> task.getMessage();
            case ADD -> Long.toString(Math.addExact(task.getFirstNumber(), task.getSecondNumber()));
            case SIMULATE -> { Thread.sleep(task.getDurationMillis()); yield "Completed simulated work (" + task.getDurationMillis() + " ms)"; }
        };
    }
}
