package com.calculator;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Валидатор математических выражений.
 * 
 * Проверяет:
 * - Корректность скобок (открытие и закрытие)
 * - Корректность операторов (не может быть рядом несколько операторов)
 * - Корректность функций (функция должна быть за скобками)
 * - Корректность последовательности токенов
 */
public class ExpressionValidator {

    /**
     * Валидирует выражение.
     * 
     * @param tokens список токенов выражения
     * @return результат валидации
     */
    public static ValidationResult validate(List<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return new ValidationResult(false, "Выражение пусто");
        }

        // Проверка скобок
        ValidationResult bracketsCheck = validateBrackets(tokens);
        if (!bracketsCheck.isValid) {
            return bracketsCheck;
        }

        // Проверка структуры токенов
        ValidationResult structureCheck = validateStructure(tokens);
        if (!structureCheck.isValid) {
            return structureCheck;
        }

        return new ValidationResult(true, "Выражение корректно");
    }

    /**
     * Проверяет корректность скобок.
     * 
     * @param tokens список токенов
     * @return результат проверки
     */
    private static ValidationResult validateBrackets(List<String> tokens) {
        int openCount = 0;
        int closeCount = 0;

        for (String token : tokens) {
            if (Tokenizer.isOpenParen(token)) {
                openCount++;
            } else if (Tokenizer.isCloseParen(token)) {
                closeCount++;
                if (closeCount > openCount) {
                    return new ValidationResult(false, "Закрывающая скобка без открывающей");
                }
            }
        }

        if (openCount != closeCount) {
            return new ValidationResult(false, "Несоответствие скобок");
        }

        return new ValidationResult(true, "Скобки корректны");
    }

    /**
     * Проверяет структуру токенов.
     * 
     * @param tokens список токенов
     * @return результат проверки
     */
    private static ValidationResult validateStructure(List<String> tokens) {
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            String next = i + 1 < tokens.size() ? tokens.get(i + 1) : null;
            String prev = i - 1 >= 0 ? tokens.get(i - 1) : null;

            // Проверка двойных операторов
            if (Tokenizer.isOperator(token)) {
                if (prev == null) {
                    // Унарный минус допустим в начале
                    if (!token.equals("-")) {
                        return new ValidationResult(false, "Оператор в начале выражения: " + token);
                    }
                } else if (Tokenizer.isOperator(prev)) {
                    // Разрешаем унарный минус после оператора или скобки
                    if (!(token.equals("-") || token.equals("+"))) {
                        return new ValidationResult(false, "Два оператора подряд");
                    }
                }
                if (next == null || Tokenizer.isCloseParen(next)) {
                    return new ValidationResult(false, "Оператор в конце выражения");
                }
            }

            // Проверка функций
            if (FunctionRegistry.isFunction(token)) {
                if (next == null || !Tokenizer.isOpenParen(next)) {
                    return new ValidationResult(false, "Функция должна быть за скобками: " + token);
                }
            }

            // Проверка открывающей скобки
            if (Tokenizer.isOpenParen(token)) {
                if (next == null || Tokenizer.isCloseParen(next)) {
                    return new ValidationResult(false, "Пустые скобки");
                }
                if (next != null && Tokenizer.isOperator(next) && !next.equals("-")) {
                    return new ValidationResult(false, "Оператор после открывающей скобки: " + next);
                }
            }

            // Проверка закрывающей скобки
            if (Tokenizer.isCloseParen(token)) {
                if (prev != null && Tokenizer.isOperator(prev)) {
                    return new ValidationResult(false, "Оператор перед закрывающей скобкой");
                }
            }
        }

        return new ValidationResult(true, "Структура корректна");
    }

    /**
     * Получает список переменных в выражении.
     * 
     * @param tokens список токенов
     * @return множество переменных
     */
    public static Set<String> getVariables(List<String> tokens) {
        Set<String> variables = new HashSet<>();
        for (String token : tokens) {
            if (Tokenizer.isVariable(token)) {
                variables.add(token);
            }
        }
        return variables;
    }

    /**
     * Результат валидации выражения.
     */
    public static class ValidationResult {
        public final boolean isValid;
        public final String message;

        /**
         * Конструктор результата валидации.
         * 
         * @param isValid корректно ли выражение
         * @param message сообщение об ошибке или подтверждение
         */
        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }
    }
}
