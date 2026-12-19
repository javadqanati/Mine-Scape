package Rules;

public interface Action {
    void execute(GameContext ctx);
    String describe();
}