package com.example.calculator;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


//package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView tvExpression;
    StringBuilder expression = new StringBuilder();
    boolean isResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
    }

    public void onButtonClick(View view) {

        Button button = (Button) view;
        String value = button.getText().toString();

        if (value.equals("C")) {
            expression.setLength(0);
            isResultDisplayed = false;
            updateDisplay();
            return;
        }

        if (value.equals("DEL")) {
            if (isResultDisplayed) {
                expression.setLength(0);
                isResultDisplayed = false;
            } else if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1);
            }

            updateDisplay();
            return;
        }

        if (value.equals("=")) {
            calculateResult();
            return;
        }

        if (isResultDisplayed) {
            if (isOperator(value)) {
                isResultDisplayed = false;
            } else {
                expression.setLength(0);
                isResultDisplayed = false;
            }
        }

        if (expression.toString().equals("Error")) {
            expression.setLength(0);
        }

        if (value.equals(".")) {
            addDecimal();
        } else if (isOperator(value)) {
            addOperator(value);
        } else {
            expression.append(value);
        }

        updateDisplay();
    }

    private boolean isOperator(String value) {
        return value.equals("+") ||
                value.equals("−") ||
                value.equals("×") ||
                value.equals("÷");
    }

    private void addOperator(String operator) {

        if (expression.length() == 0) {
            if (operator.equals("−")) {
                expression.append("-");
            }
            return;
        }

        char last = expression.charAt(expression.length() - 1);

        if (isOperator(String.valueOf(last).replace('-', '−'))) {

            // Allow a negative number after another operator.
            if (operator.equals("−") && last != '-') {
                expression.append("-");
            } else {
                expression.setCharAt(expression.length() - 1,
                        getOperatorSymbol(operator));
            }

        } else {
            expression.append(getOperatorSymbol(operator));
        }
    }

    private char getOperatorSymbol(String operator) {

        switch (operator) {
            case "−": return '-';
            case "×": return '*';
            case "÷": return '/';
            default: return '+';
        }
    }

    private void addDecimal() {

        int start = expression.length() - 1;

        while (start >= 0) {
            char c = expression.charAt(start);

            if (c == '+' || c == '-' || c == '*' || c == '/') {
                // A minus sign can be part of a negative number.
                if (c == '-' && start > 0 &&
                        (expression.charAt(start - 1) == '*' ||
                                expression.charAt(start - 1) == '/')) {
                    start--;
                    continue;
                }
                break;
            }

            start--;
        }

        String currentNumber =
                expression.substring(start + 1);

        if (!currentNumber.contains(".")) {
            if (currentNumber.isEmpty()) {
                expression.append("0.");
            } else {
                expression.append(".");
            }
        }
    }

    private void updateDisplay() {

        if (expression.length() == 0) {
            tvExpression.setText("0");
        } else {
            tvExpression.setText(expression.toString()
                    .replace('*', '×')
                    .replace('/', '÷')
                    .replace('-', '−'));
        }
    }

    private void calculateResult() {

        if (expression.length() == 0) {
            return;
        }

        try {
            String input = expression.toString();

            double result = new CalculatorParser(input).parse();

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new ArithmeticException();
            }

            String answer;

            if (result == Math.floor(result) &&
                    Math.abs(result) < 1e15) {
                answer = String.valueOf((long) result);
            } else {
                answer = String.valueOf(result);
            }

            expression.setLength(0);
            expression.append(answer);

            isResultDisplayed = true;
            updateDisplay();

        } catch (Exception e) {

            expression.setLength(0);
            tvExpression.setText("Error");
            isResultDisplayed = true;
        }
    }

    // Expression parser supporting operator precedence.
    private static class CalculatorParser {

        private final String input;
        private int position = 0;

        CalculatorParser(String input) {
            this.input = input;
        }

        double parse() {

            double result = expression();

            if (position != input.length()) {
                throw new IllegalArgumentException("Invalid expression");
            }

            return result;
        }

        // Addition and subtraction.
        private double expression() {

            double result = term();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator != '+' && operator != '-') {
                    break;
                }

                position++;

                double next = term();

                if (operator == '+') {
                    result += next;
                } else {
                    result -= next;
                }
            }

            return result;
        }

        // Multiplication and division.
        private double term() {

            double result = factor();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator != '*' && operator != '/') {
                    break;
                }

                position++;

                double next = factor();

                if (operator == '*') {
                    result *= next;
                } else {

                    if (next == 0) {
                        throw new ArithmeticException(
                                "Division by zero");
                    }

                    result /= next;
                }
            }

            return result;
        }

        // Numbers and negative numbers.
        private double factor() {

            if (position < input.length() &&
                    input.charAt(position) == '-') {

                position++;
                return -factor();
            }

            int start = position;

            boolean decimalFound = false;

            while (position < input.length()) {

                char c = input.charAt(position);

                if (Character.isDigit(c)) {
                    position++;
                } else if (c == '.' && !decimalFound) {
                    decimalFound = true;
                    position++;
                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException("Invalid number");
            }

            String number = input.substring(start, position);

            if (number.equals(".")) {
                throw new IllegalArgumentException("Invalid number");
            }

            return Double.parseDouble(number);
        }
    }
}
