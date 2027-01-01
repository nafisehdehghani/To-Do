package todo.model;

/** A list of tasks owned by exactly one user. */
public record TodoList(long id, long ownerId, ListName name) {
    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }
}
