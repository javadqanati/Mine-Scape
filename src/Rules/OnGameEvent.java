package Rules;

public record OnGameEvent(GameEventType type, String text) implements Event {
    @Override
    public boolean isTriggeredBy(GameEventType fired, GameContext ctx) {
        return fired == type;
    }

    @Override
    public String describe() {
        return text;
    }
}