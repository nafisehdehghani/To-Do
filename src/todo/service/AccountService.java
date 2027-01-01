package todo.service;

import todo.model.DomainException;
import todo.model.NewPassword;
import todo.model.User;
import todo.model.Username;
import todo.repository.UserRepository;

/** Stories 1-3: register, log in, log out. */
public final class AccountService {
    private final UserRepository users;
    private final PasswordHashing hasher;
    private final UserSession session;

    public AccountService(UserRepository users, PasswordHashing hasher, UserSession session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public void register(String username, String password) {
        Username name = new Username(username);
        NewPassword newPassword = new NewPassword(password);
        if (users.findByUsername(name).isPresent()) {
            throw new DomainException("این نام کاربری قبلاً ثبت شده است.");
        }
        users.add(name, hasher.hash(newPassword));
    }

    /** On failure the caller stays a guest. */
    public void login(String username, String password) {
        if (session.isLoggedIn()) {
            throw new DomainException("ابتدا از حساب فعلی خارج شوید.");
        }
        // One message for every failure, so existing usernames are not revealed.
        DomainException wrong = new DomainException("نام کاربری یا رمز عبور نادرست است.");
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw wrong;
        }
        User user = users.findByUsername(new Username(username))
                .filter(u -> hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> wrong);
        session.start(user);
    }

    public void logout() {
        session.requireUser();
        session.end();
    }
}
