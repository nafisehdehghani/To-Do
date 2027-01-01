package todo;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;
import todo.cli.ConsoleUI;
import todo.repository.InMemoryTaskRepository;
import todo.repository.InMemoryTodoListRepository;
import todo.repository.InMemoryUserRepository;
import todo.service.AccountService;
import todo.service.PasswordHasher;
import todo.service.Session;
import todo.service.TaskService;
import todo.service.TodoListService;

/** Wires the objects together and starts the program. */
public final class Main {
    public static void main(String[] args) {
        Session session = new Session();
        AccountService accounts =
                new AccountService(new InMemoryUserRepository(), new PasswordHasher(), session);
        InMemoryTodoListRepository listRepository = new InMemoryTodoListRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();
        TodoListService lists = new TodoListService(listRepository, taskRepository, session);
        TaskService tasks = new TaskService(
                listRepository, taskRepository, session, Clock.systemDefaultZone());
        new ConsoleUI(new Scanner(System.in, StandardCharsets.UTF_8),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                accounts, lists, tasks, session).run();
    }
}
