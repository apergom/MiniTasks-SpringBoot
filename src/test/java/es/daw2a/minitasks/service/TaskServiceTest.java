package es.daw2a.minitasks.service;

import es.daw2a.minitasks.domain.Task;
import es.daw2a.minitasks.domain.exceptions.TaskNotFoundException;
import es.daw2a.minitasks.dto.CreateTaskDTO;
import es.daw2a.minitasks.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository repository;

    @InjectMocks
    TaskService service;

    private void stubSave(long id) {
        when(repository.save(any(Task.class))).thenAnswer(call -> {
            Task task = call.getArgument(0);
            task.setId(id);
            return task;
        });
    }

    @Test
    void createStripsTitleEdges() {
        stubSave(17L);

        var result = service.createTask(new CreateTaskDTO("  Repasar Spring Boot  "));

        assertThat(result.title()).isEqualTo("Repasar Spring Boot");
        assertThat(result.done()).isFalse();
    }

    @Test
    void createKeepsTitleAndDoneFalse() {
        stubSave(18L);

        var result = service.createTask(new CreateTaskDTO("Repasar Spring Boot"));

        assertThat(result.title()).isEqualTo("Repasar Spring Boot");
        assertThat(result.done()).isFalse();
    }

    @Test
    void missingTaskThrowsSpecificException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTask(999L))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
