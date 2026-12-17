import com.cleboost.clib.Ansi;

/**
 * Usage examples for {@link Ansi}.
 */
public final class AnsiExample {

    public static void main(String[] args) {
        // Direct concatenation with constants
        System.out.println(Ansi.GREEN + "[OK] Operation succeeded" + Ansi.RESET);
        System.out.println(Ansi.BOLD + Ansi.RED + "[ERROR] Something went wrong" + Ansi.RESET);

        // Using colorize() helper (automatically appends Ansi.RESET)
        System.out.println(Ansi.colorize("Warning: low disk space", Ansi.YELLOW, Ansi.BOLD));
        System.out.println(Ansi.colorize("Highlighted badge", Ansi.BG_BLUE, Ansi.WHITE, Ansi.BOLD));

        // Using 24-bit RGB truecolor and gradients
        System.out.println(Ansi.colorize("Custom orange RGB text", Ansi.rgb(255, 140, 0), Ansi.BOLD));
        System.out.println(Ansi.gradient("Smooth Cyan -> Magenta Gradient!", 0, 220, 255, 255, 50, 200, Ansi.BOLD));

        // Stripping ANSI codes for plain text / logging
        String colored = Ansi.colorize("Plain text inside", Ansi.CYAN, Ansi.UNDERLINE);
        System.out.println("Stripped: " + Ansi.strip(colored));
    }
}
