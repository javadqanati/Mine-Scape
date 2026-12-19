package Rules;

public record ClearRocks() implements Action {
    @Override
    public void execute(GameContext ctx) {
        ctx.clearRocks();
    }

    @Override
    public String describe() {
        return "remove all rocks";
    }
}