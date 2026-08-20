package com.sms.ui;

import com.sms.util.ValidationUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Robust input reader for console interactions that prevents crashes.
 */
public class InputValidator {
    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println(">> Error: Field cannot be blank. Please try again.");
        }
    }

    public String readOptionalString(String prompt, String defaultValue) {
        System.out.print(prompt + (defaultValue != null ? " [" + defaultValue + "]: " : ": "));
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        return input;
    }

    public String readEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = scanner.nextLine().trim();
            if (ValidationUtils.isValidEmail(email)) {
                return email;
            }
            System.out.println(">> Error: Invalid email format (e.g., student@university.edu). Please try again.");
        }
    }

    public String readPhone(String prompt) {
        while (true) {
            System.out.print(prompt);
            String phone = scanner.nextLine().trim();
            if (ValidationUtils.isValidPhone(phone)) {
                return phone;
            }
            System.out.println(">> Error: Invalid phone number format (e.g., +1-555-0199). Please try again.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf(">> Error: Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println(">> Error: Invalid number format. Please enter an integer.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(input);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf(">> Error: Please enter a value between %.2f and %.2f.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println(">> Error: Invalid number format. Please enter a decimal value.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (true) {
            System.out.print(prompt + " (YYYY-MM-DD): ");
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.out.println(">> Error: Invalid date format. Please use YYYY-MM-DD (e.g. 2003-05-15).");
            }
        }
    }

    public boolean readConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println(">> Please enter 'y' for yes or 'n' for no.");
        }
    }

    public <T extends Enum<T>> T readEnumChoice(String prompt, Class<T> enumClass) {
        T[] constants = enumClass.getEnumConstants();
        System.out.println(prompt);
        for (int i = 0; i < constants.length; i++) {
            System.out.printf("  [%d] %s%n", (i + 1), constants[i].name());
        }
        int choice = readInt("Select an option (1-" + constants.length + "): ", 1, constants.length);
        return constants[choice - 1];
    }
}
