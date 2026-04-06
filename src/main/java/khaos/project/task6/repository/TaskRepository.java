package khaos.project.task6.repository;

import khaos.project.task6.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByIsCompletedTrue();
}
