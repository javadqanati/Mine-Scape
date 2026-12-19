package Rules;

import java.util.List;
import java.util.stream.Collectors;

public final class Rule {
    private final String source;
    private final Event event;
    private final Condition condition;
    private final List<Action> actions;

    public Rule(String source, Event event, Condition condition, List<Action> actions) {
        this.source = source;
        this.event = event;
        this.condition = condition;
        this.actions = List.copyOf(actions);
    }

    /** The rule as text in the rule language (this is what gets saved to the file). */
    public String getSource() {
        return source;
    }

    public boolean isTriggeredBy(GameEventType fired, GameContext ctx) {
        return event.isTriggeredBy(fired, ctx) && condition.test(ctx);
    }

    public void run(GameContext ctx) {
        for (Action action : actions) {
            action.execute(ctx);
        }
    }

    public String describe() {
        String text = "When " + event.describe();
        if (!(condition instanceof Always)) {
            text += ", if " + condition.describe();
        }
        return text + ": " + actions.stream().map(Action::describe).collect(Collectors.joining(", "));
    }
}