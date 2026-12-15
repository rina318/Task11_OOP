package ru.vsu.cs.oop26.g42.kononovich_a_a.my_set_lib;

import java.util.ArrayList;

public class Table {
    private ArrayList<String> columns = new ArrayList<>();
    private ArrayList<ArrayList<String>> rows = new ArrayList<>();

    public Table(String... columnNames) {
        for (int i = 0; i < columnNames.length; i++) {
            columns.add(columnNames[i]);
        }
    }

    public int rowCount() {
        return rows.size();
    }

    public int columnCount() {
        return columns.size();
    }

    public int columnIndex(String name) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).equals(name)) {
                return i;
            }
        }
        return -1;
    }
    public void addRow(String...values) {
        if (values.length != columns.size()) {
            throw new IllegalArgumentException(
                    "В строке должно быть " + columns.size() + " значений, а передано " + values.length);
        }
        ArrayList<String> row = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            row.add(values[i]);
        }
        rows.add(row);
    }

    public String get(int rowNumber, String columnName) {
        int c = requireColumn(columnName);
        checkRow(rowNumber);
        return rows.get(rowNumber).get(c);
    }

    public String get(int rowNumber, int columnNumber) {
        checkRow(rowNumber);
        checkColumn(columnNumber);
        return rows.get(rowNumber).get(columnNumber);
    }

    public String getColumnName(int columnNumber) {
        checkColumn(columnNumber);
        return columns.get(columnNumber);
    }

    public ArrayList<String> getRow(int rowNumber) {
        checkRow(rowNumber);
        return new ArrayList<>(rows.get(rowNumber));
    }

    public ArrayList<String> getColumn(String columnName) {
        int c = requireColumn(columnName);
        ArrayList<String> result = new ArrayList<>();
        for (int r = 0; r < rows.size(); r++) {
            result.add(rows.get(r).get(c));
        }
        return result;
    }

    private void checkRow(int rowNumber) {
        if (rowNumber < 0 || rowNumber >= rows.size()) {
            throw new IndexOutOfBoundsException("Нет строки с номером " + rowNumber);
        }
    }

    private void checkColumn(int columnNumber) {
        if (columnNumber < 0 || columnNumber >= columns.size()) {
            throw new IndexOutOfBoundsException("Нет столбца с номером " + columnNumber);
        }
    }

    private int requireColumn(String columnName) {
        int c = columnIndex(columnName);
        if (c < 0) {
            throw new IllegalArgumentException("Нет столбца с именем: " + columnName);
        }
        return c;
    }

    public void print() {
        for (int c = 0; c < columns.size(); c++) {
            System.out.print(String.format("%-12s", columns.get(c)));
        }
        System.out.println();
        for (int r = 0; r < rows.size(); r++) {
            for (int c = 0; c < columns.size(); c++) {
                System.out.print(String.format("%-12s", rows.get(r).get(c)));
            }
            System.out.println();
        }
        System.out.println();
    }
}