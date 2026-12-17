package com.cleboost.clib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Standalone tests for RandomUtils.
 */
public final class RandomUtilsTest {

    public static void main(String[] args) {
        testRandomInt();
        testRandomDouble();
        testChance();
        testPick();
        testShuffle();
        System.out.println("[OK] Tous les tests RandomUtils sont passés !");
    }

    private static void testRandomInt() {
        assertEquals(5, RandomUtils.randomInt(5, 5), "single-value range");
        assertEquals(Integer.MAX_VALUE, RandomUtils.randomInt(Integer.MAX_VALUE, Integer.MAX_VALUE), "MAX_VALUE");

        for (int i = 0; i < 200; i++) {
            int val = RandomUtils.randomInt(-3, 3);
            if (val < -3 || val > 3) {
                throw new AssertionError("randomInt out of bounds: " + val);
            }
        }

        expectIllegalArgument(() -> RandomUtils.randomInt(10, 5), "min > max should throw");
    }

    private static void testRandomDouble() {
        for (int i = 0; i < 200; i++) {
            double val = RandomUtils.randomDouble(-2.5, 2.5);
            if (val < -2.5 || val >= 2.5) {
                throw new AssertionError("randomDouble out of bounds: " + val);
            }
        }

        expectIllegalArgument(() -> RandomUtils.randomDouble(1.0, 1.0), "min == max should throw");
        expectIllegalArgument(() -> RandomUtils.randomDouble(Double.NaN, 1.0), "NaN should throw");
    }

    private static void testChance() {
        assertEquals(false, RandomUtils.chance(0.0), "chance(0.0) always false");
        assertEquals(true, RandomUtils.chance(1.0), "chance(1.0) always true");
        expectIllegalArgument(() -> RandomUtils.chance(-0.1), "negative probability should throw");
        expectIllegalArgument(() -> RandomUtils.chance(1.1), "probability > 1 should throw");
    }

    private static void testPick() {
        assertEquals(42, RandomUtils.pick(new int[]{42}), "pick int[]");
        assertEquals("only", RandomUtils.pick(new String[]{"only"}), "pick T[]");
        assertEquals("solo", RandomUtils.pick(List.of("solo")), "pick List<T>");

        expectIllegalArgument(() -> RandomUtils.pick(new int[0]), "empty int[] should throw");
        expectIllegalArgument(() -> RandomUtils.pick(List.of()), "empty List should throw");
    }

    private static void testShuffle() {
        int[] nums = {1, 2, 3, 4, 5};
        RandomUtils.shuffle(nums);
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        assertEquals(true, Arrays.equals(new int[]{1, 2, 3, 4, 5}, sorted), "shuffle int[] preserves elements");

        List<String> list = new ArrayList<>(List.of("A", "B", "C"));
        RandomUtils.shuffle(list);
        assertEquals(3, list.size(), "shuffle List preserves size");
        assertEquals(true, list.containsAll(List.of("A", "B", "C")), "shuffle List preserves elements");

        // Null inputs should not throw
        RandomUtils.shuffle((int[]) null);
        RandomUtils.shuffle((String[]) null);
        RandomUtils.shuffle((List<String>) null);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " -> expected: <" + expected + "> but got: <" + actual + ">");
        }
    }
}
