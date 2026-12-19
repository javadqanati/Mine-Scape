package Rules;

import java.util.function.BiPredicate;

public enum Operator {
    LT("<", (a, b) -> a < b),
    LE("<=", (a, b) -> a <= b),
    GT(">", (a, b) -> a > b),
    GE(">=", (a, b) -> a >= b),
    EQ("==", (a, b) -> a.equals(b)),
    NE("!=", (a, b) -> !a.equals(b));

    private final String symbol;
    private final BiPredicate<Integer, Integer> test;

    Operator(String symbol, BiPredicate<Integer, Integer> test) {
        this.symbol = symbol;
        this.test = test;
    }

    public boolean apply(int a, int b) {
        return test.test(a, b);
    }

    public String symbol() {
        return symbol;
    }

    public static Operator fromSymbol(String s) throws RuleSyntaxException {
        for (Operator o : values()) {
            if (o.symbol.equals(s)) return o;
        }
        throw new RuleSyntaxException("Unknown operator: " + s);
    }
}