package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TaskLifecycleTest {
    @Test void cannotCompleteBeforeTaskIsRunning() {
        Task task=new Task(UUID.randomUUID(),TaskType.ADD,null,1L,2L,null);
        assertThrows(IllegalStateException.class,()->task.complete("3"));
    }
    @Test void runningTaskCanComplete() {
        Task task=new Task(UUID.randomUUID(),TaskType.ADD,null,1L,2L,null);
        task.markRunning(); task.complete("3");
        assertEquals(TaskStatus.COMPLETED,task.getStatus()); assertEquals("3",task.getResult());
        assertThrows(IllegalStateException.class,()->task.fail("too late"));
    }
}
