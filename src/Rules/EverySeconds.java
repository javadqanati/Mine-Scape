package Rules;

/** An event that happens again and again, every N seconds of play. */
public record EverySeconds(int seconds) implements Event {
    public EverySeconds {
        if (seconds < 1 || seconds > 600) throw new IllegalArgumentException("seconds must be 1-600");
    }

    @Override
    public boolean isTriggeredBy(GameEventType fired, GameContext ctx) {
        return fired == GameEventType.TICK && ctx.getTicks() % ((long) seconds * GameContext.FPS) == 0;
    }

    @Override
    public String describe() {
        return "every " + seconds + " seconds";
    }
}