package com.taskflow.queue;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TaskQueueTest {
    @Test void processesInFifoOrder() throws Exception { TaskQueue queue=new TaskQueue(); UUID a=UUID.randomUUID(),b=UUID.randomUUID(); queue.enqueue(a);queue.enqueue(b);assertEquals(a,queue.take());assertEquals(b,queue.take()); }
    @Test void removesCancelledTask() throws Exception { TaskQueue queue=new TaskQueue(); UUID id=UUID.randomUUID();queue.enqueue(id);assertTrue(queue.remove(id));assertEquals(0,queue.size()); }
}
