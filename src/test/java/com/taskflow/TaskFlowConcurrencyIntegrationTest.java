package com.taskflow;

import com.taskflow.entity.*;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskStateService;
import com.taskflow.service.TaskService;
import com.taskflow.dto.SubmitTaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TaskFlowConcurrencyIntegrationTest {
    @Autowired TaskRepository repository;
    @Autowired TaskStateService taskStateService;
    @Autowired TaskService taskService;

    @Test void concurrentClaimsAgainstDatabaseHaveOneWinner() throws Exception {
        UUID id=UUID.randomUUID();
        repository.saveAndFlush(new Task(id,TaskType.PRINT_MESSAGE,"claim me",null,null,null));
        CountDownLatch start=new CountDownLatch(1);
        try(var pool=Executors.newFixedThreadPool(2)) {
            var first=pool.submit(()->{start.await();return taskStateService.claim(id);});
            var second=pool.submit(()->{start.await();return taskStateService.claim(id);});
            start.countDown();
            int winners=(first.get(10,TimeUnit.SECONDS)==null?0:1)+(second.get(10,TimeUnit.SECONDS)==null?0:1);
            assertEquals(1,winners);
            assertEquals(TaskStatus.RUNNING,repository.findById(id).orElseThrow().getStatus());
        }
    }

    @Test void concurrentSubmissionsPersistDistinctTaskIds() throws Exception {
        try(var pool=Executors.newFixedThreadPool(8)) {
            List<Future<UUID>> submitted=new ArrayList<>();
            for(int i=0;i<24;i++) {
                int taskNo=i;
                submitted.add(pool.submit(()->taskService.create(new SubmitTaskRequest(TaskType.PRINT_MESSAGE,"task-"+taskNo,null,null,null)).getId()));
            }
            Set<UUID> ids=new HashSet<>();
            for(Future<UUID> future:submitted) ids.add(future.get(10,TimeUnit.SECONDS));
            assertEquals(24,ids.size());
            assertTrue(repository.findAllById(ids).stream().allMatch(task->task.getStatus()!=null));
        }
    }

    @Test void cancellationAndClaimRaceHasOneConsistentWinner() throws Exception {
        UUID id=UUID.randomUUID();
        repository.saveAndFlush(new Task(id,TaskType.PRINT_MESSAGE,"race me",null,null,null));
        CountDownLatch start=new CountDownLatch(1);
        try(var pool=Executors.newFixedThreadPool(2)) {
            var claim=pool.submit(()->{start.await();return taskStateService.claim(id);});
            var cancel=pool.submit(()->{start.await();return taskService.cancel(id);});
            start.countDown();
            Task claimed=claim.get(10,TimeUnit.SECONDS);
            Task cancelled=cancel.get(10,TimeUnit.SECONDS);
            TaskStatus finalStatus=repository.findById(id).orElseThrow().getStatus();
            if(claimed==null) { assertEquals(TaskStatus.CANCELLED,cancelled.getStatus()); assertEquals(TaskStatus.CANCELLED,finalStatus); }
            else { assertEquals(TaskStatus.RUNNING,cancelled.getStatus()); assertEquals(TaskStatus.RUNNING,finalStatus); }
        }
    }
}
