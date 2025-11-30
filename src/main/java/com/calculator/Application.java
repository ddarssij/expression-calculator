package com.calculator;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Главное приложение калькулятора математических выражений.
 * 
 * Функциональность:
 * - Ввод математических выражений
 * - Поддержка переменных
 * - Поддержка функций (sin, cos, sqrt, log и т.д.)
 * - Валидация и вычисление выражений
 * - Вывод результатов или сообщений об ошибках
 */
public class Application {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Главный метод приложения.
     * 
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║    Калькулятор математических выражений    ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Поддерживаемые операции: +, -, *, /, ^ (степень)");
        System.out.println("Функции: sin, cos, tan, sqrt, abs, log, ln, exp, floor, ceil, round");
        System.out.println("Примеры: 2+2, sin(3.14), sqrt(16), x*2 (где x=5)");
        System.out.println("Введите 'exit' для выхода");
        System.out.println();

        while (true) {
            System.out.print("> Введите выражение: ");
            String expression = scanner.nextLine().trim();

            if (expression.equalsIgnoreCase("exit")) {
                System.out.println("До свидания!");
                break;
            }

            if (expression.isEmpty()) {
                continue;
            }

            try {
                calculateAndDisplay(expression);
            } catch (Exception e) {
                System.err.println("✗ Ошибка: " + e.getMessage());
            }
            System.out.println();
        }

        scanner.close();
    }

    /**
     * Вычисляет выражение и выводит результат.
     * 
     * @param expression математическое выражение
     * @throws CalculationException если выражение некорректно
     */
    private static void calculateAndDisplay(String expression) throws CalculationException {
        // Получение переменных
        Map<String, Double> variables = getVariablesFromExpression(expression);

        // Вычисление
        double result = ExpressionParser.parse(expression, variables);

        // Вывод результата
        System.out.println("✓ Результат: " + formatResult(result));
    }

    /**
     * Получает значения переменных из выражения через пользовательский ввод.
     * 
     * @param expression математическое выражение
     * @return карта переменных и их значений
     * @throws CalculationException если пользователь ввел некорректное значение
     */
    private static Map<String, Double> getVariablesFromExpression(String expression) throws CalculationException {
        Map<String, Double> variables = new HashMap<>();

        // Токенизация и получение переменных
        java.util.List<String> tokens = Tokenizer.tokenize(expression);
        Set<String> vars = ExpressionValidator.getVariables(tokens);

        // Запрос значений переменных у пользователя
        for (String var : vars) {
            System.out.print("  Введите значение для '" + var + "': ");
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                variables.put(var, value);
            } catch (NumberFormatException e) {
                throw new CalculationException("Некорректное значение переменной: " + var);
            }
        }

        return variables;
    }

    /**
     * Форматирует результат для вывода.
     * 
     * @param result результат вычисления
     * @return отформатированная строка
     */
    private static String formatResult(double result) {
        // Если число целое, выводим без точки
        if (result == (long) result) {
            return String.format("%d", (long) result);
        }
        // Иначе выводим с ограничением до 10 знаков после запятой
        return String.format("%.10g", result);
    }
}
