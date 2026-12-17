package com.cleboost.clib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * ASCII console table builder with automatic column width calculation,
 * optional header row, custom alignments, and multi-line cell support.
 *
 * <pre>{@code
 * new TableBuilder()
 *         .headers("ID", "Name", "Score")
 *         .align(0, TableBuilder.Align.RIGHT)
 *         .align(2, TableBuilder.Align.RIGHT)
 *         .addRow(1, "Alice", 18.5)
 *         .addRow(2, "Bob", 12.0)
 *         .print();
 * }</pre>
 */
public class TableBuilder {

    /**
     * Horizontal text alignment inside a table column.
     */
    public enum Align {
        /** Aligns cell content to the left edge. */
        LEFT,
        /** Centers cell content within the column width. */
        CENTER,
        /** Aligns cell content to the right edge. */
        RIGHT
    }

    private List<String> headers;
    // Null entry in rows represents a manual horizontal separator line
    private final List<List<String>> rows = new ArrayList<>();
    private final Map<Integer, Align> columnAlignments = new HashMap<>();
    private Align defaultAlign = Align.LEFT;
    private int padding = 1;
    private boolean rowSeparators = false;
    private String nullValue = "";

    /**
     * Creates an empty table builder with left-aligned columns and 1-space horizontal padding.
     */
    public TableBuilder() {
    }

    /**
     * Creates a new table builder initialized with the given header labels.
     *
     * @param headers the column header labels; may be {@code null}
     * @return a new {@code TableBuilder} with the specified headers
     */
    public static TableBuilder of(String... headers) {
        return new TableBuilder().headers(headers);
    }

    /**
     * Sets the table header row from varargs or a {@code String[]}.
     *
     * @param headers the column header labels, or {@code null} to remove headers
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder headers(String... headers) {
        if (headers == null) {
            this.headers = null;
            return this;
        }
        this.headers = new ArrayList<>(headers.length);
        for (String header : headers) {
            this.headers.add(formatValue(header));
        }
        return this;
    }

    /**
     * Sets the table header row from an {@link Iterable} of strings.
     *
     * @param headers an iterable of column header labels, or {@code null} to remove headers
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder headers(Iterable<String> headers) {
        if (headers == null) {
            this.headers = null;
            return this;
        }
        this.headers = new ArrayList<>();
        for (String header : headers) {
            this.headers.add(formatValue(header));
        }
        return this;
    }

    /**
     * Appends a single data row from the given cell values.
     *
     * @param cells the cell values converted via {@link String#valueOf(Object)}; {@code null} elements
     *              render using {@link #nullValue(String)}
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder addRow(Object... cells) {
        if (cells == null) {
            rows.add(List.of());
            return this;
        }
        List<String> row = new ArrayList<>(cells.length);
        for (Object cell : cells) {
            row.add(formatValue(cell));
        }
        rows.add(row);
        return this;
    }

    /**
     * Appends a single data row from an {@link Iterable} of cell values.
     *
     * @param cells an iterable of cell values; if {@code null}, an empty row is added
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder addRow(Iterable<?> cells) {
        if (cells == null) {
            rows.add(List.of());
            return this;
        }
        List<String> row = new ArrayList<>();
        for (Object cell : cells) {
            row.add(formatValue(cell));
        }
        rows.add(row);
        return this;
    }

    /**
     * Appends a single row by extracting column values from an entity object via functions or method references
     * (e.g. {@code addRowFrom(bob, Person::getName, Person::getAge)}).
     *
     * @param <T>             the entity type
     * @param item            the entity object, or {@code null} to render {@link #nullValue(String)} in each column
     * @param firstExtractor  the extractor function for the first column
     * @param otherExtractors extractor functions for subsequent columns
     * @return this {@code TableBuilder} instance for chaining
     * @throws NullPointerException if {@code firstExtractor} or any element of {@code otherExtractors} is {@code null}
     */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public final <T> TableBuilder addRowFrom(
            T item,
            Function<? super T, ?> firstExtractor,
            Function<? super T, ?>... otherExtractors
    ) {
        addExtractedRow(item, firstExtractor, otherExtractors);
        return this;
    }

    /**
     * Appends one row per entity from an {@link Iterable} (e.g. {@code ArrayList<Person>})
     * using field/getter extractor functions.
     *
     * @param <T>             the entity type
     * @param items           the iterable of entities; ignored if {@code null}
     * @param firstExtractor  the extractor function for the first column
     * @param otherExtractors extractor functions for subsequent columns
     * @return this {@code TableBuilder} instance for chaining
     * @throws NullPointerException if {@code firstExtractor} or any element of {@code otherExtractors} is {@code null}
     */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public final <T> TableBuilder addRows(
            Iterable<? extends T> items,
            Function<? super T, ?> firstExtractor,
            Function<? super T, ?>... otherExtractors
    ) {
        Objects.requireNonNull(firstExtractor, "firstExtractor cannot be null");
        if (items != null) {
            for (T item : items) {
                addExtractedRow(item, firstExtractor, otherExtractors);
            }
        }
        return this;
    }

