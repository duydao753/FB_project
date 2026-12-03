package com.bql.feedback.util;

import java.util.regex.Pattern;

// Chức năng làm sạch văn bản tự do (loại bỏ thẻ HTML/script để chống XSS)
public final class InputSanitizer {

    private static final Pattern SCRIPT_TAG = Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern STYLE_TAG = Pattern.compile("<style[^>]*>.*?</style>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern DANGEROUS_URI = Pattern.compile("(javascript|vbscript|data\\s*:\\s*text/html)\\s*:", Pattern.CASE_INSENSITIVE);

    private InputSanitizer() {
    }

    public static String sanitizePlainText(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = SCRIPT_TAG.matcher(input).replaceAll("");
        cleaned = STYLE_TAG.matcher(cleaned).replaceAll("");
        cleaned = HTML_TAG.matcher(cleaned).replaceAll("");
        cleaned = DANGEROUS_URI.matcher(cleaned).replaceAll("");
        return cleaned.trim();
    }

    public static String sanitizeNullable(String input) {
        String cleaned = sanitizePlainText(input);
        return (cleaned == null || cleaned.isEmpty()) ? null : cleaned;
    }
}
