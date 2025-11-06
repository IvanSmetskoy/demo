package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса Calculator
 */
public class CalculatorTest {

    private Calculator calculator;

    @BeforeEach
    public void setUp() {
        calculator = new Calculator();
    }

    @Test
    public void testAdd() {
        assertEquals(8.0, calculator.add(5, 3), 0.001);
        assertEquals(0.0, calculator.add(-5, 5), 0.001);
        assertEquals(-8.0, calculator.add(-5, -3), 0.001);
    }

    @Test
    public void testSubtract() {
        assertEquals(2.0, calculator.subtract(5, 3), 0.001);
        assertEquals(-10.0, calculator.subtract(-5, 5), 0.001);
        assertEquals(-2.0, calculator.subtract(-5, -3), 0.001);
    }

    @Test
    public void testMultiply() {
        assertEquals(15.0, calculator.multiply(5, 3), 0.001);
        assertEquals(-15.0, calculator.multiply(-5, 3), 0.001);
        assertEquals(0.0, calculator.multiply(5, 0), 0.001);
    }

    @Test
    public void testDivide() {
        assertEquals(2.0, calculator.divide(6, 3), 0.001);
        assertEquals(-2.5, calculator.divide(-5, 2), 0.001);
        assertEquals(2.5, calculator.divide(5, 2), 0.001);
    }

    @Test
    public void testDivideByZero() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            calculator.divide(5, 0);
        });
        assertTrue(exception.getMessage().contains("Деление на ноль невозможно"));
    }

    @Test
    public void testPower() {
        assertEquals(8.0, calculator.power(2, 3), 0.001);
        assertEquals(1.0, calculator.power(5, 0), 0.001);
        assertEquals(0.25, calculator.power(2, -2), 0.001);
    }

    @Test
    public void testSqrt() {
        assertEquals(3.0, calculator.sqrt(9), 0.001);
        assertEquals(5.0, calculator.sqrt(25), 0.001);
        assertEquals(0.0, calculator.sqrt(0), 0.001);
    }

    @Test
    public void testSqrtNegativeNumber() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            calculator.sqrt(-1);
        });
        assertTrue(exception.getMessage().contains("Нельзя извлечь корень из отрицательного числа"));
    }
}
