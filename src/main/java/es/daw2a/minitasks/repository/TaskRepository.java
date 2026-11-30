package es.daw2a.minitasks.repository;

import es.daw2a.minitasks.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
