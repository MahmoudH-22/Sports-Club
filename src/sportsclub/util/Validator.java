package sportsclub.util;

import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{8,15}$");

    private Validator() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone.trim()).matches();
    }

    public static String requireText(String text, String field) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(field + " cannot be empty");
        }
        return text.trim();
    }

    public static String requireEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Email is not valid, for example name@club.com");
        }
        return email.trim();
    }

    public static String requirePhone(String phone) {
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Phone must be 8 to 15 digits");
        }
        return phone.trim();
    }

    public static double requirePositive(double value, String field) {
        if (!(value > 0) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(field + " must be greater than zero");
        }
        return value;
    }

    public static double parsePositive(String text, String field) {
        double value;
        try {
            value = Double.parseDouble(requireText(text, field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number", e);
        }
        return requirePositive(value, field);
    }

    public static int parsePositiveInt(String text, String field) {
        int value;
        try {
            value = Integer.parseInt(requireText(text, field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number", e);
        }
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be greater than zero");
        }
        return value;
    }
}
