/**
 * User.java — Model for a system account.
 *
 * Fields  : username, password (plain-text in CSV), role
 * Roles   : ADMIN  → full access (add students, manage users, export)
 *           STUDENT → read-only (dashboard + statistics only)
 */
public class User {

    public enum Role { ADMIN, STUDENT }

    private String username;
    private String password;
    private Role   role;

    // ── Constructor ───────────────────────────────────────────────────────────
    public User(String username, String password, Role role) {
        this.username = username.trim();
        this.password = password;
        this.role     = role;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getUsername()   { return username; }
    public String getPassword()   { return password; }
    public Role   getRole()       { return role; }
    public boolean isAdmin()      { return role == Role.ADMIN; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setUsername(String u) { username = u.trim(); }
    public void setPassword(String p) { password = p; }
    public void setRole(Role r)       { role = r; }

    // ── CSV helpers ───────────────────────────────────────────────────────────
    /** Returns a CSV line: username,password,role */
    public String toCsvLine() {
        return csvSafe(username) + "," + csvSafe(password) + "," + role.name().toLowerCase();
    }

    /** Parse one CSV line → User.  Returns null on bad format. */
    public static User fromCsvLine(String line) {
        if (line == null || line.trim().isEmpty() || line.startsWith("#")) return null;
        String[] p = line.split(",", -1);
        if (p.length < 3) return null;
        String uname = p[0].trim();
        String pwd   = p[1].trim();
        String roleS = p[2].trim().toUpperCase();
        if (uname.isEmpty() || pwd.isEmpty()) return null;
        Role r;
        try { r = Role.valueOf(roleS); }
        catch (IllegalArgumentException e) { r = Role.STUDENT; } // default to student
        return new User(uname, pwd, r);
    }

    private static String csvSafe(String s) {
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }

    // ── Display label ─────────────────────────────────────────────────────────
    public String getRoleLabel()  { return isAdmin() ? "Admin" : "Student"; }

    @Override public String toString() { return username + " [" + getRoleLabel() + "]"; }
}
