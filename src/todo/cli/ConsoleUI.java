package todo.cli;

import todo.model.DomainException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import todo.model.Priority;
import todo.model.Task;
import todo.service.AccountService;
import todo.service.DueDateChange;
import todo.service.ListSummary;
import todo.service.OverdueTask;
import todo.service.TaskService;
import todo.service.TodoListService;
import todo.service.UserSession;

/** Reads commands and prints results; all rules live in the services. */
public final class ConsoleUI {
    private final Scanner in;
    private final PrintStream out;
    private final AccountService accounts;
    private final TodoListService lists;
    private final TaskService tasks;
    private final UserSession session;
    private boolean running = true;

    public ConsoleUI(Scanner in, PrintStream out, AccountService accounts,
                     TodoListService lists, TaskService tasks, UserSession session) {
        this.in = in;
        this.out = out;
        this.accounts = accounts;
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public void run() {
        while (running) {
            try {
                if (session.isLoggedIn()) {
                    userMenu();
                } else {
                    guestMenu();
                }
            } catch (DomainException e) {
                out.println("خطا: " + e.getMessage());
            } catch (EndOfInput e) {
                running = false;
            }
        }
    }

    private void guestMenu() {
        out.println("\n1) ثبت‌نام  2) ورود  0) پایان برنامه");
        switch (choice()) {
            case "1" -> {
                accounts.register(ask("نام کاربری: "), ask("رمز عبور: "));
                out.println("حساب ساخته شد.");
            }
            case "2" -> {
                accounts.login(ask("نام کاربری: "), ask("رمز عبور: "));
                out.println("وارد شدید.");
            }
            case "0" -> running = false;
            default -> out.println("گزینه نامعتبر است.");
        }
    }

    private void userMenu() {
        out.println("""

                1) ایجاد فهرست      2) مشاهده فهرست‌ها    3) حذف فهرست
                4) افزودن کار       5) کارهای یک فهرست    6) ویرایش کار
                7) تغییر وضعیت کار  8) حذف کار            9) کارهای عقب‌افتاده
                10) خروج از حساب    0) پایان برنامه""");
        switch (choice()) {
            case "1" -> {
                long id = lists.create(ask("نام فهرست: ")).id();
                out.println("فهرست با شناسه " + id + " ساخته شد.");
            }
            case "2" -> showLists();
            case "3" -> {
                lists.delete(askId("شناسه فهرست: "));
                out.println("فهرست حذف شد.");
            }
            case "4" -> addTask();
            case "5" -> showTasks();
            case "6" -> editTask();
            case "7" -> changeStatus();
            case "8" -> deleteTask();
            case "9" -> showOverdue();
            case "10" -> {
                accounts.logout();
                out.println("از حساب خارج شدید.");
            }
            case "0" -> running = false;
            default -> out.println("گزینه نامعتبر است.");
        }
    }

    private void showLists() {
        List<ListSummary> all = lists.viewAll();
        if (all.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (ListSummary s : all) {
            out.println("شناسه: " + s.id() + " | نام: " + s.name()
                    + " | کارهای باقی‌مانده: " + s.pendingCount());
        }
    }

    private void addTask() {
        long listId = askId("شناسه فهرست: ");
        tasks.viewList(listId); // reject a wrong id before asking for the details
        String title = ask("عنوان: ");
        Priority priority = parsePriority(ask("اولویت (1=کم، 2=متوسط، 3=زیاد): "));
        String date = ask("مهلت YYYY-MM-DD (خالی = بدون مهلت): ").strip();
        long id = tasks.add(listId, title, priority,
                date.isEmpty() ? null : parseDate(date)).id();
        out.println("کار با شناسه " + id + " اضافه شد.");
    }

    private void showTasks() {
        List<Task> all = tasks.viewList(askId("شناسه فهرست: "));
        if (all.isEmpty()) {
            out.println("این فهرست کاری ندارد.");
            return;
        }
        all.forEach(t -> out.println(describe(t)));
    }

    private void editTask() {
        long id = askId("شناسه کار: ");
        tasks.requireEditable(id);
        out.println("برای حفظ مقدار فعلی، Enter بزنید.");
        String title = ask("عنوان جدید: ");
        String priority = ask("اولویت جدید (1=کم، 2=متوسط، 3=زیاد): ").strip();
        String date = ask("مهلت جدید YYYY-MM-DD (- = حذف مهلت): ").strip();
        DueDateChange due = switch (date) {
            case "" -> DueDateChange.keep();
            case "-" -> DueDateChange.remove();
            default -> DueDateChange.to(parseDate(date));
        };
        tasks.edit(id, title.isEmpty() ? null : title,
                priority.isEmpty() ? null : parsePriority(priority), due);
        out.println("کار ویرایش شد.");
    }

    private void changeStatus() {
        long id = askId("شناسه کار: ");
        tasks.get(id);
        String answer = latinDigits(ask("وضعیت جدید (1=انجام‌شده، 2=انجام‌نشده): ").strip());
        if (!answer.equals("1") && !answer.equals("2")) {
            throw new DomainException("وضعیت نامعتبر است.");
        }
        tasks.setDone(id, answer.equals("1"));
        out.println("وضعیت تغییر کرد.");
    }

    private void deleteTask() {
        long id = askId("شناسه کار: ");
        Task task = tasks.get(id);
        String answer = ask("کار «" + task.title().value() + "» حذف شود؟ (y/n): ").strip();
        if (answer.equalsIgnoreCase("y") || answer.equals("بله")) {
            tasks.delete(id);
            out.println("کار حذف شد.");
        } else {
            out.println("حذف لغو شد.");
        }
    }

    private void showOverdue() {
        List<OverdueTask> all = tasks.viewOverdue();
        if (all.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        all.forEach(o -> out.println("فهرست: " + o.listName() + " | " + describe(o.task())));
    }

    private static String describe(Task t) {
        String priority = switch (t.priority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        return "شناسه: " + t.id() + " | عنوان: " + t.title().value() + " | اولویت: " + priority
                + " | مهلت: " + (t.dueDate() == null ? "بدون مهلت" : t.dueDate().date().toString())
                + " | وضعیت: " + (t.done() ? "انجام‌شده" : "انجام‌نشده");
    }

    private static Priority parsePriority(String text) {
        return switch (latinDigits(text.strip())) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new DomainException("اولویت نامعتبر است.");
        };
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(latinDigits(text));
        } catch (DateTimeParseException e) {
            throw new DomainException("تاریخ نامعتبر است. قالب درست: YYYY-MM-DD (میلادی).");
        }
    }

    /** Turns Persian and Arabic digits into 0-9. */
    private static String latinDigits(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }

    /** Menu choice; Persian and Arabic digits are accepted too. */
    private String choice() {
        return latinDigits(ask("> ").strip());
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(latinDigits(ask(prompt).strip()));
        } catch (NumberFormatException e) {
            throw new DomainException("مورد یافت نشد.");
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        if (!in.hasNextLine()) {
            throw new EndOfInput();
        }
        return in.nextLine();
    }

    private static final class EndOfInput extends RuntimeException { }
}
