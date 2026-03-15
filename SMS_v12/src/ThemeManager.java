import java.awt.Color;
import java.util.*;
import java.util.prefs.Preferences;

/**
 * ThemeManager.java  — Singleton light/dark mode manager.
 * Persists the user's last chosen theme across sessions via Java Preferences.
 */
public class ThemeManager {

    public enum Theme { LIGHT, DARK }

    private static final ThemeManager INSTANCE = new ThemeManager();
    private Theme current;
    private final List<Runnable> listeners = new ArrayList<>();
    private final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);

    private ThemeManager() {
        String saved = prefs.get("theme", "LIGHT");
        current = "DARK".equals(saved) ? Theme.DARK : Theme.LIGHT;
    }

    public static ThemeManager get() { return INSTANCE; }
    public Theme  getTheme()         { return current; }
    public boolean isDark()          { return current == Theme.DARK; }

    public void toggle() {
        current = isDark() ? Theme.LIGHT : Theme.DARK;
        prefs.put("theme", current.name());
        new ArrayList<>(listeners).forEach(Runnable::run);
    }

    public void setTheme(Theme t) {
        if (current != t) { current = t; prefs.put("theme", t.name()); new ArrayList<>(listeners).forEach(Runnable::run); }
    }

    public void addListener(Runnable r)    { listeners.add(r); }
    public void removeListener(Runnable r) { listeners.remove(r); }

    // ── Semantic colour tokens ─────────────────────────────────────────────────
    public Color bg()          { return isDark() ? new Color(15,  23, 42)  : new Color(248,250,252); }
    public Color card()        { return isDark() ? new Color(30,  41, 59)  : Color.WHITE; }
    public Color cardHover()   { return isDark() ? new Color(38,  50, 70)  : new Color(248,250,252); }
    public Color sidebar()     { return new Color(15, 23, 42); }      // always dark
    public Color sidebarHov()  { return new Color(30, 41, 59); }
    public Color border()      { return isDark() ? new Color(51,  65, 85)  : new Color(226,232,240); }
    public Color topBar()      { return isDark() ? new Color(30,  41, 59)  : Color.WHITE; }
    public Color textPri()     { return isDark() ? new Color(241,245,249)  : new Color(15,23,42); }
    public Color textSec()     { return isDark() ? new Color(148,163,184)  : new Color(100,116,139); }
    public Color textMuted()   { return isDark() ? new Color(100,116,139)  : new Color(148,163,184); }
    public Color inputBg()     { return isDark() ? new Color(51,  65, 85)  : Color.WHITE; }
    public Color inputBorder() { return isDark() ? new Color(71,  85,105)  : new Color(203,213,225); }
    public Color tableAlt()    { return isDark() ? new Color(36,  49, 68)  : new Color(248,250,252); }
    public Color tableHov()    { return isDark() ? new Color(44,  57, 76)  : new Color(239,246,255); }
    public Color tableSel()    { return isDark() ? new Color(37,  99,235)  : new Color(219,234,254); }
    public Color tableSelfg()  { return isDark() ? Color.WHITE              : new Color(15,23,42); }
    public Color success()     { return new Color(16, 185, 129); }
    public Color danger()      { return new Color(239, 68, 68); }
    public Color warning()     { return new Color(245, 158, 11); }
    public Color primary()     { return new Color(37, 99, 235); }
    public Color primaryDark() { return new Color(29, 78, 216); }
    public Color badge(ActivityLog.Type t) { return t.equals(ActivityLog.Type.ADD)?success():t.equals(ActivityLog.Type.DELETE)?danger():t.equals(ActivityLog.Type.EDIT)?primary():t.equals(ActivityLog.Type.EXPORT)?warning():new Color(139,92,246); }
}
