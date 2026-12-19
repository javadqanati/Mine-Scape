package Rules;

import Launcher.GamePanel;

import java.util.ArrayDeque;
import java.util.Deque;

/** Applies the rules. Events are queued and handled once per step, at a safe point. */
public class RuleEngine {
    private final RuleSet ruleSet;
    private final GameContext ctx;
    private final Deque<GameEventType> pending = new ArrayDeque<>();

    public RuleEngine(GamePanel gp, RuleSet ruleSet) {
        this.ruleSet = ruleSet;
        this.ctx = new GameContext(gp);
    }

    public void fire(GameEventType type) {
        pending.add(type);
    }

    public void update() {
        ctx.tick();
        pending.add(GameEventType.TICK);
        while (!pending.isEmpty()) {
            GameEventType type = pending.poll();
            for (Rule rule : ruleSet.getRules()) {
                if (rule.isTriggeredBy(type, ctx)) rule.run(ctx);
            }
        }
    }

    public void reset() {
        pending.clear();
        ctx.resetTicks();
    }
}