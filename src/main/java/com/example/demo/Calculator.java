package com.example.demo;

import org.springframework.stereotype.Service;

/**
 * Простой калькулятор с базовыми математическими операциями
 */
@Service
public class Calculator {

    /**
     * Сложение двух чисел
     */
    public double add(double a, double b) {
        return a + b;
    }

    /**
     * Вычитание двух чисел
     */
    public double subtract(double a, double b) {
        return a - b;
    }

    /**
     * Умножение двух чисел
     */
    public double multiply(double a, double b) {
        return a * b;
    }

    /**
     * Деление двух чисел
     */
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Деление на ноль невозможно");
        }
        return a / b;
    }

    /**
     * Возведение в степень
     */
    public double power(double base, double exponent) {
        return Math.pow(base, exponent);
    }

    /**
     * Квадратный корень
     */
    public double sqrt(double a) {
        if (a < 0) {
            throw new IllegalArgumentException("Нельзя извлечь корень из отрицательного числа");
        }
        return Math.sqrt(a);
    }
}