    /**
     * Appends one row per entity from an array using field/getter extractor functions.
     *
     * @param <T>             the entity type
     * @param items           the array of entities; ignored if {@code null}
     * @param firstExtractor  the extractor function for the first column
     * @param otherExtractors extractor functions for subsequent columns
     * @return this {@code TableBuilder} instance for chaining
     * @throws NullPointerException if {@code firstExtractor} or any element of {@code otherExtractors} is {@code null}
     */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public final <T> TableBuilder addRows(
            T[] items,
            Function<? super T, ?> firstExtractor,
            Function<? super T, ?>... otherExtractors
    ) {
        Objects.requireNonNull(firstExtractor, "firstExtractor cannot be null");
        if (items != null) {
            for (T item : items) {
                addExtractedRow(item, firstExtractor, otherExtractors);
            }
        }
        return this;
    }

    private <T> void addExtractedRow(
            T item,
            Function<? super T, ?> firstExtractor,
            Function<? super T, ?>[] otherExtractors
    ) {
        Objects.requireNonNull(firstExtractor, "firstExtractor cannot be null");
        int totalCols = 1 + (otherExtractors == null ? 0 : otherExtractors.length);
        List<String> row = new ArrayList<>(totalCols);
        row.add(item == null ? null : formatValue(firstExtractor.apply(item)));
        if (otherExtractors != null) {
            for (Function<? super T, ?> extractor : otherExtractors) {
                Objects.requireNonNull(extractor, "extractor cannot be null");
                row.add(item == null ? null : formatValue(extractor.apply(item)));
            }
        }
        rows.add(row);
    }

    /**
     * Appends all rows from a two-dimensional {@code Object} array.
     *
     * @param matrix the 2D array of cell values; ignored if {@code null}
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder addRows(Object[][] matrix) {
        if (matrix != null) {
            for (Object[] row : matrix) {
                addRow(row);
            }
        }
        return this;
    }

    /**
     * Appends all rows from a two-dimensional {@code int} array.
     *
     * @param matrix the 2D array of integer values; ignored if {@code null}
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder addRows(int[][] matrix) {
        if (matrix != null) {
            for (int[] row : matrix) {
                if (row == null) {
                    rows.add(List.of());
                } else {
                    List<String> cells = new ArrayList<>(row.length);
                    for (int value : row) {
                        cells.add(Integer.toString(value));
                    }
                    rows.add(cells);
                }
            }
        }
        return this;
    }

    /**
     * Inserts a horizontal separator line at the current row position.
     *
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder addSeparator() {
        rows.add(null);
        return this;
    }

    /**
     * Sets the horizontal alignment for a specific column.
     *
     * @param columnIndex zero-based column index
     * @param align       the alignment to apply to that column
     * @return this {@code TableBuilder} instance for chaining
     * @throws IllegalArgumentException if {@code columnIndex < 0}
     * @throws NullPointerException     if {@code align} is {@code null}
     */
    public TableBuilder align(int columnIndex, Align align) {
        if (columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex must be >= 0");
        }
        columnAlignments.put(columnIndex, Objects.requireNonNull(align, "align cannot be null"));
        return this;
    }

    /**
     * Sets the default horizontal alignment for columns without an explicit override.
     *
     * @param align the default alignment (defaults to {@link Align#LEFT})
     * @return this {@code TableBuilder} instance for chaining
     * @throws NullPointerException if {@code align} is {@code null}
     */
    public TableBuilder alignAll(Align align) {
        this.defaultAlign = Objects.requireNonNull(align, "align cannot be null");
        return this;
    }

    /**
     * Sets the number of spaces added on each side of every cell's content.
     *
     * @param padding the horizontal padding in characters (defaults to {@code 1})
     * @return this {@code TableBuilder} instance for chaining
     * @throws IllegalArgumentException if {@code padding < 0}
     */
    public TableBuilder padding(int padding) {
        if (padding < 0) {
            throw new IllegalArgumentException("padding must be >= 0");
        }
        this.padding = padding;
        return this;
    }

    /**
     * Enables or disables automatic horizontal separator lines between every data row.
     *
     * @param enabled {@code true} to draw a border between consecutive rows
     * @return this {@code TableBuilder} instance for chaining
     */
    public TableBuilder rowSeparators(boolean enabled) {
        this.rowSeparators = enabled;
        return this;
    }

