import java.util.Scanner;

/**
 * Main.java
 * Entry point of the Student Management System console application.
 * Displays the menu and routes user choices to StudentManager methods.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentManager manager = new StudentManager(scanner);

        while (true) {
            Console.clearScreen();
            printMenu();
            System.out.print("Enter Choice: ");
            if (!scanner.hasNextLine()) {
                Console.info("Input stream ended. Exiting application. Goodbye!");
                scanner.close();
                return;
            }
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    manager.addStudent();
                    break;
                case "2":
                    manager.viewAllStudents();
                    break;
                case "3":
                    manager.searchStudent();
                    break;
                case "4":
                    manager.updateStudent();
                    break;
                case "5":
                    manager.deleteStudent();
                    break;
                case "6":
                    manager.showStatistics();
                    break;
                case "7":
                    manager.sortStudents();
                    break;
                case "8":
                    manager.exportCsv();
                    break;
                case "9":
                    manager.deleteAllStudents();
                    break;
                case "0":
                    Console.info("Exiting application. Goodbye!");
                    scanner.close();
                    return;
                default:
                    Console.error("Invalid choice! Please enter a number between 0 and 9.");
                    Console.pause(scanner);
            }
        }
    }

    private static void printMenu() {
        Console.printHeader("STUDENT MANAGEMENT SYSTEM");
        System.out.println("  1. Add Student");
        System.out.println("  2. View All Students");
        System.out.println("  3. Search Student");
        System.out.println("  4. Update Student");
        System.out.println("  5. Delete Student");
        System.out.println("  6. Student Statistics");
        System.out.println("  7. Sort Students");
        System.out.println("  8. Export to CSV");
        System.out.println("  9. Delete All Records");
        System.out.println("  0. Exit");
        System.out.println();
    }
}