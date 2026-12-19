package com.taskflow.worker;

import com.taskflow.queue.TaskQueue;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskWorkerTest {
    @Test void shutsDownAnIdleWorkerCleanly() {
        TaskWorker worker=new TaskWorker(new TaskQueue(),mock(TaskService.class));
        worker.start();
        worker.stop();
    }
    @Test void shutdownWaitsForTheInFlightTaskToFinish() throws Exception {
        TaskQueue queue=new TaskQueue(); TaskService service=mock(TaskService.class);
        CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
        when(service.execute(any())).thenAnswer(invocation->{started.countDown();release.await();return null;});
        TaskWorker worker=new TaskWorker(queue,service); worker.start(); queue.enqueue(UUID.randomUUID());
        assertTrue(started.await(2,TimeUnit.SECONDS));
        try(var pool=Executors.newSingleThreadExecutor()) {
            var stop=pool.submit(worker::stop);
            release.countDown();
            stop.get(5,TimeUnit.SECONDS);
        }
    }
}
