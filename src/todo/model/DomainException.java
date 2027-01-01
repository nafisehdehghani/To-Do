package todo.model;

/** A broken business rule. The message is shown to the user; no data has changed. */
public class DomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DomainException(String message) {
        super(message);
    }
}
