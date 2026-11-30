package com.todo.app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findAllByOrderByIdAsc();
    List<Todo> findByCompletedOrderByIdAsc(boolean completed);
}
