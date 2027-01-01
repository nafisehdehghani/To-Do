package todo.service;

import todo.model.User;

/** Abstraction for the current authenticated user. */
public interface UserSession {
    boolean isLoggedIn();

    User requireUser();

    void start(User user);

    void end();
}
