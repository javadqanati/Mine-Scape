package Rules;

public interface Event {
    boolean isTriggeredBy(GameEventType fired, GameContext ctx);
    String describe();
}