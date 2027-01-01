package todo;

import java.time.*;
import java.util.List;
import todo.model.*;
import todo.repository.*;
import todo.service.*;

/** Acceptance checks for stories 1-12; no external test library needed. */
public final class StoryTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        Session session = new Session();
        InMemoryUserRepository users = new InMemoryUserRepository();
        InMemoryTodoListRepository listRepo = new InMemoryTodoListRepository();
        InMemoryTaskRepository tasks = new InMemoryTaskRepository();
        AccountService accounts = new AccountService(users, new PasswordHasher(), session);
        TodoListService lists = new TodoListService(listRepo, tasks, session);

        rejects("1: empty username", () -> accounts.register("   ", "password1"));
        rejects("1: empty password", () -> accounts.register("ali", ""));
        rejects("1: 7-char password", () -> accounts.register("ali", "1234567"));
        accounts.register("  ali  ", "12345678");
        check("1: username trimmed", users.findByUsername(new Username("ali")).isPresent());
        check("1: password hashed",
                !users.findByUsername(new Username("ali")).orElseThrow().passwordHash().value().contains("12345678"));
        rejects("1: duplicate after trim", () -> accounts.register("ali ", "abcdefgh"));

        rejects("2: wrong password", () -> accounts.login("ali", "wrongpass"));
        rejects("2: unknown user", () -> accounts.login("nobody", "12345678"));
        check("2: still guest", !session.isLoggedIn());
        accounts.login("ali", "12345678");
        check("2: logged in", session.isLoggedIn());

        check("5: no lists", lists.viewAll().isEmpty());
        rejects("4: blank name", () -> lists.create("   "));
        rejects("4: 41 chars", () -> lists.create("a".repeat(41)));
        long forty = lists.create("b".repeat(40)).id();
        long home = lists.create("  خانه  ").id();
        rejects("4: duplicate name", () -> lists.create("خانه"));
        check("5: empty list shows zero", lists.viewAll().size() == 2
                && lists.viewAll().get(1).name().equals("خانه")
                && lists.viewAll().get(1).pendingCount() == 0);

        TestClock clock = new TestClock();
        TaskService work = new TaskService(listRepo, tasks, session, clock);
        long first = work.add(home, "  خرید  ", Priority.LOW, null).id();
        work.setDone(first, true);
        rejects("6: finished task blocks delete", () -> lists.delete(home));
        long second = work.add(home, "خرید", Priority.HIGH, clock.today()).id();
        check("7: trimmed, duplicate title, unique ids",
                work.get(first).title().value().equals("خرید") && first != second);
        check("7: due today allowed", !work.get(second).done());
        rejects("7: blank title", () -> work.add(home, "  ", Priority.LOW, null));
        rejects("7: 81 chars", () -> work.add(home, "a".repeat(81), Priority.LOW, null));
        rejects("7: past date", () -> work.add(home, "x", Priority.LOW, clock.today().minusDays(1)));
        check("7: rejected adds stored nothing", work.viewList(home).size() == 2);
        check("8: empty list", work.viewList(forty).isEmpty());
        rejects("9: done task", () -> work.edit(first, "y", null, DueDateChange.keep()));
        Task before = work.get(second);
        rejects("9: one bad value rejects all", () -> work.edit(second, "new", Priority.LOW,
                DueDateChange.to(clock.today().minusDays(1))));
        check("9: unchanged", work.get(second).equals(before));
        rejects("10: same status", () -> work.setDone(second, false));
        check("5: counts pending only", lists.viewAll().get(1).pendingCount() == 1);
        lists.delete(forty);
        check("6: empty list deleted", lists.viewAll().size() == 1);
        rejects("6: unknown id", () -> lists.delete(999));

        long third = work.add(home, "b", Priority.LOW, clock.today()).id();
        long fourth = work.add(home, "a", Priority.LOW, clock.today().plusDays(1)).id();
        check("12: today is not overdue", work.viewOverdue().isEmpty());
        clock.advanceDays(5);
        check("12: oldest first, then id", work.viewOverdue().stream()
                .map(o -> o.task().id()).toList().equals(List.of(second, third, fourth)));
        check("12: list name", work.viewOverdue().get(0).listName().equals("خانه"));
        work.edit(second, "renamed", null, DueDateChange.keep());
        check("9: old deadline may stay", work.get(second).title().value().equals("renamed"));
        work.edit(second, null, null, DueDateChange.remove());
        check("9: deadline removed", work.get(second).dueDate() == null);
        work.setDone(third, true);
        check("12: done excluded", work.viewOverdue().size() == 1);
        work.setDone(third, false);
        check("10: undo, count updated", lists.viewAll().get(0).pendingCount() == 3);
        work.delete(first);
        work.delete(fourth);
        check("11: delete done and pending", work.viewList(home).size() == 2);

        accounts.logout();
        rejects("3: add task after logout", () -> work.add(home, "x", Priority.LOW, null));
        rejects("3: overdue after logout", work::viewOverdue);
        rejects("3: create after logout", () -> lists.create("x"));
        rejects("3: view after logout", lists::viewAll);
        rejects("3: delete after logout", () -> lists.delete(home));

        accounts.register("sara", "12345678");
        accounts.login("sara", "12345678");
        check("shared: other user's lists hidden", lists.viewAll().isEmpty());
        try {
            lists.delete(home);
            check("shared: foreign id", false);
        } catch (DomainException e) {
            check("shared: foreign id", e.getMessage().equals("مورد یافت نشد."));
        }
        rejects("shared: foreign task view", () -> work.viewList(home));
        rejects("shared: foreign task edit",
                () -> work.edit(second, "x", null, DueDateChange.keep()));
        rejects("shared: foreign task status", () -> work.setDone(second, true));
        rejects("shared: foreign task delete", () -> work.delete(second));
        check("shared: foreign overdue hidden", work.viewOverdue().isEmpty());
        check("shared: data unchanged", listRepo.findById(home).isPresent());
        lists.create("خانه");
        check("4: same name allowed for another user", lists.viewAll().size() == 1);

        System.out.println("passed=" + passed + " failed=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** A clock the tests can move forward. */
    private static final class TestClock extends Clock {
        private Instant now = Instant.parse("2027-01-01T12:00:00Z");

        LocalDate today() {
            return LocalDate.now(this);
        }

        void advanceDays(int days) {
            now = now.plus(Duration.ofDays(days));
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static void rejects(String name, Runnable action) {
        try {
            action.run();
            check(name, false);
        } catch (DomainException e) {
            check(name, true);
        }
    }
}
