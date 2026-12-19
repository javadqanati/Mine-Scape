package Rules;

public record Comparison(String variable, Operator op, int value) implements Condition {
    @Override
    public boolean test(GameContext ctx) {
        return op.apply(ctx.get(variable), value);
    }

    @Override
    public String describe() {
        return variable + " " + op.symbol() + " " + value;
    }
}