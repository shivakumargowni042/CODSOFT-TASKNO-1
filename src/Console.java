import java.util.Scanner;

/**
 * Console.java
 * Shared UI helpers: ANSI colors, screen clearing, banners, and pauses.
 * Keeps the console output consistent and attractive across the app.
 */
public final class Console {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";

    private static final int HEADER_WIDTH = 40;

    private Console() {
    }

    /** Clears the terminal and moves the cursor to the top-left corner. */
    public static void clearScreen() {
        System.out.print("\u001B[2J\u001B[H");
    }

    /** Prints a centered banner with top/bottom bars in a distinct color. */
    public static void printHeader(String title) {
        System.out.println(BLUE + "=".repeat(HEADER_WIDTH));
        System.out.println(BOLD + CYAN + center(title));
        System.out.println(BLUE + "=".repeat(HEADER_WIDTH) + RESET);
    }

    /** Pauses until the user presses Enter. No-ops if input has ended. */
    public static void pause(Scanner scanner) {
        System.out.println();
        if (scanner.hasNextLine()) {
            System.out.print(YELLOW + "Press Enter to continue..." + RESET);
            scanner.nextLine();
        }
    }

    public static void success(String msg) {
        System.out.println(GREEN + msg + RESET);
    }

    public static void error(String msg) {
        System.out.println(RED + msg + RESET);
    }

    public static void warn(String msg) {
        System.out.println(YELLOW + msg + RESET);
    }

    public static void info(String msg) {
        System.out.println(CYAN + msg + RESET);
    }

    private static String center(String text) {
        int pad = (HEADER_WIDTH - text.length()) / 2;
        if (pad <= 0) {
            return text;
        }
        return " ".repeat(pad) + text + " ".repeat(HEADER_WIDTH - text.length() - pad);
    }
}