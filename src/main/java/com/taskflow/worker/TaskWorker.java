package com.taskflow.worker;

import com.taskflow.queue.TaskQueue;
import com.taskflow.service.TaskService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class TaskWorker {
    private static final Logger log=LoggerFactory.getLogger(TaskWorker.class);
    private final TaskQueue queue; private final TaskService service; private volatile boolean running; private volatile boolean forceStop; private Thread thread;
    public TaskWorker(TaskQueue queue, TaskService service) { this.queue=queue; this.service=service; }
    @PostConstruct public void start() { running=true; thread=new Thread(this::work,"taskflow-worker"); thread.setDaemon(false); thread.start(); }
    private void work() {
        while(running || (!forceStop && queue.size()>0)) {
            try {
                var taskId=queue.poll(250,TimeUnit.MILLISECONDS);
                if(taskId!=null) service.execute(taskId);
            } catch(InterruptedException e) {
                if(running) log.warn("Worker interrupted while running");
            } catch(Exception e) { log.error("Worker failed to process a task",e); }
        }
        log.info("Task worker stopped");
    }
    @PreDestroy public void stop() {
        running=false;
        if(thread==null) return;
        try {
            thread.join(35_000);
            if(thread.isAlive()) {
                log.error("Worker did not finish within the 35 second shutdown grace period; interrupting it");
                forceStop=true;
                thread.interrupt();
                thread.join(5_000);
            }
        } catch(InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
