package com.taskflow.worker;

import com.taskflow.queue.TaskQueue;
import com.taskflow.service.TaskService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TaskWorker {
    private static final Logger log=LoggerFactory.getLogger(TaskWorker.class);
    private final TaskQueue queue; private final TaskService service; private volatile boolean running; private Thread thread;
    public TaskWorker(TaskQueue queue, TaskService service) { this.queue=queue; this.service=service; }
    @PostConstruct public void start() { running=true; thread=new Thread(this::work,"taskflow-worker"); thread.setDaemon(true); thread.start(); }
    private void work() { while(running) { try { service.execute(queue.take()); } catch(InterruptedException e) { if (!running) break; } catch(Exception e) { log.error("Worker failed to process a task",e); } } }
    @PreDestroy public void stop() { running=false; if(thread!=null) thread.interrupt(); }
}