    /**
     * Sets the placeholder string displayed for {@code null} cell values or {@code null} entities.
     *
     * @param nullValue the replacement string (defaults to {@code ""})
     * @return this {@code TableBuilder} instance for chaining
     * @throws NullPointerException if {@code nullValue} is {@code null}
     */
    public TableBuilder nullValue(String nullValue) {
        this.nullValue = Objects.requireNonNull(nullValue, "nullValue cannot be null");
        return this;
    }

    /**
     * Renders the formatted ASCII table as a string.
     *
     * @return the rendered ASCII table, or an empty string if the table has no columns
     */
    public String build() {
        int colCount = computeColumnCount();
        if (colCount == 0) {
            return "";
        }

        int[] widths = computeColumnWidths(colCount);
        String border = buildBorder(widths);
        StringBuilder sb = new StringBuilder();

        sb.append(border);
        if (headers != null && !headers.isEmpty()) {
            appendRowLines(sb, headers, widths);
            sb.append('\n').append(border);
        }

        boolean hasPrintedDataRow = false;
        boolean lastWasSeparator = true;
        for (List<String> row : rows) {
            if (row == null) {
                if (!lastWasSeparator) {
                    sb.append('\n').append(border);
                    lastWasSeparator = true;
                }
                continue;
            }
            if (rowSeparators && hasPrintedDataRow && !lastWasSeparator) {
                sb.append('\n').append(border);
            }
            appendRowLines(sb, row, widths);
            hasPrintedDataRow = true;
            lastWasSeparator = false;
        }

        if (!lastWasSeparator) {
            sb.append('\n').append(border);
        }

        return sb.toString();
    }

    /**
     * Prints the formatted table to standard output if non-empty.
     */
    public void print() {
        String output = build();
        if (!output.isEmpty()) {
            System.out.println(output);
        }
    }

    /**
     * Returns the rendered ASCII table produced by {@link #build()}.
     *
     * @return the rendered ASCII table
     */
    @Override
    public String toString() {
        return build();
    }

    private String formatValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private int computeColumnCount() {
        int max = headers == null ? 0 : headers.size();
        for (List<String> row : rows) {
            if (row != null && row.size() > max) {
                max = row.size();
            }
        }
        return max;
    }

    private int[] computeColumnWidths(int colCount) {
        int[] widths = new int[colCount];
        if (headers != null) {
            updateWidths(widths, headers);
        }
        for (List<String> row : rows) {
            if (row != null) {
                updateWidths(widths, row);
            }
        }
        return widths;
    }

    private void updateWidths(int[] widths, List<String> row) {
        for (int i = 0; i < row.size(); i++) {
            String cell = row.get(i);
            for (String line : splitLines(cell == null ? nullValue : cell)) {
                if (line.length() > widths[i]) {
                    widths[i] = line.length();
                }
            }
        }
    }

    private String buildBorder(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : widths) {
            sb.append("-".repeat(width + padding * 2)).append('+');
        }
        return sb.toString();
    }

    private void appendRowLines(StringBuilder sb, List<String> row, int[] widths) {
        List<String[]> splitCells = new ArrayList<>(widths.length);
        int lineCount = 1;
        for (int i = 0; i < widths.length; i++) {
            String raw = i < row.size() ? row.get(i) : "";
            String resolved = raw == null ? nullValue : raw;
            String[] lines = splitLines(resolved);
            splitCells.add(lines);
            if (lines.length > lineCount) {
                lineCount = lines.length;
            }
        }

        String pad = " ".repeat(padding);
        for (int lineIdx = 0; lineIdx < lineCount; lineIdx++) {
            sb.append('\n').append('|');
            for (int col = 0; col < widths.length; col++) {
                String[] cellLines = splitCells.get(col);
                String text = lineIdx < cellLines.length ? cellLines[lineIdx] : "";
                Align align = columnAlignments.getOrDefault(col, defaultAlign);
                sb.append(pad).append(padCell(text, widths[col], align)).append(pad).append('|');
            }
        }
    }

    private static String[] splitLines(String text) {
        if (text == null || text.isEmpty()) {
            return new String[]{""};
        }
        return text.split("\\R", -1);
    }

    private static String padCell(String text, int width, Align align) {
        int remaining = width - text.length();
        if (remaining <= 0) {
            return text;
        }
        return switch (align) {
            case LEFT -> text + " ".repeat(remaining);
            case RIGHT -> " ".repeat(remaining) + text;
            case CENTER -> {
                int left = remaining / 2;
                int right = remaining - left;
                yield " ".repeat(left) + text + " ".repeat(right);
            }
        };
    }
}
