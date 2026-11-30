package com.todo.app;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.List;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private static final Logger log = LoggerFactory.getLogger(TodoController.class);
    private final TodoRepository repository;
    public TodoController(TodoRepository repository) { this.repository = repository; }

    public record TodoInput(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull Boolean completed) {}
    public record CompletionInput(@NotNull Boolean completed) {}

    @GetMapping
    public List<Todo> list(@RequestParam(required = false) Boolean completed) {
        return completed == null ? repository.findAllByOrderByIdAsc()
            : repository.findByCompletedOrderByIdAsc(completed);
    }
    @GetMapping("/{id}")
    public Todo get(@PathVariable Long id) {
        log.info("Get todo-list");
        return find(id);
    }

    @PostMapping
    public ResponseEntity<Todo> create(@Valid @RequestBody TodoInput input) {
        Todo todo = repository.save(new Todo(input.title(), input.description(), input.completed()));
        return ResponseEntity.created(URI.create("/api/todos/" + todo.getId())).body(todo);
    }
    @PutMapping("/{id}")
    public Todo update(@PathVariable Long id, @Valid @RequestBody TodoInput input) {
        Todo todo = find(id);
        todo.update(input.title(), input.description(), input.completed());
        return repository.save(todo);
    }
    @PatchMapping("/{id}/completed")
    public Todo complete(@PathVariable Long id, @Valid @RequestBody CompletionInput input) {
        Todo todo = find(id);
        todo.setCompleted(input.completed());
        return repository.save(todo);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }
    private Todo find(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(NOT_FOUND, "Todo not found"));
    }
}
