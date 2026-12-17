package com.taskflow.queue;

import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class TaskQueue {
    private final BlockingQueue<UUID> queue = new LinkedBlockingQueue<>();
    public void enqueue(UUID id) { queue.add(id); }
    public UUID take() throws InterruptedException { return queue.take(); }
    public boolean remove(UUID id) { return queue.remove(id); }
    public int size() { return queue.size(); }
}
