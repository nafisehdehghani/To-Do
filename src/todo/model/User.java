package todo.model;

/** Registered account. */
public record User(long id, Username username, PasswordHash passwordHash) { }
