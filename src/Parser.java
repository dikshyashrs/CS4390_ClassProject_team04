/**
 * Recursive-descent parser for basic math expressions.
 */
public class Parser {
    private final String input;
    private int pos;

    public Parser(String input) {
        this.input = input;
        this.pos = 0; // sets current reading position to 0
    }

    // Handles '+' and '-' operations (lower priority)
    public double parseExpression() {
        double result = parseTerm();
        while (hasMore()) {
            char op = peek();
            if (op == '+') {
                advance();
                result += parseTerm();
            } else if (op == '-') {
                advance();
                result -= parseTerm();
            } else {
                break;
            }
        }
        return result;
    }

    // Handles '*' and '/' operations (higher priority)
    private double parseTerm() {
        double result = parseFactor();
        while (hasMore()) {
            char op = peek();
            if (op == '*') {
                advance();
                result *= parseFactor();
            } else if (op == '/') {
                advance();
                double divisor = parseFactor();
                if (divisor == 0) throw new ArithmeticException("division by zero");
                result /= divisor;
            } else {
                break;
            }
        }
        return result;
    }

    // Handles parenthesis, unary minus, or plain number
    private double parseFactor() {
        skipWhitespace();
        if (!hasMore()) throw new IllegalArgumentException("unexpected end of expression");
        // Unary minus
        if (peek() == '-') {
            advance();
            return -parseFactor();
        }
        // Parenthesised sub-expression
        if (peek() == '(') {
            advance(); // consume '('
            double result = parseExpression();
            skipWhitespace();
            if (!hasMore() || peek() != ')') {
                throw new IllegalArgumentException("missing closing parenthesis");
            }
            advance(); // consume ')'
            return result;
        }
        return parseNumber();
    }

    // Reads an integer or decimal literal from the current position. 
    private double parseNumber() {
        skipWhitespace();
        int start = pos;
        while (hasMore() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.')) {
            pos++;
        }
        if (start == pos) {
            throw new IllegalArgumentException(
                    "expected a number at position " + pos +
                            (hasMore() ? " near '" + input.charAt(pos) + "'" : ""));
        }
        return Double.parseDouble(input.substring(start, pos));
    }

    // Skip any whitespace at the current position.
    private void skipWhitespace() {
        while (pos < input.length() && input.charAt(pos) == ' ') pos++;
    }

    // Return the current character without advancing.
    public char peek() {
        skipWhitespace();
        return input.charAt(pos);
    }

    // Advance past the current character.
    private void advance() {
        skipWhitespace();
        pos++;
    }

    // True if there are unprocessed non-whitespace characters remaining.
    public boolean hasMore() {
        int temp = pos;
        while (temp < input.length() && input.charAt(temp) == ' ') temp++;
        return temp < input.length();
    }
}