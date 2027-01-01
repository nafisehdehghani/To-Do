package todo.service;

import java.time.LocalDate;

/** What an edit does to the deadline: keep it, or replace it (null date removes it). */
public record DueDateChange(boolean changed, LocalDate date) {
    public static DueDateChange keep() {
        return new DueDateChange(false, null);
    }

    public static DueDateChange remove() {
        return new DueDateChange(true, null);
    }

    public static DueDateChange to(LocalDate date) {
        return new DueDateChange(true, date);
    }
}
