package com.calculator;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Stack;

/**
 * Парсер выражений с использованием алгоритма Shunting Yard (обратной польской нотации).
 * 
 * Преобразует инфиксную нотацию в постфиксную для удобства вычисления.
 * Поддерживает приоритет операций и скобки.
 */
public class ExpressionParser {

    /**
     * Парсит и вычисляет выражение.
     * 
     * @param expression математическое выражение
     * @param variables карта переменных (может быть null)
     * @return результат вычисления
     * @throws CalculationException если выражение некорректно или произошла ошибка вычисления
     */
    public static double parse(String expression, Map<String, Double> variables) throws CalculationException {
        List<String> tokens = Tokenizer.tokenize(expression);

        // Валидация
        ExpressionValidator.ValidationResult validationResult = ExpressionValidator.validate(tokens);
        if (!validationResult.isValid) {
            throw new CalculationException(validationResult.message);
        }

        // Получение переменных если их нет в карте
        if (variables == null) {
            variables = new java.util.HashMap<>();
        }

        // Преобразование к постфиксной нотации
        Queue<String> postfix = toPostfix(tokens);

        // Вычисление
        return evaluate(postfix, variables);
    }

    /**
     * Преобразует инфиксное выражение в постфиксное (обратная польская нотация).
     * 
     * @param tokens список токенов в инфиксной нотации
     * @return очередь токенов в постфиксной нотации
     * @throws CalculationException если выражение некорректно
     */
    private static Queue<String> toPostfix(List<String> tokens) throws CalculationException {
        Queue<String> output = new LinkedList<>();
        Stack<String> operators = new Stack<>();

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (Tokenizer.isNumber(token)) {
                output.add(token);
            } else if (Tokenizer.isVariable(token)) {
                output.add(token);
            } else if (FunctionRegistry.isFunction(token)) {
                operators.push(token);
            } else if (Tokenizer.isOperator(token)) {
                // Обработка унарного минуса
                if (token.equals("-") && (i == 0 || isOperatorOrOpenParen(tokens.get(i - 1)))) {
                    output.add("0");
                    operators.push("-");
                } else {
                    int precedence = getPrecedence(token);
                    while (!operators.empty() && !Tokenizer.isOpenParen(operators.peek()) &&
                            !FunctionRegistry.isFunction(operators.peek()) &&
                            getPrecedence(operators.peek()) >= precedence) {
                        output.add(operators.pop());
                    }
                    operators.push(token);
                }
            } else if (Tokenizer.isOpenParen(token)) {
                operators.push(token);
            } else if (Tokenizer.isCloseParen(token)) {
                while (!operators.empty() && !Tokenizer.isOpenParen(operators.peek())) {
                    output.add(operators.pop());
                }
                if (operators.empty()) {
                    throw new CalculationException("Несоответствие скобок");
                }
                operators.pop(); // удаляем открывающую скобку
                
                if (!operators.empty() && FunctionRegistry.isFunction(operators.peek())) {
                    output.add(operators.pop());
                }
            }
        }

        while (!operators.empty()) {
            String op = operators.pop();
            if (Tokenizer.isOpenParen(op) || Tokenizer.isCloseParen(op)) {
                throw new CalculationException("Несоответствие скобок");
            }
            output.add(op);
        }

        return output;
    }

    /**
     * Вычисляет выражение в постфиксной нотации.
     * 
     * @param postfix очередь в постфиксной нотации
     * @param variables карта переменных
     * @return результат вычисления
     * @throws CalculationException если произошла ошибка вычисления
     */
    private static double evaluate(Queue<String> postfix, Map<String, Double> variables) throws CalculationException {
        Stack<Double> stack = new Stack<>();

        while (!postfix.isEmpty()) {
            String token = postfix.poll();

            if (Tokenizer.isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (Tokenizer.isVariable(token)) {
                Double value = variables.get(token);
                if (value == null) {
                    throw new CalculationException("Переменная не определена: " + token);
                }
                stack.push(value);
            } else if (FunctionRegistry.isFunction(token)) {
                if (stack.isEmpty()) {
                    throw new CalculationException("Ошибка в функции: " + token);
                }
                double arg = stack.pop();
                double result = FunctionRegistry.applyFunction(token, arg);
                stack.push(result);
            } else if (Tokenizer.isOperator(token)) {
                if (stack.size() < 2) {
                    throw new CalculationException("Ошибка в операторе: " + token);
                }
                double b = stack.pop();
                double a = stack.pop();
                double result = applyOperator(token, a, b);
                stack.push(result);
            }
        }

        if (stack.size() != 1) {
            throw new CalculationException("Ошибка парсинга выражения");
        }

        return stack.pop();
    }

    /**
     * Применяет оператор к двум операндам.
     * 
     * @param op оператор
     * @param a первый операнд
     * @param b второй операнд
     * @return результат операции
     * @throws CalculationException если оператор неизвестен или произошла ошибка
     */
    private static double applyOperator(String op, double a, double b) throws CalculationException {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    throw new CalculationException("Деление на ноль");
                }
                return a / b;
            case "^":
                return Math.pow(a, b);
            default:
                throw new CalculationException("Неизвестный оператор: " + op);
        }
    }

    /**
     * Возвращает приоритет оператора.
     * 
     * @param op оператор
     * @return приоритет (выше число - выше приоритет)
     */
    private static int getPrecedence(String op) {
        switch (op) {
            case "+":
            case "-":
                return 1;
            case "*":
            case "/":
                return 2;
            case "^":
                return 3;
            default:
                return 0;
        }
    }

    /**
     * Проверяет, является ли токен оператором или открывающей скобкой.
     * 
     * @param token токен
     * @return true если это оператор или открывающая скобка
     */
    private static boolean isOperatorOrOpenParen(String token) {
        return Tokenizer.isOperator(token) || Tokenizer.isOpenParen(token) || 
               FunctionRegistry.isFunction(token);
    }
}

/**
 * Исключение при вычислении выражения.
 */
class CalculationException extends Exception {
    /**
     * Конструктор исключения.
     * 
     * @param message сообщение об ошибке
     */
    public CalculationException(String message) {
        super(message);
    }

    /**
     * Конструктор исключения с причиной.
     * 
     * @param message сообщение об ошибке
     * @param cause причина исключения
     */
    public CalculationException(String message, Throwable cause) {
        super(message, cause);
    }
}
