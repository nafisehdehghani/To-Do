package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskTitle;

public interface TaskRepository {
    /** Stores a new unfinished task and assigns a unique id. dueDate may be null. */
    Task add(long listId, TaskTitle title, Priority priority, DueDate dueDate);

    /** Empty means "no such task"; a data access failure would be an unchecked exception. */
    Optional<Task> findById(long id);

    /** Tasks of one list ordered by id; an empty result is not an error. */
    List<Task> findByList(long listId);

    /** Replaces the stored task that has the same id. */
    void update(Task task);

    void delete(long id);
}
