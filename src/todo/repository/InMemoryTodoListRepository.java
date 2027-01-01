package todo.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.ListName;
import todo.model.TodoList;

public final class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public TodoList add(long ownerId, ListName name) {
        TodoList list = new TodoList(nextId++, ownerId, name);
        lists.put(list.id(), list);
        return list;
    }

    @Override
    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TodoList> findByOwner(long ownerId) {
        return lists.values().stream().filter(l -> l.ownerId() == ownerId).toList();
    }

    @Override
    public void delete(long id) {
        lists.remove(id);
    }
}
