import java.util.*;
import java.io.*;

/**
 * StudentManager.java  — Service layer (MVC: Controller/Model)
 *
 * Manages the student list with:
 *   - Full CRUD operations
 *   - JSON auto-save / auto-load (via JsonStore)
 *   - Activity logging
 *   - Statistics calculations
 */
public class StudentManager {

    private final List<Student>  list      = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    // ── Constructor: load from CSV, seed demo data if first run ──────────────
    public StudentManager() {
        if (CsvStore.dataFileExists()) {
            list.addAll(CsvStore.load());
        }
        if (list.isEmpty()) {
            seedDemoData();
            saveQuiet();
        }
        ActivityLog.get().log(ActivityLog.Type.LOGIN, "Application started — " + list.size() + " students loaded");
    }

    private void seedDemoData() {
        String[][] demo = {
            {"S001", "Amine",  "Bennani", "21", "amine@mail.com", "Computer Science", "3.6", "amine", "123456" },
            {"S002", "Sara",   "Karim",   "20", "sara@mail.com", "Mathematics",             "3.8", "sara",  "123456" }
        };
        for (String[] d : demo)
            list.add(new Student(d[0], d[1], d[2], Integer.parseInt(d[3]), d[4], d[5], Double.parseDouble(d[6]), d[7], d[8]));
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────
    public boolean addStudent(Student s) {
        if (findById(s.getId()) != null) return false;
        list.add(s);
        saveQuiet();
        ActivityLog.get().log(ActivityLog.Type.ADD,
            "Added student: " + s.getFullName() + " [" + s.getId() + "]");
        notifyListeners();
        return true;
    }

    public boolean updateStudent(Student u) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equalsIgnoreCase(u.getId())) {
                list.set(i, u);
                saveQuiet();
                ActivityLog.get().log(ActivityLog.Type.EDIT,
                    "Updated student: " + u.getFullName() + " [" + u.getId() + "]");
                notifyListeners();
                return true;
            }
        }
        return false;
    }

    public boolean deleteStudent(String id) {
        Student s = findById(id);
        if (s == null) return false;
        list.removeIf(st -> st.getId().equalsIgnoreCase(id));
        saveQuiet();
        ActivityLog.get().log(ActivityLog.Type.DELETE,
            "Deleted student: " + s.getFullName() + " [" + id + "]");
        notifyListeners();
        return true;
    }

    public List<Student> getAllStudents() { return Collections.unmodifiableList(list); }

    public Student findById(String id) {
        for (Student s : list) if (s.getId().equalsIgnoreCase(id)) return s;
        return null;
    }

    // ── Search ────────────────────────────────────────────────────────────────
    public List<Student> search(String query) {
        if (query == null || query.trim().isEmpty()) return getAllStudents();
        String q = query.trim().toLowerCase();
        List<Student> results = new ArrayList<>();
        for (Student s : list) {
            if (s.getId().toLowerCase().contains(q)
             || s.getName().toLowerCase().contains(q)
             || s.getDepartment().toLowerCase().contains(q)
             || s.getUsername().toLowerCase().contains(q)
             || s.getGrade().toLowerCase().contains(q)) {
                results.add(s);
            }
        }
        return results;
    }

    // ── Statistics ────────────────────────────────────────────────────────────
    public int    getTotalStudents() { return list.size(); }

    public int    getAGradeCount() {
        int c = 0;
        for (Student s : list) if (s.getGrade().startsWith("A")) c++;
        return c;
    }

    public double getAverageGpa() {
        if (list.isEmpty()) return 0;
        double sum = 0;
        for (Student s : list) sum += s.getGpa();
        return sum / list.size();
    }

    public double getAverageAge() {
        if (list.isEmpty()) return 0;
        int sum = 0;
        for (Student s : list) sum += s.getAge();
        return (double) sum / list.size();
    }

    public Student getTopStudent() {
        if (list.isEmpty()) return null;
        Student top = list.get(0);
        for (Student s : list)
            if (s.getGpa() > top.getGpa()) top = s;
        return top;
    }

    public Student getWorstStudent() {
        if (list.isEmpty()) return null;
        Student worst = list.get(0);
        for (Student s : list)
            if (s.getGpa() < worst.getGpa()) worst = s;
        return worst;
    }

    public int countGrade(String prefix) {
        int c = 0;
        for (Student s : list)
            if (s.getGrade().toUpperCase().startsWith(prefix.toUpperCase())) c++;
        return c;
    }

    /** Grade distribution as map: "A" -> count, "B" -> count … */
    public Map<String,Integer> getGradeDistribution() {
        Map<String,Integer> m = new LinkedHashMap<>();
        for (String g : new String[]{"A","B","C","D","F"})
            m.put(g, countGrade(g));
        return m;
    }

    /** Age distribution: key = "18-19", "20-21", "22-23", "24+" */
    public Map<String,Integer> getAgeDistribution() {
        Map<String,Integer> m = new LinkedHashMap<>();
        m.put("<=18", 0); m.put("19-20", 0); m.put("21-22", 0); m.put("23+", 0);
        for (Student s : list) {
            int a = s.getAge();
            if      (a <= 18) m.put("<=18",  m.get("<=18")+1);
            else if (a <= 20) m.put("19-20", m.get("19-20")+1);
            else if (a <= 22) m.put("21-22", m.get("21-22")+1);
            else              m.put("23+",   m.get("23+")+1);
        }
        return m;
    }

    // ── GPA lookup (static — used by Student too) ─────────────────────────────
    public static double gradeGpa(String g) {
        if (g == null) return 0;
        switch (g.trim().toUpperCase()) {
            case "A+": return 4.3; case "A": return 4.0; case "A-": return 3.7;
            case "B+": return 3.3; case "B": return 3.0; case "B-": return 2.7;
            case "C+": return 2.3; case "C": return 2.0; case "C-": return 1.7;
            case "D":  return 1.0; case "F": return 0.0;
            default:   return 0.0;
        }
    }

    // ── Persistence ───────────────────────────────────────────────────────────
    public void save() throws java.io.IOException { CsvStore.save(list); }
    private void saveQuiet() {
        try { CsvStore.save(list); }
        catch (Exception e) { System.err.println("[StudentManager] Save error: " + e.getMessage()); }
    }

    // ── Change listeners ──────────────────────────────────────────────────────
    public void addChangeListener(Runnable r)    { listeners.add(r); }
    public void removeChangeListener(Runnable r) { listeners.remove(r); }
    private void notifyListeners() {
        new ArrayList<>(listeners).forEach(Runnable::run);
    }
}
