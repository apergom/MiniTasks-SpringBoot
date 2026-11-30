package es.daw2a.minitasks.web;

import es.daw2a.minitasks.domain.exceptions.TaskNotFoundException;
import es.daw2a.minitasks.dto.CreateTaskDTO;
import es.daw2a.minitasks.dto.TaskResponseDTO;
import es.daw2a.minitasks.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * API V2: capas Controller -> Service -> Repository (JPA/H2), con DTOs.
 */
@RestController
@RequestMapping("/v2/tasks")
public class TaskControllerV2 {

    private final TaskService service;

    public TaskControllerV2(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> create(@RequestBody CreateTaskDTO dto) {
        TaskResponseDTO created = service.createTask(dto);
        return ResponseEntity.created(URI.create("/v2/tasks/" + created.id()))
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> get(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(service.getTask(id));
        } catch (TaskNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
