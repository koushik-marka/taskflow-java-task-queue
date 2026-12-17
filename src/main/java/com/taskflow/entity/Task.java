package com.taskflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tasks")
public class Task {
    @Id private UUID id;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskStatus status;
    @Column(length = 2000) private String message;
    private Long firstNumber;
    private Long secondNumber;
    private Long durationMillis;
    @Column(length = 2000) private String result;
    @Column(length = 1000) private String error;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;

    protected Task() {}
    public Task(UUID id, TaskType type, String message, Long firstNumber, Long secondNumber, Long durationMillis) {
        this.id=id; this.type=type; this.message=message; this.firstNumber=firstNumber; this.secondNumber=secondNumber;
        this.durationMillis=durationMillis; this.status=TaskStatus.PENDING; this.createdAt=Instant.now(); this.updatedAt=createdAt;
    }
    public void markRunning() { if(status!=TaskStatus.PENDING) throw new IllegalStateException("Only PENDING tasks can start"); transitionTo(TaskStatus.RUNNING); }
    public void complete(String result) { requireRunning(); this.result=result; this.error=null; transitionTo(TaskStatus.COMPLETED); }
    public void fail(String error) { requireRunning(); this.error=error; transitionTo(TaskStatus.FAILED); }
    private void requireRunning() { if(status!=TaskStatus.RUNNING) throw new IllegalStateException("Only RUNNING tasks can finish"); }
    private void transitionTo(TaskStatus next) { status=next; updatedAt=Instant.now(); }
    public UUID getId(){return id;} public TaskType getType(){return type;} public TaskStatus getStatus(){return status;}
    public String getMessage(){return message;} public Long getFirstNumber(){return firstNumber;} public Long getSecondNumber(){return secondNumber;}
    public Long getDurationMillis(){return durationMillis;} public String getResult(){return result;} public String getError(){return error;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
