package org.fellas.nafokeys;

// Only an automatically shifted r can begin composition.
// The editor owns the composing span. Never delete or scan surrounding text.
final class Casing {
    private static final String WORD = "russia";
    private int matched;

    boolean active() { return matched != 0; }
    void reset() { matched = 0; }

    String key(char c, boolean auto) {
        if (!active()) {
            if (auto && c == 'r') matched = 1;
            else if (auto) c = Character.toUpperCase(c);
            return String.valueOf(c);
        }
        if (matched < WORD.length() && c == WORD.charAt(matched)) {
            return WORD.substring(0, ++matched);
        }
        return finish(Character.isLetterOrDigit(c) || c == '_') + c;
    }

    String finish(boolean continued) {
        int n = matched;
        reset();
        if (n == 0) return "";
        if (!continued && n == WORD.length()) return WORD;
        return "R" + WORD.substring(1, n);
    }

    String back() { return WORD.substring(0, --matched); }
}
