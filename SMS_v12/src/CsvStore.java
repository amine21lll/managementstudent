import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * CsvStore.java — Persistence for student records in a 9-column CSV format:
 * studentId,firstName,lastName,age,email,department,gpa,username,password
 */
public class CsvStore {

    private static final String FILE = "students_data.csv";

    // ── Load ──────────────────────────────────────────────────────────────────
    public static List<Student> load() {
        List<Student> result = new ArrayList<>();
        try {
            if (!Files.exists(Paths.get(FILE))) return result;
            List<String> lines = Files.readAllLines(Paths.get(FILE), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.trim().isEmpty() || line.startsWith("studentId,")) continue; // skip header
                String[] parts = line.split(",", -1);
                // Be a little lenient if old data is found, but expect 9 columns ideally.
                // We'll parse what we can and fill defaults if necessary.
                if (parts.length >= 6) { 
                    try {
                        String studentId = parts.length >= 9 ? parts[0].trim() : "Unknown";
                        String firstName = parts.length >= 9 ? parts[1].trim() : parts[0].trim();
                        String lastName  = parts.length >= 9 ? parts[2].trim() : "";
                        int age          = parts.length >= 9 ? Integer.parseInt(parts[3].trim()) : Integer.parseInt(parts[1].trim());
                        String email     = parts.length >= 9 ? parts[4].trim() : "Unknown";
                        
                        String dept      = parts.length >= 9 ? parts[5].trim() : parts[2].trim();
                        double gpa       = parts.length >= 9 ? Double.parseDouble(parts[6].trim()) : Double.parseDouble(parts[3].trim());
                        String user      = parts.length >= 9 ? parts[7].trim() : parts[4].trim();
                        String pass      = parts.length >= 9 ? parts[8].trim() : parts[5].trim();
                        
                        result.add(new Student(studentId, firstName, lastName, age, email, dept, gpa, user, pass));
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Exception e) {
            System.err.println("[CsvStore] Load error: " + e.getMessage());
        }
        return result;
    }

    // ── Save ──────────────────────────────────────────────────────────────────
    public static void save(List<Student> students) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("studentId,firstName,lastName,age,email,department,gpa,username,password");
        for (Student s : students) {
            lines.add(String.format(Locale.US, "%s,%s,%s,%d,%s,%s,%.2f,%s,%s",
                csvSafe(s.getId()), csvSafe(s.getFirstName()), csvSafe(s.getLastName()),
                s.getAge(), csvSafe(s.getEmail()), csvSafe(s.getDepartment()), 
                s.getGpa(), csvSafe(s.getUsername()), csvSafe(s.getPassword())
            ));
        }
        Files.write(Paths.get(FILE), lines, StandardCharsets.UTF_8);
    }

    private static String csvSafe(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    public static boolean dataFileExists() { return Files.exists(Paths.get(FILE)); }
    public static String getFilePath() { return new File(FILE).getAbsolutePath(); }
}
