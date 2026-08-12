/**
 * Student.java
 * Represents a single student record with all required fields.
 */
public class Student {
    private static final double PASS_MARK = 40.0;

    private int id;
    private String name;
    private int age;
    private String gender;
    private String course;
    private String email;
    private String phoneNumber;
    private double marks;

    public Student(int id, String name, int age, String gender, String course,
                   String email, String phoneNumber, double marks) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.course = course;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.marks = marks;
    }

    // ---------- Getters ----------
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getCourse() { return course; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public double getMarks() { return marks; }

    // ---------- Setters ----------
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setGender(String gender) { this.gender = gender; }
    public void setCourse(String course) { this.course = course; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setMarks(double marks) { this.marks = marks; }

    /**
     * Letter grade based on marks: A (90+), B (80+), C (70+), D (40+), F (fail).
     */
    public String getGrade() {
        if (marks >= 90) return "A";
        if (marks >= 80) return "B";
        if (marks >= 70) return "C";
        if (marks >= PASS_MARK) return "D";
        return "F";
    }

    /** True when the student scored at least the pass mark. */
    public boolean hasPassed() {
        return marks >= PASS_MARK;
    }

    /**
     * Prints the full details of this student in a readable format.
     */
    public void displayDetails() {
        System.out.println("+-------------------------------+");
        System.out.println("Student ID    : " + id);
        System.out.println("Name          : " + name);
        System.out.println("Age           : " + age);
        System.out.println("Gender        : " + gender);
        System.out.println("Course        : " + course);
        System.out.println("Email         : " + email);
        System.out.println("Phone Number  : " + phoneNumber);
        System.out.println("Marks         : " + marks);
        System.out.println("Grade         : " + getGrade());
        System.out.println("Status        : " + (hasPassed() ? "PASS" : "FAIL"));
        System.out.println("+-------------------------------+");
    }

    /**
     * Single-line format matching the bordered table header used in StudentManager.
     */
    public String toTableRow() {
        return String.format("| %-5d | %-15s | %-15s | %-8.2f | %-5s | %-6s |",
                id, name, course, marks, getGrade(), hasPassed() ? "PASS" : "FAIL");
    }
}