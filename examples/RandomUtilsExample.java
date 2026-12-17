import com.cleboost.clib.RandomUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Usage examples for {@link RandomUtils}.
 */
public final class RandomUtilsExample {

    public static void main(String[] args) {
        // Random integer in [1, 6] (inclusive)
        System.out.println("Dice roll (1-6): " + RandomUtils.randomInt(1, 6));

        // Random double in [0.0, 20.0)
        System.out.printf("Random grade: %.2f%n", RandomUtils.randomDouble(0.0, 20.0));

        // Boolean and probability check
        System.out.println("Coin flip: " + (RandomUtils.randomBoolean() ? "Heads" : "Tails"));
        System.out.println("Critical hit (25% chance): " + RandomUtils.chance(0.25));

        // Picking a random element
        List<String> players = new ArrayList<>(List.of("Alice", "Bob", "Charlie", "Eve"));
        System.out.println("Random player: " + RandomUtils.pick(players));

        // Shuffling a list or an array in place
        RandomUtils.shuffle(players);
        System.out.println("Shuffled players: " + players);

        int[] numbers = {1, 2, 3, 4, 5};
        RandomUtils.shuffle(numbers);
        System.out.println("Shuffled numbers: " + Arrays.toString(numbers));
    }
}
