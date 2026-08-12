import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * StudentManager.java
 * Contains all business logic: Add, View, Search, Update, Delete,
 * Statistics, Sorting, CSV Export and Delete All. Uses an ArrayList
 * to store records and persists them to a local data file.
 */
public class StudentManager {
    private static final String DATA_FILE = "students.txt";
    private static final String CSV_FILE = "students.csv";
    private static final double PASS_MARK = 40.0;
    private static final int MIN_AGE = 5;
    private static final int MAX_AGE = 150;
    private static final double MIN_MARKS = 0.0;
    private static final double MAX_MARKS = 100.0;
    private static final int[] TABLE_WIDTHS = {5, 15, 15, 8, 5, 6};

    private static final String TABLE_BORDER;
    private static final String TABLE_HEADER;

    static {
        StringBuilder sb = new StringBuilder("+");
        for (int w : TABLE_WIDTHS) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        TABLE_BORDER = sb.toString();
        TABLE_HEADER = String.format("| %-5s | %-15s | %-15s | %-8s | %-5s | %-6s |",
                "ID", "NAME", "COURSE", "MARKS", "GRADE", "STATUS");
    }

    private ArrayList<Student> students = new ArrayList<>();
    private Scanner scanner;

    public StudentManager(Scanner scanner) {
        this.scanner = scanner;
        loadFromFile();
    }

    // ---------- 1. Add Student ----------
    public void addStudent() {
        Console.clearScreen();
        Console.printHeader("ADD STUDENT");

        System.out.print("Enter Student ID: ");
        int id = readInt();

        if (id <= 0) {
            Console.error("Student ID must be a positive number.");
            Console.pause(scanner);
            return;
        }

        if (findStudentById(id) != null) {
            Console.error("A student with this ID already exists!");
            Console.pause(scanner);
            return;
        }

        System.out.print("Enter Name: ");
        String name = readNonEmpty("Name");

        System.out.print("Enter Age: ");
        int age = readIntInRange("Age", MIN_AGE, MAX_AGE);

        System.out.print("Enter Gender: ");
        String gender = readNonEmpty("Gender");

        System.out.print("Enter Course: ");
        String course = readNonEmpty("Course");

        System.out.print("Enter Email: ");
        String email = readNonEmpty("Email");
        while (!isValidEmail(email)) {
            Console.error("Invalid email format. Use name@example.com");
            System.out.print("Enter Email: ");
            email = readNonEmpty("Email");
        }

        System.out.print("Enter Phone Number: ");
        String phone = readNonEmpty("Phone Number");

        System.out.print("Enter Marks: ");
        double marks = readDoubleInRange("Marks", MIN_MARKS, MAX_MARKS);

        students.add(new Student(id, name, age, gender, course, email, phone, marks));
        saveToFile();

        Console.success("Student added successfully! Grade: " + gradeOf(marks));
        Console.pause(scanner);
    }

    // ---------- 2. View All Students ----------
    public void viewAllStudents() {
        Console.clearScreen();
        Console.printHeader("ALL STUDENTS");

        if (students.isEmpty()) {
            Console.warn("No student records found.");
            Console.pause(scanner);
            return;
        }

        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingInt(Student::getId));
        printTable(sorted);

