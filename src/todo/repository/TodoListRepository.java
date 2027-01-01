package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.ListName;
import todo.model.TodoList;

public interface TodoListRepository {
    /** Stores a new list and assigns a unique id. */
    TodoList add(long ownerId, ListName name);

    /** Empty means "no such list"; a data access failure would be an unchecked exception. */
    Optional<TodoList> findById(long id);

    /** Lists of one owner ordered by id; an empty result is not an error. */
    List<TodoList> findByOwner(long ownerId);

    void delete(long id);
}
