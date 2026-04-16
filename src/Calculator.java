/**
 * Validates input, manages errors, returns final integer
 * Delegates expression parsing to Parser.java
 */
public class Calculator {

    /**
     * Evaluates a math expression string and returns the integer result
     *
     * @param mathString the expression to evaluate
     * @return the integer result, or null if the expression is invalid
     */
    public static Double calculate(String mathString) {
        if (mathString == null || mathString.isBlank()) {
            System.out.println("Error: empty expression");
            return null;
        }
        try {
            Parser parser = new Parser(mathString.trim());
            double result = parser.parseExpression();
            if (parser.hasMore()) {
                System.out.println("Error: unexpected character '" + parser.peek() + "' in expression");
                return null;
            }
            return result;
        } catch (ArithmeticException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println("Error: invalid expression - " + e.getMessage());
            return null;
        }
    }

    /**
     * Checking to confirm string contains only legal characters before parsing
     *
     * @param mathString the expression to validate
     * @return true if the format looks valid
     */
    public static boolean isValidExpression(String mathString) {
        if (mathString == null || mathString.isBlank())
            return false;
        if (!mathString.matches("[0-9+\\-*/().\\s]+"))
            return false;
        // Each number must be 15 digits or less to prevent double precision loss
        String[] numbers = mathString.split("[+\\-*/().\\s]+");
        for (String num : numbers) {
            if (!num.isEmpty() && num.length() > 15)
                return false;
        }
        return true;
    }

    // Test purpose only
    public static void main(String[] args) {
        String[] tests = {
                "3 + 4",             // 7.0
                "10 - 3 * 2",        // 4.0
                "(10 - 3) * 2",      // 14.0
                "100 / 4 / 5",       // 5.0
                "-3 + 10",           // 7.0
                "2 * (3 + (4 - 1))", // 12.0
                "7 / 0",             // null
                "",                  // null
                "5 +",               // null
                "3.7 + 1.3",         // 5.0
                "1111111111111112222222 + 2222222222222222222" // null
        };

        for (String t : tests) {
            // mirror what TCPClient does, validate before calculating
            if (!t.isEmpty() && !isValidExpression(t)) {
                System.out.printf("%-45s => null (invalid expression)%n", "\"" + t + "\"");
            } else {
                System.out.printf("%-45s => %s%n", "\"" + t + "\"", calculate(t));
            }
        }
    }
}