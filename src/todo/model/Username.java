package todo.model;

/** Trimmed, non-empty login name. */
public record Username(String value) {
    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new DomainException("نام کاربری و رمز عبور الزامی است.");
        }
    }
}
