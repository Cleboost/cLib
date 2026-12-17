package com.cleboost.clib;

import fr.btsciel.In;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntSupplier;

/**
 * Console menu builder using {@link In} for user input.
 *
 * <pre>{@code
 * int choix = new MenuBuilder()
 *         .addOption("Option 1")
 *         .addOption("Option 2")
 *         .ask();
 * }</pre>
 */
public class MenuBuilder {

    private record Option(String label, Runnable action, boolean exit) {
    }

    private final List<Option> options = new ArrayList<>();
    private String title;
    private String prompt = "Votre choix : ";
    private String invalidMessage;
    private int startIndex = 1;
    private boolean running = false;
    private IntSupplier intReader = In::readInteger;

    public MenuBuilder() {
    }

    public MenuBuilder(String title) {
        this.title = title;
    }

    /**
     * Quickly creates a menu from option labels or a {@code String[]} with no attached actions.
     */
    public static MenuBuilder of(String... labels) {
        return new MenuBuilder().addOptions(labels);
    }

    /**
     * Quickly creates a menu from a collection/iterable of option labels with no attached actions.
     */
    public static MenuBuilder of(Iterable<String> labels) {
        return new MenuBuilder().addOptions(labels);
    }

    /**
     * Injects a custom integer input supplier (useful for testing).
     */
    MenuBuilder intReader(IntSupplier intReader) {
        this.intReader = Objects.requireNonNull(intReader, "intReader cannot be null");
        return this;
    }

    public MenuBuilder title(String title) {
        this.title = title;
        return this;
    }

    public MenuBuilder prompt(String prompt) {
        this.prompt = Objects.requireNonNull(prompt, "prompt cannot be null");
        return this;
    }

    public MenuBuilder invalidMessage(String invalidMessage) {
        this.invalidMessage = invalidMessage;
        return this;
    }

    public MenuBuilder startIndex(int startIndex) {
        this.startIndex = startIndex;
        return this;
    }

    public MenuBuilder addOption(String label) {
        return addOption(label, null);
    }

    public MenuBuilder addOption(String label, Runnable action) {
        Objects.requireNonNull(label, "label cannot be null");
        options.add(new Option(label, action, false));
        return this;
    }

    /**
     * Adds multiple options from varargs or a {@code String[]}.
     */
    public MenuBuilder addOptions(String... labels) {
        if (labels != null) {
            for (String label : labels) {
                addOption(label);
            }
        }
        return this;
    }

    /**
     * Adds multiple options from a {@link List} or any {@link Iterable} of strings.
     */
    public MenuBuilder addOptions(Iterable<String> labels) {
        if (labels != null) {
            for (String label : labels) {
                addOption(label);
            }
        }
        return this;
    }

    public MenuBuilder addExitOption(String label) {
        return addExitOption(label, null);
    }

    public MenuBuilder addExitOption(String label, Runnable onExit) {
        Objects.requireNonNull(label, "label cannot be null");
        options.add(new Option(label, onExit, true));
        return this;
    }

    public int size() {
        return options.size();
    }

    /**
     * Displays the menu without prompting for input.
     */
    public void display() {
        if (options.isEmpty()) {
            throw new IllegalStateException("Menu contains no options.");
        }
        if (title != null && !title.isBlank()) {
            System.out.println(title);
        }
        for (int i = 0; i < options.size(); i++) {
            System.out.println("[" + (startIndex + i) + "] " + options.get(i).label());
        }
        System.out.println();
    }

    /**
     * Displays the menu, reads a valid choice via {@link In#readInteger()}, executes the
     * option's action if present, and returns the selected index.
     */
    public int ask() {
        display();
        int choice = readValidChoice();
        Option selected = options.get(choice - startIndex);
        if (selected.exit()) {
            running = false;
        }
        if (selected.action() != null) {
            selected.action().run();
        }
        return choice;
    }

    /**
     * Repeatedly calls {@link #ask()} until an exit option ({@link #addExitOption})
     * is selected or {@link #stop()} is called.
     */
    public void loop() {
        if (options.isEmpty()) {
            throw new IllegalStateException("Menu contains no options.");
        }
        running = true;
        while (running) {
            ask();
        }
    }

    /**
     * Stops the loop started by {@link #loop()}.
     */
    public void stop() {
        running = false;
    }

    private int readValidChoice() {
        int min = startIndex;
        int max = startIndex + options.size() - 1;
        while (true) {
            System.out.print(prompt);
            try {
                int choice = intReader.getAsInt();
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
            } catch (NullPointerException e) {
                throw new IllegalStateException("End of input stream reached.", e);
            }
            System.out.println(formatInvalidMessage(min, max));
        }
    }

    private String formatInvalidMessage(int min, int max) {
        if (invalidMessage != null) {
            return invalidMessage;
        }
        return "Choix invalide, veuillez entrer un nombre entre " + min + " et " + max + ".";
    }
}
