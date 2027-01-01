package todo.service;

import todo.model.DomainException;
import todo.model.User;

/** The logged-in user of this program run; null user means guest. */
public final class Session implements UserSession {
    private User currentUser;

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    @Override
    public User requireUser() {
        if (currentUser == null) {
            throw new DomainException("ابتدا وارد حساب خود شوید.");
        }
        return currentUser;
    }

    @Override
    public void start(User user) {
        currentUser = user;
    }

    @Override
    public void end() {
        currentUser = null;
    }
}
