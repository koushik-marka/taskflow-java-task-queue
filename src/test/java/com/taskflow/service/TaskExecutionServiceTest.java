package com.taskflow.service;

import com.taskflow.entity.*;
import com.taskflow.processor.TaskProcessor;
import com.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskExecutionServiceTest {
    @Mock TaskRepository repository; @Mock TaskProcessor processor; @InjectMocks TaskExecutionService service;
    @Test void executesAndCompletesTask() throws Exception {
        UUID id=UUID.randomUUID(); Task task=new Task(id,TaskType.PRINT_MESSAGE,"hello",null,null,null);
        when(repository.transition(id,TaskStatus.PENDING,TaskStatus.RUNNING)).thenReturn(1);
        when(repository.findById(id)).thenReturn(Optional.of(task)); when(processor.process(task)).thenReturn("hello");
        assertEquals(TaskStatus.COMPLETED,service.execute(id).getStatus());
    }
    @Test void recordsProcessorFailure() throws Exception {
        UUID id=UUID.randomUUID(); Task task=new Task(id,TaskType.PRINT_MESSAGE,"hello",null,null,null);
        when(repository.transition(id,TaskStatus.PENDING,TaskStatus.RUNNING)).thenReturn(1);
        when(repository.findById(id)).thenReturn(Optional.of(task)); when(processor.process(task)).thenThrow(new IllegalStateException("boom"));
        Task result=service.execute(id); assertEquals(TaskStatus.FAILED,result.getStatus()); assertEquals("boom",result.getError());
    }
}
