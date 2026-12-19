package Rules;

public interface Condition {
    boolean test(GameContext ctx);
    String describe();
}