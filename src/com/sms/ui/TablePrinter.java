package com.sms.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility for rendering beautiful ASCII tables in console applications.
 */
public class TablePrinter {
    private final List<String> headers = new ArrayList<>();
    private final List<List<String>> rows = new ArrayList<>();

    public TablePrinter(String... headers) {
        this.headers.addAll(Arrays.asList(headers));
    }

    public void addRow(String... cells) {
        rows.add(Arrays.asList(cells));
    }

    public void print() {
        if (headers.isEmpty() && rows.isEmpty()) {
            System.out.println("(No data to display)");
            return;
        }

        int colCount = headers.size();
        for (List<String> row : rows) {
            colCount = Math.max(colCount, row.size());
        }

        int[] colWidths = new int[colCount];

        for (int i = 0; i < headers.size(); i++) {
            colWidths[i] = Math.max(colWidths[i], headers.get(i).length());
        }

        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                String val = row.get(i) != null ? row.get(i) : "";
                colWidths[i] = Math.max(colWidths[i], val.length());
            }
        }

        // Add padding
        for (int i = 0; i < colCount; i++) {
            colWidths[i] += 2;
        }

        String border = buildBorder(colWidths);

        System.out.println(border);
        if (!headers.isEmpty()) {
            System.out.println(buildRow(headers, colWidths));
            System.out.println(border);
        }

        for (List<String> row : rows) {
            System.out.println(buildRow(row, colWidths));
        }
        System.out.println(border);
    }

    private String buildBorder(int[] colWidths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : colWidths) {
            sb.append("-".repeat(width)).append("+");
        }
        return sb.toString();
    }

    private String buildRow(List<String> row, int[] colWidths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < colWidths.length; i++) {
            String val = (i < row.size() && row.get(i) != null) ? row.get(i) : "";
            int padding = colWidths[i] - val.length();
            int padLeft = 1;
            int padRight = Math.max(0, padding - padLeft);
            sb.append(" ".repeat(padLeft)).append(val).append(" ".repeat(padRight)).append("|");
        }
        return sb.toString();
    }
}
