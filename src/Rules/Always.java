package Rules;

public record Always() implements Condition {
    @Override
    public boolean test(GameContext ctx) {
        return true;
    }

    @Override
    public String describe() {
        return "always";
    }
}