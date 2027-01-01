package com.todolist.model;

/** Shared normalisation of short texts: strip the edges, then check the length. */
final class TextRules {

    private TextRules() {
    }

    static String requireLength(String raw, int max, String label) {
        String text = raw == null ? "" : raw.strip();
        int length = text.codePointCount(0, text.length());
        if (length < 1 || length > max) {
            throw new DomainException(label + " must be between 1 and " + max + " characters.");
        }
        return text;
    }
}
