package todo.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskTitle;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Task add(long listId, TaskTitle title, Priority priority, DueDate dueDate) {
        Task task = new Task(nextId++, listId, title, priority, dueDate, false);
        tasks.put(task.id(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    @Override
    public void update(Task task) {
        tasks.replace(task.id(), task);
    }

    @Override
    public void delete(long id) {
        tasks.remove(id);
    }
}