        int passed = (int) students.stream().filter(Student::hasPassed).count();
        Console.info("Total: " + students.size() + " student(s) | Passed: " + passed
                + " | Failed: " + (students.size() - passed));
        Console.pause(scanner);
    }

    // ---------- 3. Search Student ----------
    public void searchStudent() {
        Console.clearScreen();
        Console.printHeader("SEARCH STUDENT");

        if (students.isEmpty()) {
            Console.warn("No student records found.");
            Console.pause(scanner);
            return;
        }

        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Name or Course");
        System.out.print("Enter choice: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                searchById();
                break;
            case "2":
                searchByKeyword();
                break;
            default:
                Console.error("Invalid search option.");
                Console.pause(scanner);
        }
    }

    private void searchById() {
        Console.printHeader("SEARCH BY ID");
        System.out.print("Enter Student ID to search: ");
        int id = readInt();

        Student student = findStudentById(id);
        if (student != null) {
            Console.success("Student Found:");
            student.displayDetails();
        } else {
            Console.error("Student Not Found!");
        }
        Console.pause(scanner);
    }

    private void searchByKeyword() {
        Console.printHeader("SEARCH BY NAME / COURSE");
        System.out.print("Enter name or course to search: ");
        String keyword = readNonEmpty("Name or Course").toLowerCase();

        ArrayList<Student> matches = new ArrayList<>();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(keyword)
                    || s.getCourse().toLowerCase().contains(keyword)) {
                matches.add(s);
            }
        }

        if (matches.isEmpty()) {
            Console.error("No students found matching \"" + keyword + "\".");
        } else {
            Console.success(matches.size() + " result(s) found:");
            printTable(matches);
        }
        Console.pause(scanner);
    }

    // ---------- 4. Update Student ----------
    public void updateStudent() {
        Console.clearScreen();
        Console.printHeader("UPDATE STUDENT");
        System.out.print("Enter Student ID to update: ");
        int id = readInt();

        Student student = findStudentById(id);
        if (student == null) {
            Console.error("Student Not Found!");
            Console.pause(scanner);
            return;
        }

        Console.info("Leave a field blank to keep the current value.");

        System.out.print("Enter New Name [" + student.getName() + "]: ");
        String name = readOptionalString("name");
        if (name != null && !name.isEmpty()) student.setName(name);

        System.out.print("Enter New Age [" + student.getAge() + "]: ");
        String ageInput = scanner.nextLine().trim();
        if (!ageInput.isEmpty()) {
            try {
                int newAge = Integer.parseInt(ageInput);
                if (newAge < MIN_AGE || newAge > MAX_AGE) {
                    Console.warn("Invalid age (must be between " + MIN_AGE + " and " + MAX_AGE + "), keeping current value.");
                } else {
                    student.setAge(newAge);
                }
            } catch (NumberFormatException e) {
                Console.warn("Invalid age entered, keeping current value.");
            }
        }

        System.out.print("Enter New Gender [" + student.getGender() + "]: ");
        String gender = readOptionalString("gender");
        if (gender != null && !gender.isEmpty()) student.setGender(gender);

        System.out.print("Enter New Course [" + student.getCourse() + "]: ");
        String course = readOptionalString("course");
        if (course != null && !course.isEmpty()) student.setCourse(course);

        System.out.print("Enter New Email [" + student.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) {
            if (email.contains("|")) {
                Console.warn("Character '|' is not allowed in email, keeping current value.");
            } else if (isValidEmail(email)) {
                student.setEmail(email);
            } else {
                Console.warn("Invalid email format, keeping current value.");
            }
        }

        System.out.print("Enter New Phone Number [" + student.getPhoneNumber() + "]: ");
        String phone = readOptionalString("phone number");
        if (phone != null && !phone.isEmpty()) student.setPhoneNumber(phone);

        System.out.print("Enter New Marks [" + student.getMarks() + "]: ");
        String marksInput = scanner.nextLine().trim();
        if (!marksInput.isEmpty()) {
            try {
                double newMarks = Double.parseDouble(marksInput);
                if (newMarks < MIN_MARKS || newMarks > MAX_MARKS) {
                    Console.warn("Invalid marks (must be between " + MIN_MARKS + " and " + MAX_MARKS + "), keeping current value.");
                } else {
                    student.setMarks(newMarks);
                }
            } catch (NumberFormatException e) {
                Console.warn("Invalid marks entered, keeping current value.");
            }
        }

        saveToFile();
        Console.success("Student record updated successfully! Grade: " + student.getGrade());
        Console.pause(scanner);
    }

    // ---------- 5. Delete Student ----------
    public void deleteStudent() {
        Console.clearScreen();
        Console.printHeader("DELETE STUDENT");
        System.out.print("Enter Student ID to delete: ");
        int id = readInt();

        Student student = findStudentById(id);
        if (student == null) {
            Console.error("Student Not Found!");
            Console.pause(scanner);
            return;
        }

        Console.success("Student Found:");
        student.displayDetails();

        System.out.print("Are you sure you want to delete this record? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("YES")) {
            students.remove(student);
            saveToFile();
            Console.success("Student record deleted successfully!");
        } else {
            Console.info("Deletion cancelled.");
        }
        Console.pause(scanner);
    }

    // ---------- 9. Delete All Records ----------
    public void deleteAllStudents() {
        Console.clearScreen();
        Console.printHeader("DELETE ALL RECORDS");

        if (students.isEmpty()) {
            Console.warn("No student records to delete.");
            Console.pause(scanner);
            return;
        }

        System.out.print(Console.RED + "This will permanently delete all " + students.size()
                + " record(s). Continue? (Y/N): " + Console.RESET);
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("YES")) {
            students.clear();
            saveToFile();
            Console.success("All student records deleted successfully!");
        } else {
            Console.info("Deletion cancelled.");
        }
        Console.pause(scanner);
    }

    // ---------- 6. Student Statistics ----------
    public void showStatistics() {
        Console.clearScreen();
        Console.printHeader("STUDENT STATISTICS");

        if (students.isEmpty()) {
            Console.warn("No student records found.");
            Console.pause(scanner);
            return;
        }

        double total = 0;
        double highest = -Double.MAX_VALUE;
        double lowest = Double.MAX_VALUE;
        int passed = 0;
        Map<String, double[]> courseStats = new LinkedHashMap<>();
        Map<String, Integer> genderCount = new LinkedHashMap<>();
        Map<String, Integer> gradeCount = new LinkedHashMap<>();

        for (Student s : students) {
            double marks = s.getMarks();
            total += marks;
            highest = Math.max(highest, marks);
            lowest = Math.min(lowest, marks);
            if (s.hasPassed()) passed++;

            double[] stats = courseStats.get(s.getCourse());
            if (stats == null) {
                stats = new double[]{0.0, 0.0, -Double.MAX_VALUE, Double.MAX_VALUE};
                courseStats.put(s.getCourse(), stats);
            }
            stats[0] += marks;
            stats[1]++;
            stats[2] = Math.max(stats[2], marks);
            stats[3] = Math.min(stats[3], marks);

            genderCount.merge(s.getGender(), 1, Integer::sum);
            gradeCount.merge(s.getGrade(), 1, Integer::sum);
        }

        double average = total / students.size();

        System.out.println(Console.BOLD + "  Overall:" + Console.RESET);
        System.out.printf("  Total Marks        : %.2f%n", total);
        System.out.println("  Number of Students : " + students.size());
        System.out.printf("  Average Marks      : %.2f%n", average);
        System.out.printf("  Highest Marks      : %.2f%n", highest);
        System.out.printf("  Lowest Marks       : %.2f%n", lowest);
        System.out.printf("  Pass Rate          : %d / %d (%.1f%%)%n",
                passed, students.size(), passed * 100.0 / students.size());

        System.out.println(Console.BOLD + "\n  Grade Distribution:" + Console.RESET);
        for (String g : new String[]{"A", "B", "C", "D", "F"}) {
            System.out.printf("  %-5s : %d student(s)%n", g, gradeCount.getOrDefault(g, 0));
        }

        System.out.println(Console.BOLD + "\n  Gender Breakdown:" + Console.RESET);
        for (Map.Entry<String, Integer> entry : genderCount.entrySet()) {
            System.out.printf("  %-10s : %d student(s)%n", entry.getKey(), entry.getValue());
        }

        System.out.println(Console.BOLD + "\n  Per-Course Statistics:" + Console.RESET);
        System.out.printf("  %-16s %-8s %-8s %-8s %-8s%n", "COURSE", "AVG", "HIGH", "LOW", "#STUDS");
        for (Map.Entry<String, double[]> entry : courseStats.entrySet()) {
            double[] stats = entry.getValue();
            System.out.printf("  %-16s %-8.2f %-8.2f %-8.2f %-8.0f%n",
                    entry.getKey(), stats[0] / stats[1], stats[2], stats[3], stats[1]);
        }

        Console.pause(scanner);
    }

    // ---------- 7. Sort Students ----------
    public void sortStudents() {
        Console.clearScreen();
        Console.printHeader("SORT STUDENTS");

        if (students.isEmpty()) {
            Console.warn("No student records found.");
            Console.pause(scanner);
            return;
        }

        System.out.println("  Sort by:");
        System.out.println("    1. ID (ascending)");
        System.out.println("    2. Name (A-Z)");
        System.out.println("    3. Age (ascending)");
        System.out.println("    4. Marks (highest first)");
        System.out.print("Enter choice: ");
        String choice = scanner.nextLine().trim();

        ArrayList<Student> sorted = new ArrayList<>(students);
        switch (choice) {
            case "1":
                sorted.sort(Comparator.comparingInt(Student::getId));
                break;
            case "2":
                sorted.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
                break;
            case "3":
                sorted.sort(Comparator.comparingInt(Student::getAge));
                break;
            case "4":
                sorted.sort(Comparator.comparingDouble(Student::getMarks).reversed());
                break;
            default:
                Console.error("Invalid sort option.");
                Console.pause(scanner);
                return;
        }

        printTable(sorted);
        Console.pause(scanner);
    }

    // ---------- 8. Export to CSV ----------
    public void exportCsv() {
        Console.clearScreen();
        Console.printHeader("EXPORT TO CSV");

        if (students.isEmpty()) {
            Console.warn("No student records to export.");
            Console.pause(scanner);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE))) {
            writer.write("ID,Name,Age,Gender,Course,Email,Phone,Marks,Grade,Status");
            writer.newLine();
            for (Student s : students) {
                writer.write(String.join(",",
                        escapeCsv(String.valueOf(s.getId())),
                        escapeCsv(s.getName()),
                        escapeCsv(String.valueOf(s.getAge())),
                        escapeCsv(s.getGender()),
                        escapeCsv(s.getCourse()),
                        escapeCsv(s.getEmail()),
                        escapeCsv(s.getPhoneNumber()),
                        escapeCsv(String.valueOf(s.getMarks())),
                        escapeCsv(s.getGrade()),
                        escapeCsv(s.hasPassed() ? "PASS" : "FAIL")));
                writer.newLine();
            }
            Console.success("Exported " + students.size() + " record(s) to " + CSV_FILE + ".");
        } catch (IOException e) {
            Console.error("Could not export CSV (" + e.getMessage() + ").");
        }
        Console.pause(scanner);
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ---------- Helper Methods ----------
    private Student findStudentById(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    private String gradeOf(double marks) {
        if (marks >= 90) return "A";
        if (marks >= 80) return "B";
        if (marks >= 70) return "C";
        if (marks >= PASS_MARK) return "D";
        return "F";
    }

    private void printTable(ArrayList<Student> list) {
        System.out.println(TABLE_BORDER);
        System.out.println(Console.BOLD + TABLE_HEADER + Console.RESET);
        System.out.println(TABLE_BORDER);
        for (Student s : list) {
            System.out.println(s.toTableRow());
        }
        System.out.println(TABLE_BORDER);
    }

    private String readNonEmpty(String fieldName) {
        while (true) {
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                System.out.print(fieldName + " cannot be empty. Enter " + fieldName + ": ");
            } else if (value.contains("|")) {
                Console.warn("Character '|' is not allowed in " + fieldName + ".");
                System.out.print("Enter " + fieldName + ": ");
            } else {
                return value;
            }
        }
    }

    private String readOptionalString(String fieldName) {
        String value = scanner.nextLine().trim();
        if (value.contains("|")) {
            Console.warn("Character '|' is not allowed in " + fieldName + ", keeping current value.");
            return null;
        }
        return value;
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, please try again: ");
            }
        }
    }

    private int readIntInRange(String fieldName, int min, int max) {
        while (true) {
            int value = readInt();
            if (value >= min && value <= max) {
                return value;
            }
            System.out.print(fieldName + " must be between " + min + " and " + max + ". Please re-enter " + fieldName + ": ");
        }
    }

    private double readDoubleInRange(String fieldName, double min, double max) {
        while (true) {
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.print(fieldName + " must be between " + min + " and " + max + ". Please re-enter " + fieldName + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, please try again: ");
            }
        }
    }

    private boolean isValidEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0 || at == email.length() - 1) return false;
        String domain = email.substring(at + 1);
        return domain.indexOf('.') > 0 && domain.indexOf('.') < domain.length() - 1
                && email.indexOf('@', at + 1) == -1;
    }

    // ---------- Persistence ----------
    private void loadFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    String[] parts = line.split("\\|");
                    if (parts.length != 8) continue;

                    int id = Integer.parseInt(parts[0]);
                    int age = Integer.parseInt(parts[2]);
                    double marks = Double.parseDouble(parts[7]);

                    if (id <= 0 || age < MIN_AGE || age > MAX_AGE
                            || marks < MIN_MARKS || marks > MAX_MARKS) {
                        continue;
                    }
                    if (findStudentById(id) != null) {
                        continue;
                    }

                    String name = parts[1];
                    String gender = parts[3];
                    String course = parts[4];
                    String email = parts[5];
                    String phone = parts[6];
                    students.add(new Student(id, name, age, gender, course, email, phone, marks));
                } catch (NumberFormatException e) {
                    // malformed line, skip it
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load previous data (" + e.getMessage() + "). Starting fresh.");
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Student s : students) {
                writer.write(s.getId() + "|" + s.getName() + "|" + s.getAge() + "|" + s.getGender()
                        + "|" + s.getCourse() + "|" + s.getEmail() + "|" + s.getPhoneNumber() + "|" + s.getMarks());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save data (" + e.getMessage() + ").");
        }
    }
}