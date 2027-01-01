package todo.model;

import java.time.LocalDate;

/** Deadline of a task. A stored deadline may become past as time goes by. */
public record DueDate(LocalDate date) {
    /** For a newly entered deadline, which must be today or later. */
    public static DueDate fromTodayOn(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new DomainException("مهلت باید از امروز به بعد باشد.");
        }
        return new DueDate(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
