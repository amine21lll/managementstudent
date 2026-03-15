import java.io.File;

public class TestFlow {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Test Flow...");

        // 1. Check Admin login
        User admin = UserManager.get().authenticate("admin", "admin123");
        if (admin != null && admin.isAdmin()) {
            System.out.println("[PASS] Admin authenticated successfully.");
        } else {
            System.out.println("[FAIL] Admin authentication failed.");
        }

        // 2. Add Student
        StudentManager mgr = new StudentManager();
        Student s = new Student("S111", "Alice", "Smith", 20, "alice@mail.com", "CS", 3.8, "alice20", "pass123");
        if (mgr.addStudent(s)) {
            System.out.println("[PASS] Student Alice added successfully.");
        } else {
            System.out.println("[FAIL] Failed to add Student Alice.");
        }
        
        // Save the students
        mgr.save();

        // 3. Test Student Login logic (from LoginForm.java)
        Student studentAuth = null;
        for (Student st : mgr.getAllStudents()) {
            if (st.getUsername() != null && st.getPassword() != null &&
                st.getUsername().equalsIgnoreCase("alice20") && st.getPassword().equals("pass123")) {
                studentAuth = st;
                break;
            }
        }

        if (studentAuth != null) {
            System.out.println("[PASS] Student Alice authenticated successfully.");
            System.out.println("       Name: " + studentAuth.getName());
            System.out.println("       GPA: " + studentAuth.getGpa());
        } else {
            System.out.println("[FAIL] Student Alice authentication failed.");
        }

        System.out.println("Test Flow finished.");
    }
}
