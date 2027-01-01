package todo.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import todo.model.PasswordHash;
import todo.model.User;
import todo.model.Username;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<Username, User> byUsername = new HashMap<>();
    private long nextId = 1;

    @Override
    public User add(Username username, PasswordHash passwordHash) {
        User user = new User(nextId++, username, passwordHash);
        byUsername.put(username, user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return Optional.ofNullable(byUsername.get(username));
    }
}
