package chat.util;

import java.util.Stack;

// Clase que evalúa expresiones matemáticas simples
public class ExpressionEvaluator {

    public static double evaluate(String expression) {

        Stack<Double> valores = new Stack<>();
        Stack<Character> operadores = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {

            char c = expression.charAt(i);

            if (Character.isDigit(c)) {
                String num = "";

                while (i < expression.length() && Character.isDigit(expression.charAt(i))) {
                    num += expression.charAt(i);
                    i++;
                }

                i--;
                valores.push(Double.parseDouble(num));
            }

            else if (c == '+' || c == '-' || c == '*' || c == '/') {

                while (!operadores.isEmpty()) {
                    double b = valores.pop();
                    double a = valores.pop();
                    char op = operadores.pop();
                    valores.push(applyOp(op, a, b));
                }

                operadores.push(c);
            }
        }

        while (!operadores.isEmpty()) {
            double b = valores.pop();
            double a = valores.pop();
            char op = operadores.pop();
            valores.push(applyOp(op, a, b));
        }

        return valores.pop();
    }

    private static double applyOp(char op, double a, double b) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return a / b;
        }
        return 0;
    }
}