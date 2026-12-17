package com.taskflow.service;

import com.taskflow.entity.*;
import com.taskflow.processor.TaskProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskExecutionServiceTest {
    @Mock TaskStateService stateService; @Mock TaskProcessor processor; @InjectMocks TaskExecutionService service;
    @Test void executesAndCompletesTask() throws Exception {
        UUID id=UUID.randomUUID(); Task task=runningTask(id);
        when(stateService.claim(id)).thenReturn(task); when(processor.process(task)).thenReturn("hello");
        when(stateService.finish(id,"hello",null)).thenAnswer(call->{task.complete("hello");return task;});
        assertEquals(TaskStatus.COMPLETED,service.execute(id).getStatus());
        verify(stateService).finish(id,"hello",null);
    }
    @Test void recordsProcessorFailure() throws Exception {
        UUID id=UUID.randomUUID(); Task task=runningTask(id);
        when(stateService.claim(id)).thenReturn(task); when(processor.process(task)).thenThrow(new IllegalStateException("private detail"));
        when(stateService.finish(id,null,"Task execution failed (IllegalStateException)")).thenAnswer(call->{task.fail("Task execution failed (IllegalStateException)");return task;});
        Task result=service.execute(id); assertEquals(TaskStatus.FAILED,result.getStatus());
        assertEquals("Task execution failed (IllegalStateException)",result.getError());
    }
    @Test void doesNotRunAClaimedTaskTwice() throws Exception {
        UUID id=UUID.randomUUID(); when(stateService.claim(id)).thenReturn(null);
        assertNull(service.execute(id)); verifyNoInteractions(processor);
    }
    private Task runningTask(UUID id) { Task task=new Task(id,TaskType.PRINT_MESSAGE,"hello",null,null,null);task.markRunning();return task; }
}
