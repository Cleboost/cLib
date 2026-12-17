package com.cleboost.clib;

import com.cleboost.clib.TableBuilder.Align;

import java.util.List;
import java.util.Objects;

/**
 * Standalone tests for TableBuilder.
 */
public final class TableBuilderTest {

    private static final class Person {
        private final String name;
        private final int age;

        private Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    public static void main(String[] args) {
        testBasicTableWithHeaders();
        testAlignmentsAndPadding();
        testUnevenAndHeaderlessRows();
        testMultiLineAndSeparators();
        testEntityExtraction();
        testEmptyTable();
        System.out.println("[OK] Tous les tests TableBuilder sont passés !");
    }

    private static void testBasicTableWithHeaders() {
        String actual = TableBuilder.of("Nom", "Age")
                .addRow("Alice", 20)
                .addRow("Bob", 5)
                .build();

        String expected = String.join("\n",
                "+-------+-----+",
                "| Nom   | Age |",
                "+-------+-----+",
                "| Alice | 20  |",
                "| Bob   | 5   |",
                "+-------+-----+"
        );
        assertEquals(expected, actual, "basic table with headers");
    }

    private static void testAlignmentsAndPadding() {
        String actual = TableBuilder.of("ID", "Title", "Note")
                .align(0, Align.RIGHT)
                .align(1, Align.CENTER)
                .align(2, Align.RIGHT)
                .addRow(1, "Java", 19)
                .addRow(100, "C", 8)
                .build();

        String expected = String.join("\n",
                "+-----+-------+------+",
                "|  ID | Title | Note |",
                "+-----+-------+------+",
                "|   1 | Java  |   19 |",
                "| 100 |   C   |    8 |",
                "+-----+-------+------+"
        );
        assertEquals(expected, actual, "right and center alignments");
    }

    private static void testUnevenAndHeaderlessRows() {
        String actual = new TableBuilder()
                .addRows(new int[][]{{1, 20}, {300}})
                .addRow(List.of("x", "y", "z"))
                .build();

        String expected = String.join("\n",
                "+-----+----+---+",
                "| 1   | 20 |   |",
                "| 300 |    |   |",
                "| x   | y  | z |",
                "+-----+----+---+"
        );
        assertEquals(expected, actual, "headerless table with uneven row lengths");
    }

    private static void testMultiLineAndSeparators() {
        String actual = TableBuilder.of("Col1", "Col2")
                .nullValue("-")
                .addRow("a\nbbb", null)
                .addSeparator()
                .addRow("c", "dd")
                .build();

        String expected = String.join("\n",
                "+------+------+",
                "| Col1 | Col2 |",
                "+------+------+",
                "| a    | -    |",
                "| bbb  |      |",
                "+------+------+",
                "| c    | dd   |",
                "+------+------+"
        );
        assertEquals(expected, actual, "multi-line cells, nullValue, and separator");
    }

    private static void testEntityExtraction() {
        List<Person> list = List.of(
                new Person("Alice", 20),
                new Person("Bob", 5)
        );
        Person[] extra = {new Person("Charlie", 30), null};

        String actual = TableBuilder.of("Name", "Age")
                .align(1, Align.RIGHT)
                .nullValue("-")
                .addRows(list, Person::getName, Person::getAge)
                .addRows(extra, Person::getName, Person::getAge)
                .addRowFrom(new Person("Eve", 25), Person::getName, Person::getAge)
                .build();

        String expected = String.join("\n",
                "+---------+-----+",
                "| Name    | Age |",
                "+---------+-----+",
                "| Alice   |  20 |",
                "| Bob     |   5 |",
                "| Charlie |  30 |",
                "| -       |   - |",
                "| Eve     |  25 |",
                "+---------+-----+"
        );
        assertEquals(expected, actual, "entity list, array, and single-object extraction");
    }

    private static void testEmptyTable() {
        assertEquals("", new TableBuilder().build(), "empty table returns empty string");

        String headersOnly = TableBuilder.of("A", "BB").build();
        String expected = String.join("\n",
                "+---+----+",
                "| A | BB |",
                "+---+----+"
        );
        assertEquals(expected, headersOnly, "headers-only table");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + "\n--- Expected ---\n" + expected + "\n--- Actual ---\n" + actual);
        }
    }
}
