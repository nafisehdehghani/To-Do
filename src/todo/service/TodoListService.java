package todo.service;

import todo.model.DomainException;
import java.util.List;
import todo.model.ListName;
import todo.model.TodoList;
import todo.model.User;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** Stories 4-6: create, view and delete lists. Every operation requires a login. */
public final class TodoListService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final UserSession session;

    public TodoListService(TodoListRepository lists, TaskRepository tasks, UserSession session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public TodoList create(String name) {
        User user = session.requireUser();
        ListName listName = new ListName(name);
        if (lists.findByOwner(user.id()).stream().anyMatch(x -> x.name().equals(listName))) {
            throw new DomainException("فهرستی با این نام دارید.");
        }
        return lists.add(user.id(), listName);
    }

    public List<ListSummary> viewAll() {
        User user = session.requireUser();
        return lists.findByOwner(user.id()).stream()
                .map(l -> new ListSummary(l.id(), l.name().value(),
                        tasks.findByList(l.id()).stream().filter(t -> !t.done()).count()))
                .toList();
    }

    public void delete(long listId) {
        User user = session.requireUser();
        // A missing list and another user's list must look the same.
        TodoList list = lists.findById(listId)
                .filter(l -> l.isOwnedBy(user.id()))
                .orElseThrow(() -> new DomainException("مورد یافت نشد."));
        if (!tasks.findByList(list.id()).isEmpty()) {
            throw new DomainException("فهرست حذف نشد، چون خالی نیست (حتی کار انجام‌شده هم مانع حذف است).");
        }
        lists.delete(list.id());
    }
}
