package com.supermarket;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Helper utility for safe, validated console input reading using Scanner.
 */
public final class InputUtil {
    private InputUtil() {
    }

    /**
     * Reads a non-empty trimmed line of text.
     */
    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    /**
     * Reads a trimmed line of text that may be empty (useful for optional updates).
     */
    public static String readOptionalString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads an integer within [min, max], re-prompting on invalid numbers or out-of-range values.
     */
    public static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value < min || value > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads a non-negative integer (>= 0).
     */
    public static int readNonNegativeInt(Scanner scanner, String prompt) {
        return readIntInRange(scanner, prompt, 0, Integer.MAX_VALUE);
    }

    /**
     * Reads a positive integer (>= 1).
     */
    public static int readPositiveInt(Scanner scanner, String prompt) {
        return readIntInRange(scanner, prompt, 1, Integer.MAX_VALUE);
    }

    /**
     * Reads a strictly positive monetary amount (> 0) with up to 2 decimal places.
     */
    public static BigDecimal readPositivePrice(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                BigDecimal value = new BigDecimal(raw);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Price must be greater than 0.");
                    continue;
                }
                if (value.scale() > 2) {
                    System.out.println("Price cannot have more than 2 decimal places.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid price format. Please enter a valid decimal number (e.g., 49.99).");
            }
        }
    }

    /**
     * Prompts for a yes/no confirmation and returns true for yes.
     */
    public static boolean readConfirmation(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if ("y".equals(answer) || "yes".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "no".equals(answer)) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }
}
