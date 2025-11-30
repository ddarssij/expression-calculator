package com.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tokenizer для разбора математического выражения на токены.
 * 
 * Поддерживает:
 * - Числа (целые и с плавающей точкой)
 * - Операции (+, -, *, /, ^)
 * - Скобки ((, ))
 * - Переменные (буквы и буквы с цифрами)
 * - Функции (sin, cos, tan, sqrt, log, ln, abs и др.)
 */
public class Tokenizer {
    private static final String TOKEN_PATTERN = 
        "\\d+\\.?\\d*" +              // числа
        "|[a-zA-Z_]\\w*" +            // переменные и функции
        "|[+\\-*/^()]" +              // операторы и скобки
        "|\\s+";                      // пробелы

    private static final Pattern pattern = Pattern.compile(TOKEN_PATTERN);

    /**
     * Разбирает выражение на список токенов.
     * 
     * @param expression математическое выражение
     * @return список токенов
     */
    public static List<String> tokenize(String expression) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = pattern.matcher(expression);

        while (matcher.find()) {
            String token = matcher.group();
            // пропускаем пробелы
            if (!token.trim().isEmpty()) {
                tokens.add(token);
            }
        }

        return tokens;
    }

    /**
     * Проверяет, является ли токен числом.
     * 
     * @param token токен
     * @return true если токен это число
     */
    public static boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Проверяет, является ли токен переменной.
     * 
     * @param token токен
     * @return true если токен это переменная
     */
    public static boolean isVariable(String token) {
        return token.matches("[a-zA-Z_]\\w*") && !FunctionRegistry.isFunction(token);
    }

    /**
     * Проверяет, является ли токен оператором.
     * 
     * @param token токен
     * @return true если токен это оператор
     */
    public static boolean isOperator(String token) {
        return token.matches("[+\\-*/^]");
    }

    /**
     * Проверяет, является ли токен открывающей скобкой.
     * 
     * @param token токен
     * @return true если токен это открывающая скобка
     */
    public static boolean isOpenParen(String token) {
        return token.equals("(");
    }

    /**
     * Проверяет, является ли токен закрывающей скобкой.
     * 
     * @param token токен
     * @return true если токен это закрывающая скобка
     */
    public static boolean isCloseParen(String token) {
        return token.equals(")");
    }
}
