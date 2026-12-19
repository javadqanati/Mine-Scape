package Rules;

public record AddLife(int amount) implements Action {
    public AddLife {
        if (amount < 1 || amount > 2) throw new IllegalArgumentException("amount must be 1-2");
    }

    @Override
    public void execute(GameContext ctx) {
        ctx.addLife(amount);
    }

    @Override
    public String describe() {
        return "add " + amount + " life";
    }
}