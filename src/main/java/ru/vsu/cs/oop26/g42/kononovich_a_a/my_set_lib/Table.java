package ru.vsu.cs.oop26.g42.kononovich_a_a.my_set_lib;

import java.util.*;

public class Table {
    private ArrayList<String> columns = new ArrayList<>();
    private ArrayList<ArrayList<String>> rows = new ArrayList<>();

    public Table(String... columnNames) {
        for (int i = 0; i < columnNames.length; i++) {
            if (columns.contains(columnNames[i])) {
                throw new IllegalArgumentException(
                        "Столбец с именем " + columnNames[i] + " уже есть");
            }
            columns.add(columnNames[i]);
        }
    }

    public int rowCount() {
        return rows.size();
    }

    public int columnCount() {
        return columns.size();
    }

    public void addRow(String... values) {
        if (values.length != columns.size()) {
            throw new IllegalArgumentException(
                    "В строке должно быть " + columns.size() + " значений, а передано " + values.length);
        }
        ArrayList<String> row = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                throw new IllegalArgumentException(
                        "Значение в столбце " + columns.get(i) + " не может быть null");
            }
            row.add(values[i]);
        }
        rows.add(row);
    }

    public Table select(int[] rowNumbers, String[] columnNames) {
        int[] columnNumbers = new int[columnNames.length];
        for (int i = 0; i < columnNames.length; i++) {
            columnNumbers[i] = requireColumn(columnNames[i]);
        }
        return selectByIndex(rowNumbers, columnNumbers);
    }

    public Table selectRows(int... rowNumbers) {
        return selectByIndex(rowNumbers, allColumnNumbers());
    }

    public Table selectColumns(String... columnNames) {
        return select(allRowNumbers(), columnNames);
    }

    public Table selectRowsWhere(String columnName, String value) {
        int c = requireColumn(columnName);
        ArrayList<Integer> found = new ArrayList<>();
        for (int r = 0; r < rows.size(); r++) {
            if (rows.get(r).get(c).equals(value)) {
                found.add(r);
            }
        }
        return selectRows(toArray(found));
    }

    public Table selectColumnsWhere(int rowNumber, String value) {
        checkRow(rowNumber);
        ArrayList<Integer> found = new ArrayList<>();
        for (int c = 0; c < columns.size(); c++) {
            if (rows.get(rowNumber).get(c).equals(value)) {
                found.add(c);
            }
        }
        return selectByIndex(allRowNumbers(), toArray(found));
    }

    public Map<String, Table> groupRowsByColumn(String columnName) {
        int c = requireColumn(columnName);
        ArrayList<String> uniqueKeys = new ArrayList<>();
        for (int r = 0; r < rows.size(); r++) {
            String key = rows.get(r).get(c);
            if (!uniqueKeys.contains(key)) {
                uniqueKeys.add(key);
            }
        }

        Map<String, Table> result = new LinkedHashMap<>();
        for (int i = 0; i < uniqueKeys.size(); i++) {
            String key = uniqueKeys.get(i);
            result.put(key, selectRowsWhere(columnName, key));
        }
        return result;
    }

    public Map<String, Table> groupColumnsByRow(int rowNumber) {
        checkRow(rowNumber);
        ArrayList<String> uniqueKeys = new ArrayList<>();
        for (int c = 0; c < columns.size(); c++) {
            String key = rows.get(rowNumber).get(c);
            if (!uniqueKeys.contains(key)) {
                uniqueKeys.add(key);
            }
        }

        Map<String, Table> result = new LinkedHashMap<>();
        for (int i = 0; i < uniqueKeys.size(); i++) {
            String key = uniqueKeys.get(i);
            result.put(key, selectColumnsWhere(rowNumber, key));
        }
        return result;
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
        int c = columns.indexOf(columnName);
        if (c < 0) {
            throw new IllegalArgumentException("Нет столбца с именем: " + columnName);
        }
        return c;
    }

    private Table selectByIndex(int[] rowNumbers, int[] columnNumbers) {
        String[] names = new String[columnNumbers.length];
        for (int i = 0; i < columnNumbers.length; i++) {
            checkColumn(columnNumbers[i]);
            names[i] = columns.get(columnNumbers[i]);
        }
        Table result = new Table(names);
        for (int i = 0; i < rowNumbers.length; i++) {
            checkRow(rowNumbers[i]);
            ArrayList<String> newRow = new ArrayList<>();
            for (int j = 0; j < columnNumbers.length; j++) {
                newRow.add(rows.get(rowNumbers[i]).get(columnNumbers[j]));
            }
            result.rows.add(newRow);
        }
        return result;
    }

    private int[] allColumnNumbers() {
        int[] result = new int[columns.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = i;
        }
        return result;
    }

    private int[] allRowNumbers() {
        int[] result = new int[rows.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = i;
        }
        return result;
    }

    private int[] toArray(ArrayList<Integer> list) {
        int[] result = new int[list.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = list.get(i);
        }
        return result;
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