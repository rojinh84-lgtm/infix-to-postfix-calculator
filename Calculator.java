import java.util.*;

public class Calculator {

    static int prec(String op) {
        switch (op) {
            case "+": case "-": return 1;
            case "*": case "/": return 2;
            case "^": return 3;
            default: return 0;
        }
    }

    static boolean isOp(String t) {
        return t.length() == 1 && "+-*/^".contains(t);
    }

    static boolean isRightAssoc(String op) {
        return op.equals("^");
    }

    static List<String> tokenize(String s) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }

            boolean unaryMinus = c == '-' && i + 1 < s.length()
                    && (Character.isDigit(s.charAt(i + 1)) || s.charAt(i + 1) == '.')
                    && (tokens.isEmpty() || tokens.get(tokens.size() - 1).equals("(")
                        || isOp(tokens.get(tokens.size() - 1)));

            if (Character.isDigit(c) || c == '.' || unaryMinus) {
                int j = i + 1;
                while (j < s.length() && (Character.isDigit(s.charAt(j)) || s.charAt(j) == '.')) j++;
                tokens.add(s.substring(i, j));
                i = j;
            } else if ("+-*/^()".indexOf(c) >= 0) {
                tokens.add(String.valueOf(c));
                i++;
            } else {
                throw new IllegalArgumentException("Invalid character: " + c);
            }
        }
        return tokens;
    }

    static void reduce(Deque<String> operands, Deque<String> operators, boolean postfix) {
        String op = operators.pop();
        if (operands.size() < 2) throw new IllegalArgumentException("Invalid expression.");
        String b = operands.pop();
        String a = operands.pop();
        operands.push(postfix ? a + " " + b + " " + op
                              : op + " " + a + " " + b);
    }

    static String convert(List<String> tokens, boolean postfix) {
        Deque<String> operands = new ArrayDeque<>();
        Deque<String> operators = new ArrayDeque<>();

        for (String t : tokens) {
            if (t.equals("(")) {
                operators.push(t);
            } else if (t.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    reduce(operands, operators, postfix);
                }
                if (operators.isEmpty()) throw new IllegalArgumentException("Unmatched closing parenthesis.");
                operators.pop();
            } else if (isOp(t)) {
                while (!operators.isEmpty() && !operators.peek().equals("(")
                        && (prec(operators.peek()) > prec(t)
                        || (prec(operators.peek()) == prec(t) && !isRightAssoc(t)))) {
                    reduce(operands, operators, postfix);
                }
                operators.push(t);
            } else {
                operands.push(t);
            }
        }

        while (!operators.isEmpty()) {
            if (operators.peek().equals("(")) throw new IllegalArgumentException("Unmatched opening parenthesis.");
            reduce(operands, operators, postfix);
        }

        if (operands.size() != 1) throw new IllegalArgumentException("Invalid expression.");
        return operands.pop();
    }

    static double apply(String op, double a, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Division by zero.");
                return a / b;
            case "^": return Math.pow(a, b);
            default: throw new IllegalArgumentException("Invalid operator: " + op);
        }
    }

    static double evalPostfix(String expr) {
        Deque<Double> st = new ArrayDeque<>();
        for (String t : expr.split("\\s+")) {
            if (isOp(t)) {
                double b = st.pop();
                double a = st.pop();
                st.push(apply(t, a, b));
            } else {
                st.push(Double.parseDouble(t));
            }
        }
        return st.pop();
    }

    static double evalPrefix(String expr) {
        String[] parts = expr.split("\\s+");
        Deque<Double> st = new ArrayDeque<>();
        for (int i = parts.length - 1; i >= 0; i--) {
            String t = parts[i];
            if (isOp(t)) {
                double a = st.pop();
                double b = st.pop();
                st.push(apply(t, a, b));
            } else {
                st.push(Double.parseDouble(t));
            }
        }
        return st.pop();
    }

    static String fmt(double d) {
        return d == Math.floor(d) && !Double.isInfinite(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Postfix / Prefix Calculator ===");
        System.out.println("Operators: + - * / ^ and parentheses | Type 'exit' to quit");

        while (true) {
            System.out.print("\nInfix expression: ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) break;
            if (line.isEmpty()) continue;

            try {
                List<String> tokens = tokenize(line);
                String post = convert(tokens, true);
                String pre = convert(tokens, false);

                System.out.println("Postfix : " + post);
                System.out.println("Prefix  : " + pre);
                System.out.println("Result (Postfix) = " + fmt(evalPostfix(post)));
                System.out.println("Result (Prefix)  = " + fmt(evalPrefix(pre)));
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }
}
