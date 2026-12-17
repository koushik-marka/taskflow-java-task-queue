package com.taskflow.controller;

import com.taskflow.dto.*;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.web.bind.annotation.*;
import com.taskflow.exception.InvalidTaskRequestException;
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
    @GetMapping public TaskPageResponse list(@PageableDefault(size=20, sort="createdAt", direction=Direction.DESC) Pageable pageable) {
        for(Sort.Order order:pageable.getSort()) {
            if(!List.of("id","createdAt","updatedAt","status","type").contains(order.getProperty()))
                throw new InvalidTaskRequestException("Unsupported sort field: " + order.getProperty());
        }
        Page<TaskResponse> page=service.list(pageable).map(TaskResponse::from);
        return new TaskPageResponse(page.getContent(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());
    }
    @GetMapping("/{id}") public TaskResponse get(@PathVariable UUID id) { return TaskResponse.from(service.get(id)); }
    @PostMapping("/{id}/cancel") public TaskResponse cancel(@PathVariable UUID id) { return TaskResponse.from(service.cancel(id)); }
}
