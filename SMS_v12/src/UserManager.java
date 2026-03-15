import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * UserManager.java — Singleton that handles all user-account operations.
 *
 * Persistence : ~/.sms_data/users_data.csv
 * CSV format  : username,password,role
 *
 * Default account (created automatically if the file is missing):
 *   admin,admin123,admin
 *
 * Thread-safety: all mutations are synchronised on the list.
 */
public class UserManager {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static UserManager instance;
    public  static UserManager get() {
        if (instance == null) instance = new UserManager();
        return instance;
    }

    // ── File path ─────────────────────────────────────────────────────────────
    private static final String DIR  = System.getProperty("user.home")
                                       + File.separator + ".sms_data";
    private static final String FILE = DIR + File.separator + "users_data.csv";

    // ── State ─────────────────────────────────────────────────────────────────
    private final List<User>     users     = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    // ── Constructor (private) ─────────────────────────────────────────────────
    private UserManager() {
        load();
        if (users.isEmpty()) {
            // Seed the default admin account
            users.add(new User("admin", "admin123", User.Role.ADMIN));
            saveQuiet();
        }
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /**
     * Attempt to log in.
     * @return the matching User, or null if credentials are wrong.
     */
    public User authenticate(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)
                    && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Add a new user.
     * @return true on success, false if username already taken.
     */
    public synchronized boolean addUser(User u) {
        if (findByUsername(u.getUsername()) != null) return false;
        users.add(u);
        saveQuiet();
        ActivityLog.get().log(ActivityLog.Type.ADD,
                "New user created: " + u.getUsername() + " [" + u.getRoleLabel() + "]");
        notify_();
        return true;
    }

    /** Delete a user (cannot delete the last admin). */
    public synchronized boolean deleteUser(String username) {
        User u = findByUsername(username);
        if (u == null) return false;
        if (u.isAdmin() && countAdmins() <= 1) return false; // keep at least one admin
        users.removeIf(x -> x.getUsername().equalsIgnoreCase(username));
        saveQuiet();
        ActivityLog.get().log(ActivityLog.Type.DELETE, "User deleted: " + username);
        notify_();
        return true;
    }

    /** Update username, password and/or role of an existing user. */
    public synchronized boolean updateUser(String oldUsername, String newUsername, String newPassword, User.Role newRole) {
        User u = findByUsername(oldUsername);
        if (u == null) return false;

        // If changing role from Admin to Student, ensure we don't demote the last admin
        if (u.isAdmin() && newRole == User.Role.STUDENT && countAdmins() <= 1) return false;

        // If changing username, check if new one exists
        if (!newUsername.equalsIgnoreCase(oldUsername)) {
            if (findByUsername(newUsername) != null) return false;
            u.setUsername(newUsername);
        }

        if (newPassword != null && !newPassword.isEmpty()) u.setPassword(newPassword);
        u.setRole(newRole);

        saveQuiet();
        ActivityLog.get().log(ActivityLog.Type.EDIT, "User updated: " + oldUsername + (newUsername.equals(oldUsername) ? "" : " -> " + newUsername));
        notify_();
        return true;
    }

    /** Find by username (case-insensitive). */
    public User findByUsername(String username) {
        for (User u : users)
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        return null;
    }

    /** Immutable snapshot of all users. */
    public List<User> getAllUsers() {
        return Collections.unmodifiableList(new ArrayList<>(users));
    }

    public int getTotalUsers()    { return users.size(); }
    public int countAdmins()      { int c=0; for(User u:users) if(u.isAdmin()) c++; return c; }
    public int countStudentRole() { return users.size() - countAdmins(); }

    /** Returns only users with ADMIN role. */
    public List<User> getAllAdmins() {
        List<User> list = new ArrayList<>();
        for (User u : users) if (u.isAdmin()) list.add(u);
        return Collections.unmodifiableList(list);
    }

    // ── Persistence ───────────────────────────────────────────────────────────
    private void load() {
        try {
            if (!Files.exists(Paths.get(FILE))) return;
            List<String> lines = Files.readAllLines(Paths.get(FILE), StandardCharsets.UTF_8);
            for (String line : lines) {
                User u = User.fromCsvLine(line);
                if (u != null && findByUsername(u.getUsername()) == null) users.add(u);
            }
        } catch (Exception e) {
            System.err.println("[UserManager] Load error: " + e.getMessage());
        }
    }

    public void save() throws IOException {
        Files.createDirectories(Paths.get(DIR));
        List<String> lines = new ArrayList<>();
        lines.add("# SMS User Accounts — format: username,password,role");
        for (User u : users) lines.add(u.toCsvLine());
        Files.write(Paths.get(FILE), lines, StandardCharsets.UTF_8);
    }

    private void saveQuiet() {
        try { save(); }
        catch (Exception e) { System.err.println("[UserManager] Save error: " + e.getMessage()); }
    }

    public static String getFilePath() { return FILE; }

    // ── Listeners ─────────────────────────────────────────────────────────────
    public void addChangeListener(Runnable r)    { listeners.add(r); }
    public void removeChangeListener(Runnable r) { listeners.remove(r); }
    private void notify_() { new ArrayList<>(listeners).forEach(Runnable::run); }
}
