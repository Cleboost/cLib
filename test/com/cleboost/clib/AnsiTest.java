package com.cleboost.clib;

import java.util.Objects;

/**
 * Standalone tests for Ansi.
 */
public final class AnsiTest {

    public static void main(String[] args) {
        testConstants();
        testColorize();
        testRgbAndValidation();
        testGradient();
        testStrip();
        System.out.println("[OK] Tous les tests Ansi sont passés !");
    }

    private static void testConstants() {
        assertEquals("\u001B[32mOK\u001B[0m", Ansi.GREEN + "OK" + Ansi.RESET, "GREEN + RESET");
        assertEquals("\u001B[1m\u001B[31mERR\u001B[0m", Ansi.BOLD + Ansi.RED + "ERR" + Ansi.RESET, "BOLD + RED");
    }

    private static void testColorize() {
        assertEquals(
                "\u001B[1m\u001B[36mHello\u001B[0m",
                Ansi.colorize("Hello", Ansi.BOLD, Ansi.CYAN),
                "colorize with multiple codes"
        );
        assertEquals("Plain", Ansi.colorize("Plain"), "colorize with no codes");
    }

    private static void testRgbAndValidation() {
        assertEquals("\u001B[38;2;255;128;0m", Ansi.rgb(255, 128, 0), "rgb foreground");
        assertEquals("\u001B[48;2;10;20;30m", Ansi.bgRgb(10, 20, 30), "rgb background");

        boolean threw = false;
        try {
            Ansi.rgb(256, 0, 0);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        if (!threw) {
            throw new AssertionError("rgb(256, 0, 0) should throw IllegalArgumentException");
        }
    }

    private static void testGradient() {
        assertEquals("", Ansi.gradient("", 0, 0, 0, 255, 255, 255), "gradient on empty string");

        String threeChars = Ansi.gradient("ABC", 0, 0, 0, 200, 100, 50);
        String expected = "\u001B[38;2;0;0;0mA\u001B[38;2;100;50;25mB\u001B[38;2;200;100;50mC\u001B[0m";
        assertEquals(expected, threeChars, "3-char linear gradient");

        String styled = Ansi.gradient("Hi", 10, 20, 30, 40, 50, 60, Ansi.BOLD);
        assertEquals(true, styled.startsWith(Ansi.BOLD), "gradient applies optional style prefix");
        assertEquals("Hi", Ansi.strip(styled), "strip removes all gradient ANSI codes");
    }

    private static void testStrip() {
        String colored = Ansi.colorize("Visible", Ansi.BOLD, Ansi.BG_RED, Ansi.rgb(1, 2, 3));
        assertEquals("Visible", Ansi.strip(colored), "strip removes all ANSI sequences");
        assertEquals(null, Ansi.strip(null), "strip(null) returns null");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " -> expected: <" + expected + "> but got: <" + actual + ">");
        }
    }
}
