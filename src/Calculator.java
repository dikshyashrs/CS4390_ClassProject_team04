/**
 * Validates input, manages errors, returns final integer
 * Delegates expression parsing to Parser.java
 */
public class Calculator {

    /**
     * Evaluates a math expression string and returns the integer result
     * @param mathString the expression to evaluate 
     * @return the integer result, or null if the expression is invalid
     */
    public static Integer calculate(String mathString) {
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
            return (int) result;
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
     * @param mathString the expression to validate
     * @return true if the format looks valid
     */
    public static boolean isValidExpression(String mathString) {
        if (mathString == null || mathString.isBlank()) 
            return false;
        return mathString.matches("[0-9+\\-*/().\\s]+");
    }

    // Test purpose only!
    public static void main(String[] args) {
        String[] tests = {
            "3 + 4",             // 7
            "10 - 3 * 2",        // 4
            "(10 - 3) * 2",      // 14
            "100 / 4 / 5",       // 5
            "-3 + 10",           // 7
            "2 * (3 + (4 - 1))", // 12
            "7 / 0",             // null
            "",                  // null
            "5 +",               // null
            "3.7 + 1.3",         // 5
        };

        for (String t : tests) {
            System.out.printf("%-25s => %s%n", "\"" + t + "\"", calculate(t));
        }
    }
}