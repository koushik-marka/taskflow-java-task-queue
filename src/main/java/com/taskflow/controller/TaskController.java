package com.taskflow.controller;

import com.taskflow.dto.*;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service) { this.service=service; }
    @PostMapping public ResponseEntity<TaskResponse> create(@Valid @RequestBody SubmitTaskRequest request) {
        TaskResponse task=TaskResponse.from(service.create(request)); return ResponseEntity.created(URI.create("/api/tasks/"+task.id())).body(task);
    }
    @GetMapping public List<TaskResponse> list() { return service.list().stream().map(TaskResponse::from).toList(); }
    @GetMapping("/{id}") public TaskResponse get(@PathVariable UUID id) { return TaskResponse.from(service.get(id)); }
    @PostMapping("/{id}/cancel") public TaskResponse cancel(@PathVariable UUID id) { return TaskResponse.from(service.cancel(id)); }
}
