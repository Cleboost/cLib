import com.cleboost.clib.MenuBuilder;

/**
 * Usage examples for {@link MenuBuilder}.
 */
public final class MenuBuilderExample {

    public static void main(String[] args) {
        // Choose which example to run interactively
        new MenuBuilder("MenuBuilder Examples")
                .addOption("Simple choice (switch)", MenuBuilderExample::simpleChoiceExample)
                .addOption("Looping menu with actions", MenuBuilderExample::loopWithActionsExample)
                .addOption("Customized menu", MenuBuilderExample::customMenuExample)
                .addExitOption("Quit")
                .loop();
    }

    /**
     * Minimal menu returning the selected index (1-based by default) for a switch statement.
     */
    private static void simpleChoiceExample() {
        int choice = MenuBuilder.of("Option 1", "Option 2").ask();

        switch (choice) {
            case 1 -> System.out.println("You selected Option 1");
            case 2 -> System.out.println("You selected Option 2");
        }
    }

    /**
     * Looping menu where each option triggers a Runnable until the exit option is chosen.
     */
    private static void loopWithActionsExample() {
        new MenuBuilder("Main Menu")
                .addOption("Say hello", () -> System.out.println("Hello!"))
                .addOption("Show tip", () -> System.out.println("Tip: invalid inputs are automatically handled."))
                .addExitOption("Back", () -> System.out.println("Leaving submenu..."))
                .loop();
    }

    /**
     * Menu with options from a String[], custom start index (0-based), prompt, and invalid input message.
     */
    private static void customMenuExample() {
        String[] difficulties = {"Easy", "Medium", "Hard"};

        int choice = new MenuBuilder("Select difficulty")
                .startIndex(0)
                .prompt("Difficulty > ")
                .invalidMessage("Please pick 0, 1, or 2.")
                .addOptions(difficulties)
                .ask();

        System.out.println("Selected difficulty level: " + choice);
    }
}
