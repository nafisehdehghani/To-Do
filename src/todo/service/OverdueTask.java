package todo.service;

import todo.model.Task;

/** One row of story 12. */
public record OverdueTask(Task task, String listName) { }
