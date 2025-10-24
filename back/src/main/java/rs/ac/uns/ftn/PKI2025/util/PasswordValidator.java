package rs.ac.uns.ftn.PKI2025.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PasswordValidator {

    private static final Pattern UPPER = Pattern.compile("[A-Z]");
    private static final Pattern LOWER = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL = Pattern.compile("[^A-Za-z0-9]");

    // Optional: add common password blacklist
    private static final List<String> COMMON_PASSWORDS = List.of(
            "123456", "password", "123456789", "qwerty", "12345678", "111111", "123123"
    );

    public static List<String> validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.length() < 8) {
            errors.add("Password must be at least 8 characters long.");
        }

        if (password.length() > 128) {
            errors.add("Password must not exceed 128 characters.");
        }

        if (!LOWER.matcher(password).find()) errors.add("Password must contain a lowercase letter.");
        if (!UPPER.matcher(password).find()) errors.add("Password must contain an uppercase letter.");
        if (!DIGIT.matcher(password).find()) errors.add("Password must contain a digit.");
        if (!SPECIAL.matcher(password).find()) errors.add("Password must contain a special character.");

        // Optional: check against common passwords
        if (COMMON_PASSWORDS.contains(password.toLowerCase())) {
            errors.add("Password is too common and easily guessable.");
        }

        return errors;
    }

    public static String strengthLabel(String password) {
        int score = 0;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;
        if (UPPER.matcher(password).find()) score++;
        if (LOWER.matcher(password).find()) score++;
        if (DIGIT.matcher(password).find()) score++;
        if (SPECIAL.matcher(password).find()) score++;

        if (score <= 2) return "WEAK";
        if (score <= 4) return "MEDIUM";
        return "STRONG";
    }
}
