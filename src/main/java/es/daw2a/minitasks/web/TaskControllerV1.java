package es.daw2a.minitasks.web;

import es.daw2a.minitasks.domain.Task;
import es.daw2a.minitasks.dto.CreateTaskDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * API V1 (legado): almacenamiento en memoria, sin servicio ni repositorio.
 */
@RestController
@RequestMapping("/v1/tasks")
public class TaskControllerV1 {

    private final Map<Long, Task> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @GetMapping
    public List<Task> list() {
        return new ArrayList<>(store.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> get(@PathVariable("id") Long id) {
        return Optional.ofNullable(store.get(id))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Task create(@RequestBody CreateTaskDTO dto) {
        Task task = new Task(dto.title());
        task.setId(sequence.incrementAndGet());
        store.put(task.getId(), task);
        return task;
    }
}
