package todo.service;

import todo.model.DomainException;
import todo.model.User;

/** The logged-in user of this program run; null user means guest. */
public final class Session {
    private User currentUser;

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User requireUser() {
        if (currentUser == null) {
            throw new DomainException("ابتدا وارد حساب خود شوید.");
        }
        return currentUser;
    }

    void start(User user) {
        currentUser = user;
    }

    void end() {
        currentUser = null;
    }
}
