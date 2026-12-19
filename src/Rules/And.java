package Rules;

public record And(Condition left, Condition right) implements Condition {
    @Override
    public boolean test(GameContext ctx) {
        return left.test(ctx) && right.test(ctx);
    }

    @Override
    public String describe() {
        return "(" + left.describe() + " and " + right.describe() + ")";
    }
}