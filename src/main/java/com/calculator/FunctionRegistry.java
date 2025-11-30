package com.calculator;

import java.util.HashMap;
import java.util.Map;

/**
 * Реестр поддерживаемых математических функций.
 * 
 * Поддерживаемые функции:
 * - sin, cos, tan - тригонометрические функции (аргумент в радианах)
 * - sqrt - корень квадратный
 * - abs - абсолютное значение
 * - log - логарифм по основанию 10
 * - ln - натуральный логарифм
 * - exp - e^x
 * - floor, ceil - функции округления
 */
public class FunctionRegistry {
    private static final Map<String, MathFunction> functions = new HashMap<>();

    static {
        // Тригонометрические функции
        functions.put("sin", Math::sin);
        functions.put("cos", Math::cos);
        functions.put("tan", Math::tan);
        
        // Корень и степень
        functions.put("sqrt", Math::sqrt);
        functions.put("abs", Math::abs);
        
        // Логарифмы
        functions.put("log", Math::log10);
        functions.put("ln", Math::log);
        functions.put("exp", Math::exp);
        
        // Округление
        functions.put("floor", Math::floor);
        functions.put("ceil", Math::ceil);
        functions.put("round", Math::round);
    }

    /**
     * Функциональный интерфейс для математических функций.
     */
    @FunctionalInterface
    public interface MathFunction {
        /**
         * Применяет функцию к значению.
         * 
         * @param value входное значение
         * @return результат функции
         */
        double apply(double value);
    }

    /**
     * Проверяет, является ли имя функцией.
     * 
     * @param name имя функции
     * @return true если это известная функция
     */
    public static boolean isFunction(String name) {
        return functions.containsKey(name);
    }

    /**
     * Возвращает функцию по имени.
     * 
     * @param name имя функции
     * @return функция или null если не найдена
     */
    public static MathFunction getFunction(String name) {
        return functions.get(name);
    }

    /**
     * Применяет функцию к значению.
     * 
     * @param name имя функции
     * @param value значение
     * @return результат применения функции
     * @throws IllegalArgumentException если функция не найдена
     */
    public static double applyFunction(String name, double value) {
        MathFunction func = functions.get(name);
        if (func == null) {
            throw new IllegalArgumentException("Неизвестная функция: " + name);
        }
        return func.apply(value);
    }
}
