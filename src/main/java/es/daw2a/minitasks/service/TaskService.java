package es.daw2a.minitasks.service;

import es.daw2a.minitasks.domain.Task;
import es.daw2a.minitasks.domain.exceptions.TaskNotFoundException;
import es.daw2a.minitasks.dto.CreateTaskDTO;
import es.daw2a.minitasks.dto.TaskResponseDTO;
import es.daw2a.minitasks.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public TaskResponseDTO createTask(CreateTaskDTO dto) {
        Task task = new Task(dto.title().strip());
        return toResponse(repository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTask(Long id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return toResponse(task);
    }

    private TaskResponseDTO toResponse(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.isDone());
    }
}
