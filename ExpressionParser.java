
public class ExpressionParser {

    private final String input;
    private final double x;
    private int position = 0;

    public ExpressionParser(String input, double x) {
        this.input = input.replace(" ", "").toLowerCase();
        this.x = x;
    }

    public double parse() {
        double result = expression();

        if (position != input.length()) {
            throw new IllegalArgumentException(
                "Unexpected input at position " + position
            );
        }

        return result;
    }

    // Addition and subtraction
    private double expression() {
        double result = term();

        while (position < input.length()) {
            if (match('+')) {
                result += term();
            } else if (match('-')) {
                result -= term();
            } else {
                break;
            }
        }

        return result;
    }

    // Multiplication, division and implicit multiplication
    private double term() {
        double result = unary();

        while (position < input.length()) {

            if (match('*')) {
                result *= unary();
            } else if (match('/')) {
                result /= unary();
            } else if (match('%')) {
                result %= unary();
            } else if (startsImplicitFactor()) {
                // Examples: 3x, 2sin(x), 3pi, 2(x+1)
                result *= unary();
            } else {
                break;
            }
        }

        return result;
    }

    private boolean startsImplicitFactor() {

        if (position >= input.length()) {
            return false;
        }

        char c = input.charAt(position);

        return Character.isLetter(c) ||
               Character.isDigit(c) ||
               c == '.' ||
               c == '(';
    }

    // Positive and negative values
    private double unary() {

        if (match('+')) {
            return unary();
        }

        if (match('-')) {
            return -unary();
        }

        return power();
    }

    // Exponents
    private double power() {

        double base = primary();

        if (match('^')) {
            return Math.pow(base, unary());
        }

        return base;
    }

    // Numbers, variables, constants and functions
    private double primary() {

        // Parentheses
        if (match('(')) {

            double result = expression();

            expect(')');

            return result;
        }

        // Numbers
        if (position < input.length() &&
            (Character.isDigit(input.charAt(position)) ||
             input.charAt(position) == '.')) {

            int start = position;

            while (position < input.length() &&
                   (Character.isDigit(input.charAt(position)) ||
                    input.charAt(position) == '.')) {

                position++;
            }

            return Double.parseDouble(
                input.substring(start, position)
            );
        }

        // Variables, constants and functions
        if (position < input.length() &&
            Character.isLetter(input.charAt(position))) {

            int start = position;

            while (position < input.length() &&
                   Character.isLetter(input.charAt(position))) {

                position++;
            }

            String name = input.substring(start, position);

            // Variables and constants
            if (name.equals("x")) return x;
            if (name.equals("pi")) return Math.PI;
            if (name.equals("e")) return Math.E;

            // Function powers: cos^2(3x)
            double functionPower = 1;

            if (match('^')) {
                functionPower = unary();
            }

            // Function arguments
            expect('(');

            double value = expression();

            expect(')');

            double result = applyFunction(name, value);

            return Math.pow(result, functionPower);
        }

        throw new IllegalArgumentException(
            "Invalid mathematical expression"
        );
    }

    // Mathematical functions
    private double applyFunction(String name, double value) {

        switch (name) {

            // Basic trigonometry
            case "sin": return Math.sin(value);
            case "cos": return Math.cos(value);
            case "tan": return Math.tan(value);

            // Reciprocal trigonometry
            case "csc": return 1.0 / Math.sin(value);
            case "sec": return 1.0 / Math.cos(value);
            case "cot": return Math.cos(value) / Math.sin(value);

            // Inverse trigonometry
            case "asin":
            case "arcsin":
                return Math.asin(value);

            case "acos":
            case "arccos":
                return Math.acos(value);

            case "atan":
            case "arctan":
                return Math.atan(value);

            // Inverse reciprocal trigonometry
            case "acsc":
            case "arccsc":
                if (Math.abs(value) < 1)
                    throw new IllegalArgumentException("Domain error");
                return Math.asin(1.0 / value);

            case "asec":
            case "arcsec":
                if (Math.abs(value) < 1)
                    throw new IllegalArgumentException("Domain error");
                return Math.acos(1.0 / value);

            case "acot":
            case "arccot":
                return Math.atan2(1.0, value);

            // Hyperbolic functions
            case "sinh": return Math.sinh(value);
            case "cosh": return Math.cosh(value);
            case "tanh": return Math.tanh(value);

            case "csch": return 1.0 / Math.sinh(value);
            case "sech": return 1.0 / Math.cosh(value);
            case "coth": return Math.cosh(value) / Math.sinh(value);

            // Inverse hyperbolic functions
            case "asinh":
                return Math.copySign(
                    Math.log(Math.abs(value) +
                    Math.sqrt(value * value + 1)),
                    value
                );

            case "acosh":
                if (value < 1)
                    throw new IllegalArgumentException("Domain error");

                return Math.log(
                    value + Math.sqrt(value * value - 1)
                );

            case "atanh":
                if (Math.abs(value) >= 1)
                    throw new IllegalArgumentException("Domain error");

                return 0.5 * Math.log(
                    (1 + value) / (1 - value)
                );

            // Other mathematical functions
            case "sqrt": return Math.sqrt(value);
            case "abs": return Math.abs(value);
            case "log": return Math.log10(value);
            case "ln": return Math.log(value);
            case "exp": return Math.exp(value);
            case "floor": return Math.floor(value);
            case "ceil": return Math.ceil(value);

            default:
                throw new IllegalArgumentException(
                    "Unknown function: " + name
                );
        }
    }

    private boolean match(char expected) {

        if (position < input.length() &&
            input.charAt(position) == expected) {

            position++;

            return true;
        }

        return false;
    }

    private void expect(char expected) {

        if (!match(expected)) {

            throw new IllegalArgumentException(
                "Expected: " + expected
            );
        }
    }
}
