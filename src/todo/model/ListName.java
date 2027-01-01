package todo.model;

/** Trimmed text of 1 to 40 characters. */
public record ListName(String value) {
    private static final int MAX_LENGTH = 40;

    public ListName {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new DomainException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
    }
}
