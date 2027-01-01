package todo.service;

import todo.model.NewPassword;
import todo.model.PasswordHash;

/** Policy used to create and verify stored password hashes. */
public interface PasswordHashing {
    PasswordHash hash(NewPassword newPassword);

    boolean matches(String password, PasswordHash stored);
}
