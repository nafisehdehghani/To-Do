package todo.repository;

import java.util.Optional;
import todo.model.PasswordHash;
import todo.model.User;
import todo.model.Username;

public interface UserRepository {
    /** Stores a new user and assigns a unique id. */
    User add(Username username, PasswordHash passwordHash);

    /** Empty means "no such user"; a data access failure would be an unchecked exception. */
    Optional<User> findByUsername(Username username);
}
