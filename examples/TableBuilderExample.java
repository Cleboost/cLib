import com.cleboost.clib.TableBuilder;
import com.cleboost.clib.TableBuilder.Align;

import java.util.ArrayList;
import java.util.List;

/**
 * Usage examples for {@link TableBuilder}.
 */
public final class TableBuilderExample {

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
        System.out.println("--- Simple table with headers ---");
        TableBuilder.of("ID", "Name", "Grade")
                .align(0, Align.RIGHT)
                .align(2, Align.RIGHT)
                .addRow(1, "Alice", 18.5)
                .addRow(2, "Bob", 12)
                .addRow(10, "Charlie", 15.25)
                .print();

        System.out.println("\n--- List of entity objects (method references) ---");
        List<Person> people = new ArrayList<>();
        people.add(new Person("Alice", 20));
        people.add(new Person("Bob", 22));

        TableBuilder.of("Name", "Age")
                .align(1, Align.RIGHT)
                .addRows(people, Person::getName, Person::getAge)
                .addRowFrom(new Person("Charlie", 19), Person::getName, Person::getAge)
                .print();

        System.out.println("\n--- Headerless 2D matrix with row separators ---");
        int[][] matrix = {
                {1, 20, 300},
                {40, 5, 6}
        };
        new TableBuilder()
                .alignAll(Align.CENTER)
                .rowSeparators(true)
                .addRows(matrix)
                .print();

        System.out.println("\n--- Multi-line cells & manual separator ---");
        TableBuilder.of("Service", "Status", "Notes")
                .addRow("HTTP", "OK", "Port 80\nTLS disabled")
                .addSeparator()
                .addRow("SSH", "WARN", null)
                .nullValue("-")
                .print();
    }
}
