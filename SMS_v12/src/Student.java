import java.util.*;

/**
 * Student.java
 *
 * Adheres to the 9-column data structure:
 * studentId,firstName,lastName,age,email,department,gpa,username,password
 */
public class Student {
    private String studentId;
    private String firstName;
    private String lastName;
    private int    age;
    private String email;
    private String department;
    private double gpa;
    private String username;
    private String password;

    public Student(String studentId, String firstName, String lastName, int age, 
                   String email, String department, double gpa, String username, String password) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName  = lastName;
        this.age       = age;
        this.email     = email;
        this.department = department;
        this.gpa       = gpa;
        this.username  = username;
        this.password  = password;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getId()          { return studentId; }
    public String getFirstName()   { return firstName; }
    public String getLastName()    { return lastName; }
    public int    getAge()         { return age; }
    public String getEmail()       { return email; }
    public String getDepartment()  { return department; }
    public double getGpa()         { return gpa; }
    public String getUsername()    { return username; }
    public String getPassword()    { return password; }

    // ── Computed / Compatibility ──────────────────────────────────────────────
    public String getName()        { return firstName + " " + lastName; }
    public String getFullName()    { return getName(); }
    public String getGrade()       { 
        if (gpa >= 4.0) return "A";
        else if (gpa >= 3.0) return "B";
        else if (gpa >= 2.0) return "C";
        else if (gpa >= 1.0) return "D";
        else return "F";
    }
    public boolean hasPhoto()      { return false; }
    public byte[] getPhotoData()   { return null; }
    public long getEnrolledAt()    { return 0; }
    public String getPhone()       { return ""; }
    public String getAddress()     { return ""; }
    public String getNotes()       { return ""; }
    public java.util.List<String> getGradeHistory() { return new ArrayList<>(); }
    public java.util.List<long[]> getGradeTimestamps() { return new ArrayList<>(); }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setId(String v)         { studentId = v; }
    public void setFirstName(String v)  { firstName = v; }
    public void setLastName(String v)   { lastName = v; }
    public void setAge(int v)           { age = v; }
    public void setEmail(String v)      { email = v; }
    public void setDepartment(String v) { department = v; }
    public void setGpa(double v)        { gpa = v; }
    public void setUsername(String v)   { username = v; }
    public void setPassword(String v)   { password = v; }
    
    // Ignored setters for compatibility
    public void setName(String v)       { /* handled by individual firstName/lastName now */ } 
    public void setPhotoData(byte[] v)  {} 
    public void setEnrolledAt(long v)   {} 
    public void setNotes(String v)      {}
 

    @Override public String toString() { return getName() + " [" + getGrade() + "]"; }
}
