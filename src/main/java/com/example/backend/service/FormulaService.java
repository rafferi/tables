package com.example.backend.service;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class FormulaService {

    public String evaluate(String cell, Map<String, String> table) {
        try {
            return evaluate(cell, table, new HashSet<>());
        } catch (Exception e) {
            return "#ERROR";
        }
    }

    private String evaluate(String cell, Map<String, String> table, Set<String> visited) {
        if (visited.contains(cell)) {
            throw new RuntimeException("Cycle detected");
        }

        visited.add(cell);

        String value = table.get(cell);
        if (value == null || value.isBlank()) {
            return "";
        }

        value = value.trim();

        if (!value.startsWith("=")) {
            return value;
        }

        String expression = value.substring(1);
        double result = evaluateExpression(expression, table, visited);

        return formatResult(result);
    }

    private double evaluateExpression(String expr, Map<String, String> table, Set<String> visited) {
        expr = expr.replaceAll("\\s+", "");

        // Скобки
        while (expr.contains("(")) {
            int close = expr.indexOf(")");
            int open = expr.lastIndexOf("(", close);

            if (open == -1) {
                throw new RuntimeException("Mismatched parentheses");
            }

            String inside = expr.substring(open + 1, close);
            double value = evaluateExpression(inside, table, visited);

            expr = expr.substring(0, open)
                    + value
                    + expr.substring(close + 1);
        }

        // +
        if (expr.contains("+")) {
            String[] parts = expr.split("\\+", 2);
            return evaluateExpression(parts[0], table, visited)
                    + evaluateExpression(parts[1], table, visited);
        }

        // -
        if (expr.contains("-")) {
            String[] parts = expr.split("-", 2);
            return evaluateExpression(parts[0], table, visited)
                    - evaluateExpression(parts[1], table, visited);
        }

        // *
        if (expr.contains("*")) {
            String[] parts = expr.split("\\*", 2);
            return evaluateExpression(parts[0], table, visited)
                    * evaluateExpression(parts[1], table, visited);
        }

        // /
        if (expr.contains("/")) {
            String[] parts = expr.split("/", 2);
            double divisor = evaluateExpression(parts[1], table, visited);
            if (divisor == 0) {
                throw new ArithmeticException("Division by zero");
            }
            return evaluateExpression(parts[0], table, visited) / divisor;
        }

        return resolve(expr, table, visited);
    }

    private double resolve(String token, Map<String, String> table, Set<String> visited) {
        if (token.matches("-?\\d+(\\.\\d+)?")) {
            return Double.parseDouble(token);
        }

        String value = evaluate(token, table, visited);
        if (value.isBlank() || value.equals("#ERROR")) {
            throw new RuntimeException("Invalid reference");
        }

        return Double.parseDouble(value);
    }

    private String formatResult(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
