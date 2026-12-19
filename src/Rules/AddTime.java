package Rules;

public record AddTime(int seconds) implements Action {
    public AddTime {
        if (seconds < 1 || seconds > 30) throw new IllegalArgumentException("seconds must be 1-30");
    }

    @Override
    public void execute(GameContext ctx) {
        ctx.addTime(seconds);
    }

    @Override
    public String describe() {
        return "add " + seconds + " seconds";
    }
}