package com.cleboost.clib;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Standalone tests for MenuBuilder and its integration with fr.btsciel.In.
 */
public final class MenuBuilderTest {

    public static void main(String[] args) {
        testDisplayFormat();
        testAskAndValidation();
        testLoopWithExitOption();
        testWithRealIn();
        System.out.println("[OK] Tous les tests MenuBuilder sont passés !");
    }

    private static void testDisplayFormat() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
            int choix = MenuBuilder.of("Option 1", "Option 2")
                    .intReader(() -> 1)
                    .ask();
            assertEquals(1, choix, "choix retourné");
        } finally {
            System.setOut(originalOut);
        }

        String normalized = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        String expected = "[1] Option 1\n[2] Option 2\n\nVotre choix : ";
        assertEquals(expected, normalized, "format d'affichage exact");
    }

    private static void testAskAndValidation() {
        List<String> inputs = List.of("abc", "5", "0", "1");
        AtomicInteger idx = new AtomicInteger(0);
        int choix = new MenuBuilder("Mon Menu")
                .addOption("Premier")
                .addOption("Deuxième")
                .intReader(() -> Integer.parseInt(inputs.get(idx.getAndIncrement())))
                .ask();
        assertEquals(1, choix, "doit rejeter 'abc', 5, 0 et accepter 1");
        assertEquals(4, idx.get(), "doit avoir consommé les 4 tentatives");

        int zeroBased = MenuBuilder.of("A", "B")
                .startIndex(0)
                .intReader(() -> 0)
                .ask();
        assertEquals(0, zeroBased, "startIndex(0) doit accepter 0");

        String[] arrayOptions = {"Un", "Deux", "Trois"};
        int fromArray = new MenuBuilder()
                .addOptions(arrayOptions)
                .intReader(() -> 3)
                .ask();
        assertEquals(3, fromArray, "addOptions(String[]) doit supporter un tableau");

        int fromList = new MenuBuilder()
                .addOptions(List.of("X", "Y"))
                .intReader(() -> 2)
                .ask();
        assertEquals(2, fromList, "addOptions(List<String>) doit supporter une liste");
    }

    private static void testLoopWithExitOption() {
        List<Integer> sequence = List.of(1, 1, 2);
        AtomicInteger idx = new AtomicInteger(0);
        List<String> executed = new ArrayList<>();

        new MenuBuilder()
                .addOption("Action A", () -> executed.add("A"))
                .addExitOption("Quitter", () -> executed.add("EXIT"))
                .intReader(() -> sequence.get(idx.getAndIncrement()))
                .loop();

        assertEquals(List.of("A", "A", "EXIT"), executed, "boucle avec option de sortie");
    }

    private static void testWithRealIn() {
        // End-to-end test with fr.btsciel.In via System.in (must run before In is initialized elsewhere)
        String simulatedInput = "pasUnNombre\n99\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        int choix = new MenuBuilder()
                .addOption("Option 1")
                .addOption("Option 2")
                .ask();
        assertEquals(2, choix, "MenuBuilder + fr.btsciel.In doit rejeter 'pasUnNombre' et 99 puis lire 2");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " -> attendu: <" + expected + "> mais obtenu: <" + actual + ">");
        }
    }
}
