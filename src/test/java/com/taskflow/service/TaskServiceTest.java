package com.taskflow.service;

import com.taskflow.dto.SubmitTaskRequest;
import com.taskflow.entity.*;
import com.taskflow.exception.InvalidTaskRequestException;
import com.taskflow.queue.TaskQueue;
import com.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock TaskRepository repository; @Mock TaskQueue queue; @Mock TaskExecutionService executionService;
    @InjectMocks TaskService service;
    @Test void createsAndQueuesValidTask() { when(repository.save(any())).thenAnswer(i->i.getArgument(0)); Task t=service.create(new SubmitTaskRequest(TaskType.PRINT_MESSAGE,"hi",null,null,null));assertEquals(TaskStatus.PENDING,t.getStatus());verify(queue).enqueue(t.getId()); }
    @Test void rejectsMissingMessage() { assertThrows(InvalidTaskRequestException.class,()->service.create(new SubmitTaskRequest(TaskType.PRINT_MESSAGE," ",null,null,null)));verifyNoInteractions(repository); }
    @Test void rejectsFieldsThatDoNotMatchTaskType() { assertThrows(InvalidTaskRequestException.class,()->service.create(new SubmitTaskRequest(TaskType.ADD,null,1L,2L,50L)));verifyNoInteractions(repository); }
    @Test void delegatesExecutionToExecutionService() { UUID id=UUID.randomUUID();service.execute(id);verify(executionService).execute(id); }
}
