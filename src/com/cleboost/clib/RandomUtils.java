package com.cleboost.clib;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility class for generating random values, probabilities, and randomly
 * picking or shuffling elements from arrays and lists.
 *
 * <pre>{@code
 * int dice = RandomUtils.randomInt(1, 6);
 * double score = RandomUtils.randomDouble(0.0, 20.0);
 * String winner = RandomUtils.pick(List.of("Alice", "Bob", "Charlie"));
 * }</pre>
 */
public final class RandomUtils {

    private RandomUtils() {
    }

    /**
     * Returns a random integer between {@code min} and {@code max} (both inclusive).
     *
     * @param min the minimum possible value (inclusive)
     * @param max the maximum possible value (inclusive)
     * @return a random integer in {@code [min, max]}
     * @throws IllegalArgumentException if {@code min > max}
     */
    public static int randomInt(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") > max (" + max + ")");
        }
        if (min == max) {
            return min;
        }
        if (min == Integer.MIN_VALUE && max == Integer.MAX_VALUE) {
            return ThreadLocalRandom.current().nextInt();
        }
        if (max == Integer.MAX_VALUE) {
            return ThreadLocalRandom.current().nextInt(min - 1, max) + 1;
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    /**
     * Returns a random {@code double} between {@code min} (inclusive) and {@code max} (exclusive).
     *
     * @param min the lower bound (inclusive, must be finite)
     * @param max the upper bound (exclusive, must be finite)
     * @return a random double in {@code [min, max)}
     * @throws IllegalArgumentException if {@code min >= max} or either bound is not finite
     */
    public static double randomDouble(double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max)) {
            throw new IllegalArgumentException("min and max must be finite numbers");
        }
        if (min >= max) {
            throw new IllegalArgumentException("min (" + min + ") >= max (" + max + ")");
        }
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    /**
     * Returns a random {@code boolean} with equal probability for {@code true} and {@code false}.
     *
     * @return {@code true} or {@code false} randomly
     */
    public static boolean randomBoolean() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    /**
     * Returns {@code true} with the given probability.
     *
     * @param probability probability between {@code 0.0} (always {@code false}) and {@code 1.0} (always {@code true})
     * @return {@code true} with probability {@code probability}, otherwise {@code false}
     * @throws IllegalArgumentException if {@code probability} is {@code NaN} or outside {@code [0.0, 1.0]}
     */
    public static boolean chance(double probability) {
        if (Double.isNaN(probability) || probability < 0.0 || probability > 1.0) {
            throw new IllegalArgumentException("probability must be between 0.0 and 1.0");
        }
        return ThreadLocalRandom.current().nextDouble() < probability;
    }

    /**
     * Picks a random element from a non-empty {@code int} array.
     *
     * @param array the source array
     * @return a randomly selected element from {@code array}
     * @throws IllegalArgumentException if {@code array} is {@code null} or empty
     */
    public static int pick(int[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("array cannot be null or empty");
        }
        return array[ThreadLocalRandom.current().nextInt(array.length)];
    }

    /**
     * Picks a random element from a non-empty object array.
     *
     * @param <T>   the element type
     * @param array the source array
     * @return a randomly selected element from {@code array}
     * @throws IllegalArgumentException if {@code array} is {@code null} or empty
     */
    public static <T> T pick(T[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("array cannot be null or empty");
        }
        return array[ThreadLocalRandom.current().nextInt(array.length)];
    }

    /**
     * Picks a random element from a non-empty {@link List}.
     *
     * @param <T>  the element type
     * @param list the source list
     * @return a randomly selected element from {@code list}
     * @throws IllegalArgumentException if {@code list} is {@code null} or empty
     */
    public static <T> T pick(List<T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("list cannot be null or empty");
        }
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    /**
     * Randomly shuffles the elements of an {@code int} array in place (Fisher-Yates).
     *
     * @param array the array to shuffle; ignored if {@code null}
     */
    public static void shuffle(int[] array) {
        if (array == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = array.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }

    /**
     * Randomly shuffles the elements of an object array in place (Fisher-Yates).
     *
     * @param <T>   the element type
     * @param array the array to shuffle; ignored if {@code null}
     */
    public static <T> void shuffle(T[] array) {
        if (array == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = array.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            T tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }

    /**
     * Randomly shuffles the elements of a mutable {@link List} in place.
     *
     * @param <T>  the element type
     * @param list the list to shuffle; ignored if {@code null}
     * @throws UnsupportedOperationException if {@code list} is unmodifiable
     */
    public static <T> void shuffle(List<T> list) {
        if (list != null) {
            Collections.shuffle(list, ThreadLocalRandom.current());
        }
    }
}
