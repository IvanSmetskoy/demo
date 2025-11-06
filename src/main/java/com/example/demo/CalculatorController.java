package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для калькулятора
 */
@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    @Autowired
    private Calculator calculator;

    /**
     * Сложение: GET /api/calculator/add?a=5&b=3
     */
    @GetMapping("/add")
    public ResponseEntity<CalculatorResponse> add(
            @RequestParam double a,
            @RequestParam double b) {
        double result = calculator.add(a, b);
        return ResponseEntity.ok(new CalculatorResponse(a, b, result, "addition"));
    }

    /**
     * Вычитание: GET /api/calculator/subtract?a=5&b=3
     */
    @GetMapping("/subtract")
    public ResponseEntity<CalculatorResponse> subtract(
            @RequestParam double a,
            @RequestParam double b) {
        double result = calculator.subtract(a, b);
        return ResponseEntity.ok(new CalculatorResponse(a, b, result, "subtraction"));
    }

    /**
     * Умножение: GET /api/calculator/multiply?a=5&b=3
     */
    @GetMapping("/multiply")
    public ResponseEntity<CalculatorResponse> multiply(
            @RequestParam double a,
            @RequestParam double b) {
        double result = calculator.multiply(a, b);
        return ResponseEntity.ok(new CalculatorResponse(a, b, result, "multiplication"));
    }

    /**
     * Деление: GET /api/calculator/divide?a=6&b=3
     */
    @GetMapping("/divide")
    public ResponseEntity<CalculatorResponse> divide(
            @RequestParam double a,
            @RequestParam double b) {
        try {
            double result = calculator.divide(a, b);
            return ResponseEntity.ok(new CalculatorResponse(a, b, result, "division"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new CalculatorResponse(a, b, 0, "error: " + e.getMessage())
            );
        }
    }

    /**
     * Возведение в степень: GET /api/calculator/power?base=2&exponent=3
     */
    @GetMapping("/power")
    public ResponseEntity<CalculatorResponse> power(
            @RequestParam double base,
            @RequestParam double exponent) {
        double result = calculator.power(base, exponent);
        return ResponseEntity.ok(new CalculatorResponse(base, exponent, result, "power"));
    }

    /**
     * Квадратный корень: GET /api/calculator/sqrt?a=9
     */
    @GetMapping("/sqrt")
    public ResponseEntity<SingleValueResponse> sqrt(@RequestParam double a) {
        try {
            double result = calculator.sqrt(a);
            return ResponseEntity.ok(new SingleValueResponse(a, result, "sqrt"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new SingleValueResponse(a, 0, "error: " + e.getMessage())
            );
        }
    }

    /**
     * Класс для ответа с двумя операндами
     */
    public static class CalculatorResponse {
        private double operand1;
        private double operand2;
        private double result;
        private String operation;

        public CalculatorResponse(double operand1, double operand2, double result, String operation) {
            this.operand1 = operand1;
            this.operand2 = operand2;
            this.result = result;
            this.operation = operation;
        }

        public double getOperand1() { return operand1; }
        public double getOperand2() { return operand2; }
        public double getResult() { return result; }
        public String getOperation() { return operation; }
    }

    /**
     * Класс для ответа с одним операндом
     */
    public static class SingleValueResponse {
        private double operand;
        private double result;
        private String operation;

        public SingleValueResponse(double operand, double result, String operation) {
            this.operand = operand;
            this.result = result;
            this.operation = operation;
        }

        public double getOperand() { return operand; }
        public double getResult() { return result; }
        public String getOperation() { return operation; }
    }
}
