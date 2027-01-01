package todo.model;

import java.time.LocalDate;

/** A task of one list. dueDate is null when the task has no deadline. */
public record Task(long id, long listId, TaskTitle title, Priority priority,
                   DueDate dueDate, boolean done) {

    /** Returns the edited copy; only an unfinished task can be edited. */
    public Task edit(TaskTitle newTitle, Priority newPriority, DueDate newDueDate) {
        if (done) {
            throw new DomainException("کار انجام‌شده قابل ویرایش نیست.");
        }
        return new Task(id, listId, newTitle, newPriority, newDueDate, false);
    }

    public Task withStatus(boolean newDone) {
        if (done == newDone) {
            throw new DomainException("کار از قبل در همین وضعیت است.");
        }
        return new Task(id, listId, title, priority, dueDate, newDone);
    }

    public boolean isOverdue(LocalDate today) {
        return !done && dueDate != null && dueDate.isBefore(today);
    }
}
