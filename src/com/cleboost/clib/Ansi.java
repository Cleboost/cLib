package com.cleboost.clib;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Utility class providing ANSI escape code constants for terminal text colors,
 * background colors, and text styles, along with helper methods for formatting
 * and stripping ANSI sequences.
 *
 * <pre>{@code
 * System.out.println(Ansi.GREEN + "Success!" + Ansi.RESET);
 * System.out.println(Ansi.colorize("Error", Ansi.BOLD, Ansi.RED));
 * }</pre>
 */
public final class Ansi {

    /** Resets all terminal colors and text attributes to their defaults. */
    public static final String RESET = "\u001B[0m";

    // --- Text styles ---

    /** Enables bold or increased intensity text. */
    public static final String BOLD = "\u001B[1m";
    /** Enables faint or decreased intensity text. */
    public static final String DIM = "\u001B[2m";
    /** Enables italic text (terminal-dependent). */
    public static final String ITALIC = "\u001B[3m";
    /** Enables underlined text. */
    public static final String UNDERLINE = "\u001B[4m";
    /** Enables blinking text (terminal-dependent). */
    public static final String BLINK = "\u001B[5m";
    /** Swaps foreground and background colors. */
    public static final String REVERSE = "\u001B[7m";
    /** Enables strikethrough text (terminal-dependent). */
    public static final String STRIKETHROUGH = "\u001B[9m";

    // --- Standard foreground colors ---

    /** Standard black foreground color. */
    public static final String BLACK = "\u001B[30m";
    /** Standard red foreground color. */
    public static final String RED = "\u001B[31m";
    /** Standard green foreground color. */
    public static final String GREEN = "\u001B[32m";
    /** Standard yellow foreground color. */
    public static final String YELLOW = "\u001B[33m";
    /** Standard blue foreground color. */
    public static final String BLUE = "\u001B[34m";
    /** Standard magenta foreground color. */
    public static final String MAGENTA = "\u001B[35m";
    /** Standard cyan foreground color. */
    public static final String CYAN = "\u001B[36m";
    /** Standard white foreground color. */
    public static final String WHITE = "\u001B[37m";

    // --- Bright foreground colors ---

    /** Bright black (gray) foreground color. */
    public static final String GRAY = "\u001B[90m";
    /** Bright black foreground color (alias of {@link #GRAY}). */
    public static final String BRIGHT_BLACK = "\u001B[90m";
    /** Bright red foreground color. */
    public static final String BRIGHT_RED = "\u001B[91m";
    /** Bright green foreground color. */
    public static final String BRIGHT_GREEN = "\u001B[92m";
    /** Bright yellow foreground color. */
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    /** Bright blue foreground color. */
    public static final String BRIGHT_BLUE = "\u001B[94m";
    /** Bright magenta foreground color. */
    public static final String BRIGHT_MAGENTA = "\u001B[95m";
    /** Bright cyan foreground color. */
    public static final String BRIGHT_CYAN = "\u001B[96m";
    /** Bright white foreground color. */
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // --- Standard background colors ---

    /** Standard black background color. */
    public static final String BG_BLACK = "\u001B[40m";
    /** Standard red background color. */
    public static final String BG_RED = "\u001B[41m";
    /** Standard green background color. */
    public static final String BG_GREEN = "\u001B[42m";
    /** Standard yellow background color. */
    public static final String BG_YELLOW = "\u001B[43m";
    /** Standard blue background color. */
    public static final String BG_BLUE = "\u001B[44m";
    /** Standard magenta background color. */
    public static final String BG_MAGENTA = "\u001B[45m";
    /** Standard cyan background color. */
    public static final String BG_CYAN = "\u001B[46m";
    /** Standard white background color. */
    public static final String BG_WHITE = "\u001B[47m";

    // --- Bright background colors ---

