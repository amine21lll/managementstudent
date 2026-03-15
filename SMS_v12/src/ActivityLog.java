import java.text.SimpleDateFormat;
import java.util.*;

/**
 * ActivityLog.java  — Tracks recent user actions.
 * Stores the last MAX_ENTRIES operations (add / edit / delete / login).
 * Each entry: type, description, timestamp.
 */
public class ActivityLog {

    public enum Type { ADD, EDIT, DELETE, LOGIN, EXPORT }

    public static class Entry {
        public final Type   type;
        public final String message;
        public final long   time;

        Entry(Type t, String msg) {
            this.type = t; this.message = msg; this.time = System.currentTimeMillis();
        }

        public String timeAgo() {
            long sec = (System.currentTimeMillis() - time) / 1000;
            if (sec < 60)   return "just now";
            if (sec < 3600) return (sec/60)   + "m ago";
            if (sec < 86400)return (sec/3600)  + "h ago";
            return new SimpleDateFormat("dd MMM").format(new Date(time));
        }

        /** Short timestamp string for display */
        public String timeStr() {
            return new SimpleDateFormat("HH:mm:ss").format(new Date(time));
        }

        /** Color associated with type */
        public java.awt.Color color() {
            switch(type) {
                case ADD:    return new java.awt.Color(16,185,129);
                case EDIT:   return new java.awt.Color(37,99,235);
                case DELETE: return new java.awt.Color(239,68,68);
                case LOGIN:  return new java.awt.Color(139,92,246);
                case EXPORT: return new java.awt.Color(245,158,11);
                default:     return java.awt.Color.GRAY;
            }
        }

        /** Single-letter icon */
        public String icon() {
            switch(type) {
                case ADD:    return "+";
                case EDIT:   return "~";
                case DELETE: return "x";
                case LOGIN:  return "L";
                case EXPORT: return "E";
                default:     return "?";
            }
        }
    }

    private static final int MAX_ENTRIES = 30;
    private static final ActivityLog INSTANCE = new ActivityLog();

    private final LinkedList<Entry> entries = new LinkedList<>();
    private final List<Runnable>    listeners = new ArrayList<>();

    private ActivityLog() {}
    public static ActivityLog get() { return INSTANCE; }

    public void log(Type type, String message) {
        entries.addFirst(new Entry(type, message));
        while (entries.size() > MAX_ENTRIES) entries.removeLast();
        notifyListeners();
    }

    public List<Entry> getEntries()         { return Collections.unmodifiableList(entries); }
    public List<Entry> getRecent(int n)     {
        return Collections.unmodifiableList(entries.subList(0, Math.min(n, entries.size())));
    }
    public void addListener(Runnable r)     { listeners.add(r); }
    public void removeListener(Runnable r)  { listeners.remove(r); }

    private void notifyListeners() {
        new ArrayList<>(listeners).forEach(Runnable::run);
    }
}
