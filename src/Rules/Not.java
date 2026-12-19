package Rules;

public record Not(Condition inner) implements Condition {
    @Override
    public boolean test(GameContext ctx) {
        return !inner.test(ctx);
    }

    @Override
    public String describe() {
        return "not " + inner.describe();
    }
}