package use_case.validation;

import java.math.BigDecimal;

/** Shared rules for money entered by a user, not for accumulated wallet balances. */
public final class MoneyInputValidator {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("50000.00");
    private static final int MAX_INPUT_LENGTH = 20;

    private MoneyInputValidator() {
        // Utility class.
    }

    public static BigDecimal parsePositive(String text, String fieldName) {
        return parse(text, fieldName, false);
    }

    public static BigDecimal parseNonNegative(String text, String fieldName) {
        return parse(text, fieldName, true);
    }

    /**
     * Accepts plain ASCII digits with an optional one- or two-digit fraction.
     * Validation happens before parsing, so extra decimals are never rounded away.
     */
    private static BigDecimal parse(String text, String fieldName, boolean allowZero) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        String amountText = text.strip();
        // Retain Record Transaction's existing guard before parsing pasted input.
        if (amountText.length() > MAX_INPUT_LENGTH) {
            throw new IllegalArgumentException(fieldName + " is too long.");
        }
        if (!amountText.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException(
                    fieldName + ": use a plain number with up to 2 decimal places.");
        }

        BigDecimal amount = new BigDecimal(amountText);
        if (!allowZero && amount.signum() == 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be " + MAX_AMOUNT.toPlainString() + " or less.");
        }
        return amount;
    }
}
