package todo.service;

import todo.model.DomainException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskTitle;
import todo.model.TodoList;
import todo.model.User;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** Stories 7-12. Every operation requires a login and touches only the user's own data. */
public final class TaskService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final UserSession session;
    private final Clock clock;

    public TaskService(TodoListRepository lists, TaskRepository tasks,
                       UserSession session, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    public Task add(long listId, String title, Priority priority, LocalDate dueDate) {
        TodoList list = requireList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        if (priority == null) {
            throw new DomainException("اولویت الزامی است.");
        }
        return tasks.add(list.id(), taskTitle, priority, newDueDate(dueDate));
    }

    public List<Task> viewList(long listId) {
        return tasks.findByList(requireList(listId).id());
    }

    /** Fails unless the task exists, belongs to the user and is not done. */
    public Task requireEditable(long taskId) {
        Task task = requireTask(taskId);
        if (task.done()) {
            throw new DomainException("کار انجام‌شده قابل ویرایش نیست.");
        }
        return task;
    }

    /** A null title or priority keeps the old value. All values are checked before saving. */
    public void edit(long taskId, String title, Priority priority, DueDateChange due) {
        Task old = requireEditable(taskId);
        TaskTitle newTitle = title == null ? old.title() : new TaskTitle(title);
        Priority newPriority = priority == null ? old.priority() : priority;
        DueDate dueDate = due.changed() ? newDueDate(due.date()) : old.dueDate();
        tasks.update(old.edit(newTitle, newPriority, dueDate));
    }

    public void setDone(long taskId, boolean done) {
        tasks.update(requireTask(taskId).withStatus(done));
    }

    /** Used by the UI to check the id before asking for confirmation. */
    public Task get(long taskId) {
        return requireTask(taskId);
    }

    public void delete(long taskId) {
        tasks.delete(requireTask(taskId).id());
    }

    public List<OverdueTask> viewOverdue() {
        User user = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(user.id()).stream()
                .flatMap(list -> tasks.findByList(list.id()).stream()
                        .filter(t -> t.isOverdue(today))
                        .map(t -> new OverdueTask(t, list.name().value())))
                .sorted(Comparator.comparing((OverdueTask o) -> o.task().dueDate().date())
                        .thenComparingLong(o -> o.task().id()))
                .toList();
    }

    private TodoList requireList(long listId) {
        User user = session.requireUser();
        return lists.findById(listId)
                .filter(l -> l.isOwnedBy(user.id()))
                .orElseThrow(TaskService::notFound);
    }

    private Task requireTask(long taskId) {
        User user = session.requireUser();
        return tasks.findById(taskId)
                .filter(t -> lists.findById(t.listId())
                        .map(l -> l.isOwnedBy(user.id())).orElse(false))
                .orElseThrow(TaskService::notFound);
    }

    private static DomainException notFound() {
        return new DomainException("مورد یافت نشد.");
    }

    /** Null means "no deadline". */
    private DueDate newDueDate(LocalDate date) {
        return date == null ? null : DueDate.fromTodayOn(date, LocalDate.now(clock));
    }
}
