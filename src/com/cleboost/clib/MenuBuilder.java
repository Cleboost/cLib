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

    /**
     * Creates an empty menu builder with default settings (1-based indexing).
     */
    public MenuBuilder() {
    }

    /**
     * Creates a menu builder with the specified title.
     *
     * @param title the menu title displayed above the options, or {@code null} for no title
     */
    public MenuBuilder(String title) {
        this.title = title;
    }

    /**
     * Creates a new menu populated with the given option labels and no attached actions.
     *
     * @param labels the option labels (varargs or {@code String[]}); may be {@code null} or empty
     * @return a new {@code MenuBuilder} containing the provided options
     * @throws NullPointerException if any element in {@code labels} is {@code null}
     */
    public static MenuBuilder of(String... labels) {
        return new MenuBuilder().addOptions(labels);
    }

    /**
     * Creates a new menu populated with option labels from the given iterable and no attached actions.
     *
     * @param labels an iterable of option labels; may be {@code null} or empty
     * @return a new {@code MenuBuilder} containing the provided options
     * @throws NullPointerException if any element in {@code labels} is {@code null}
     */
    public static MenuBuilder of(Iterable<String> labels) {
        return new MenuBuilder().addOptions(labels);
    }

    /**
     * Injects a custom integer input supplier (useful for testing).
     *
     * @param intReader the supplier used to read the user's integer choice
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code intReader} is {@code null}
     */
    MenuBuilder intReader(IntSupplier intReader) {
        this.intReader = Objects.requireNonNull(intReader, "intReader cannot be null");
        return this;
    }

    /**
     * Sets the title displayed above the menu options.
     *
     * @param title the title text, or {@code null}/blank to omit the title
     * @return this {@code MenuBuilder} instance for chaining
     */
    public MenuBuilder title(String title) {
        this.title = title;
        return this;
    }

    /**
     * Sets the prompt printed before reading the user's choice.
     *
     * @param prompt the prompt string (defaults to {@code "Votre choix : "})
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code prompt} is {@code null}
     */
    public MenuBuilder prompt(String prompt) {
        this.prompt = Objects.requireNonNull(prompt, "prompt cannot be null");
        return this;
    }

    /**
     * Sets a custom message printed when the user enters an invalid number or out-of-range choice.
     *
     * @param invalidMessage the custom error message, or {@code null} to use the default message
     * @return this {@code MenuBuilder} instance for chaining
     */
    public MenuBuilder invalidMessage(String invalidMessage) {
        this.invalidMessage = invalidMessage;
        return this;
    }

    /**
     * Sets the starting index used to number the first option.
     *
     * @param startIndex the index of the first option (defaults to {@code 1})
     * @return this {@code MenuBuilder} instance for chaining
     */
    public MenuBuilder startIndex(int startIndex) {
        this.startIndex = startIndex;
        return this;
    }

    /**
     * Adds an option without an attached action.
     *
     * @param label the display text for the option
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code label} is {@code null}
     */
    public MenuBuilder addOption(String label) {
        return addOption(label, null);
    }

    /**
     * Adds an option with an action executed when selected via {@link #ask()} or {@link #loop()}.
     *
     * @param label  the display text for the option
     * @param action the callback to execute when this option is selected, or {@code null}
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code label} is {@code null}
     */
    public MenuBuilder addOption(String label, Runnable action) {
        Objects.requireNonNull(label, "label cannot be null");
        options.add(new Option(label, action, false));
        return this;
    }

    /**
     * Adds multiple options without attached actions from varargs or a {@code String[]}.
     *
     * @param labels the option labels to add; ignored if {@code null}
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if any element in {@code labels} is {@code null}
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
     * Adds multiple options without attached actions from an {@link Iterable} of strings.
     *
     * @param labels an iterable of option labels to add; ignored if {@code null}
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if any element in {@code labels} is {@code null}
     */
    public MenuBuilder addOptions(Iterable<String> labels) {
        if (labels != null) {
            for (String label : labels) {
                addOption(label);
            }
        }
        return this;
    }

    /**
     * Adds an option that terminates a running {@link #loop()} when selected.
     *
     * @param label the display text for the exit option
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code label} is {@code null}
     */
    public MenuBuilder addExitOption(String label) {
        return addExitOption(label, null);
    }

    /**
     * Adds an option that runs an optional callback and terminates {@link #loop()} when selected.
     *
     * @param label  the display text for the exit option
     * @param onExit the callback executed before exiting, or {@code null}
     * @return this {@code MenuBuilder} instance for chaining
     * @throws NullPointerException if {@code label} is {@code null}
     */
    public MenuBuilder addExitOption(String label, Runnable onExit) {
        Objects.requireNonNull(label, "label cannot be null");
        options.add(new Option(label, onExit, true));
        return this;
    }

    /**
     * Returns the number of options currently registered in this menu.
     *
     * @return the option count
     */
    public int size() {
        return options.size();
    }

    /**
     * Prints the menu title (if set) and numbered options to standard output without reading input.
     *
     * @throws IllegalStateException if no options have been added to the menu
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
     * Displays the menu, prompts until a valid choice is entered via {@link In#readInteger()},
     * runs the selected option's action (if any), and returns the selected option number.
     *
     * @return the valid option number chosen by the user (between {@code startIndex} and {@code startIndex + size() - 1})
     * @throws IllegalStateException if the menu has no options or if the input stream reaches EOF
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
     * Repeatedly displays the menu and handles selections until an exit option added via
     * {@link #addExitOption(String)} is chosen or {@link #stop()} is called.
     *
     * @throws IllegalStateException if the menu has no options or if the input stream reaches EOF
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
     * Requests that an active {@link #loop()} stop after the current iteration.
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