    /** Bright black (gray) background color. */
    public static final String BG_BRIGHT_BLACK = "\u001B[100m";
    /** Bright red background color. */
    public static final String BG_BRIGHT_RED = "\u001B[101m";
    /** Bright green background color. */
    public static final String BG_BRIGHT_GREEN = "\u001B[102m";
    /** Bright yellow background color. */
    public static final String BG_BRIGHT_YELLOW = "\u001B[103m";
    /** Bright blue background color. */
    public static final String BG_BRIGHT_BLUE = "\u001B[104m";
    /** Bright magenta background color. */
    public static final String BG_BRIGHT_MAGENTA = "\u001B[105m";
    /** Bright cyan background color. */
    public static final String BG_BRIGHT_CYAN = "\u001B[106m";
    /** Bright white background color. */
    public static final String BG_BRIGHT_WHITE = "\u001B[107m";

    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;\\d]*m");

    private Ansi() {
    }

    /**
     * Wraps the given text with one or more ANSI escape codes followed by {@link #RESET}.
     *
     * @param text  the text to format
     * @param codes the ANSI codes to apply before {@code text}
     * @return the formatted string ending with {@link #RESET}, or {@code text} unchanged if no codes are given
     * @throws NullPointerException if {@code text} or any non-null expectation on {@code codes} is violated
     */
    public static String colorize(String text, String... codes) {
        Objects.requireNonNull(text, "text cannot be null");
        if (codes == null || codes.length == 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            if (code != null) {
                sb.append(code);
            }
        }
        return sb.append(text).append(RESET).toString();
    }

    /**
     * Builds a 24-bit RGB foreground color escape sequence.
     *
     * @param r red component ({@code 0} to {@code 255})
     * @param g green component ({@code 0} to {@code 255})
     * @param b blue component ({@code 0} to {@code 255})
     * @return the ANSI truecolor foreground escape code
     * @throws IllegalArgumentException if any component is outside {@code [0, 255]}
     */
    public static String rgb(int r, int g, int b) {
        validateRgb(r, g, b);
        return "\u001B[38;2;" + r + ";" + g + ";" + b + "m";
    }

    /**
     * Builds a 24-bit RGB background color escape sequence.
     *
     * @param r red component ({@code 0} to {@code 255})
     * @param g green component ({@code 0} to {@code 255})
     * @param b blue component ({@code 0} to {@code 255})
     * @return the ANSI truecolor background escape code
     * @throws IllegalArgumentException if any component is outside {@code [0, 255]}
     */
    public static String bgRgb(int r, int g, int b) {
        validateRgb(r, g, b);
        return "\u001B[48;2;" + r + ";" + g + ";" + b + "m";
    }

    /**
     * Applies a smooth 24-bit RGB linear color gradient across the characters of the given text,
     * optionally prefixed with extra ANSI styles (such as {@link #BOLD}), and appends {@link #RESET}.
     *
     * @param text   the text to colorize
     * @param startR starting red component ({@code 0} to {@code 255})
     * @param startG starting green component ({@code 0} to {@code 255})
     * @param startB starting blue component ({@code 0} to {@code 255})
     * @param endR   ending red component ({@code 0} to {@code 255})
     * @param endG   ending green component ({@code 0} to {@code 255})
     * @param endB   ending blue component ({@code 0} to {@code 255})
     * @param styles optional additional ANSI style codes (e.g. {@link #BOLD}, {@link #ITALIC})
     * @return the gradient-formatted string ending with {@link #RESET}, or {@code ""} if {@code text} is empty
     * @throws NullPointerException     if {@code text} is {@code null}
     * @throws IllegalArgumentException if any RGB component is outside {@code [0, 255]}
     */
    public static String gradient(
            String text,
            int startR, int startG, int startB,
            int endR, int endG, int endB,
            String... styles
    ) {
        Objects.requireNonNull(text, "text cannot be null");
        validateRgb(startR, startG, startB);
        validateRgb(endR, endG, endB);

        if (text.isEmpty()) {
            return "";
        }

        int colorableCount = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch != '\n' && ch != '\r') {
                colorableCount++;
            }
        }
        if (colorableCount == 0) {
            return text;
        }

        StringBuilder stylePrefix = new StringBuilder();
        if (styles != null) {
            for (String style : styles) {
                if (style != null) {
                    stylePrefix.append(style);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(stylePrefix);
        int step = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\n' || ch == '\r') {
                sb.append(RESET).append(ch).append(stylePrefix);
                continue;
            }
            double t = colorableCount == 1 ? 0.0 : (double) step / (colorableCount - 1);
            int r = (int) Math.round(startR + (endR - startR) * t);
            int g = (int) Math.round(startG + (endG - startG) * t);
            int b = (int) Math.round(startB + (endB - startB) * t);
            sb.append(rgb(r, g, b)).append(ch);
            step++;
        }
        return sb.append(RESET).toString();
    }

    /**
     * Removes all ANSI SGR escape sequences from the given string.
     *
     * @param text the input string, or {@code null}
     * @return the string without ANSI codes, or {@code null} if {@code text} is {@code null}
     */
    public static String strip(String text) {
        if (text == null) {
            return null;
        }
        return ANSI_PATTERN.matcher(text).replaceAll("");
    }

    private static void validateRgb(int r, int g, int b) {
        if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
            throw new IllegalArgumentException("RGB values must be between 0 and 255");
        }
    }
}
