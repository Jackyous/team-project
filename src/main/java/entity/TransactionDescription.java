package entity;

/** Shared description rules for recording transactions and the live character counter. */
public final class TransactionDescription {
    public static final int MAX_LENGTH = 200;

    private TransactionDescription() { }

    /** Treat Windows and Unix line endings alike; retain internal spaces and newlines. */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        int start = 0;
        int end = normalized.length();
        while (start < end && isWhitespace(normalized.codePointAt(start))) {
            start += Character.charCount(normalized.codePointAt(start));
        }
        while (start < end && isWhitespace(normalized.codePointBefore(end))) {
            end -= Character.charCount(normalized.codePointBefore(end));
        }
        return normalized.substring(start, end);
    }

    private static boolean isWhitespace(int codePoint) {
        return Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint);
    }

    public static int length(String text) {
        String normalized = normalize(text);
        return normalized.codePointCount(0, normalized.length());
    }

    public static String requireValid(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Please enter a description.");
        }
        if (normalized.codePointCount(0, normalized.length()) > MAX_LENGTH) {
            throw new IllegalArgumentException("Description must be 200 characters or fewer.");
        }
        return normalized;
    }
}
