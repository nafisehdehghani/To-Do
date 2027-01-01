package todo.model;

/** A password chosen at registration; it is never stored. */
public record NewPassword(String value) {
    private static final int MIN_LENGTH = 8;

    public NewPassword {
        if (value == null || value.isEmpty()) {
            throw new DomainException("نام کاربری و رمز عبور الزامی است.");
        }
        if (value.codePointCount(0, value.length()) < MIN_LENGTH) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه باشد.");
        }
    }

    @Override
    public String toString() {
        return "NewPassword[hidden]";
    }
}
