package Rules;

import java.util.ArrayList;
import java.util.List;

/**
 * Grammar:  WHEN event [IF condition] DO action [; action]...
 * condition: comparisons joined by AND, OR, NOT (AND binds tighter than OR). No parentheses.
 */
public class RuleParser {
    private final KeywordRegistry<Event> events = new KeywordRegistry<>();
    private final KeywordRegistry<Action> actions = new KeywordRegistry<>();
    private List<String> tokens;
    private int pos;

    public RuleParser() {
        events.register("gold_collected", 0, a -> new OnGameEvent(GameEventType.GOLD_COLLECTED, "gold is collected"));
        events.register("rock_exploded", 0, a -> new OnGameEvent(GameEventType.ROCK_EXPLODED, "a rock explodes"));
        events.register("rock_fell", 0, a -> new OnGameEvent(GameEventType.ROCK_FELL, "a rock falls"));
        events.register("every", 1, a -> new EverySeconds(Integer.parseInt(a[0])));

        actions.register("add_time", 1, a -> new AddTime(Integer.parseInt(a[0])));
        actions.register("add_life", 1, a -> new AddLife(Integer.parseInt(a[0])));
        actions.register("clear_rocks", 0, a -> new ClearRocks());
        actions.register("spawn", 1, a -> new SpawnRock(a[0].toLowerCase()));
    }

    public synchronized Rule parse(String text) throws RuleSyntaxException {
        tokens = tokenize(text);
        pos = 0;

        expect("WHEN");
        Event event = parseKeyword(events);
        Condition condition = new Always();
        if (peekIs("IF")) {
            next();
            condition = parseOr();
        }
        expect("DO");
        List<Action> list = new ArrayList<>();
        list.add(parseKeyword(actions));
        while (peekIs(";")) {
            next();
            list.add(parseKeyword(actions));
        }
        if (pos < tokens.size()) throw new RuleSyntaxException("Unexpected: " + tokens.get(pos));
        return new Rule(String.join(" ", tokens), event, condition, list);
    }

    private Condition parseOr() throws RuleSyntaxException {
        Condition left = parseAnd();
        while (peekIs("OR")) {
            next();
            left = new Or(left, parseAnd());
        }
        return left;
    }

    private Condition parseAnd() throws RuleSyntaxException {
        Condition left = parseNot();
        while (peekIs("AND")) {
            next();
            left = new And(left, parseNot());
        }
        return left;
    }

    private Condition parseNot() throws RuleSyntaxException {
        if (peekIs("NOT")) {
            next();
            return new Not(parseNot());
        }
        return parseComparison();
    }

    private Condition parseComparison() throws RuleSyntaxException {
        String variable = next().toLowerCase();
        if (!GameContext.VARIABLES.contains(variable)) {
            throw new RuleSyntaxException("Unknown variable: " + variable);
        }
        Operator op = Operator.fromSymbol(next());
        return new Comparison(variable, op, number(next()));
    }

    private <T> T parseKeyword(KeywordRegistry<T> registry) throws RuleSyntaxException {
        String keyword = next().toLowerCase();
        if (!registry.knows(keyword)) throw new RuleSyntaxException("Unknown keyword: " + keyword);
        String[] args = new String[registry.arityOf(keyword)];
        for (int i = 0; i < args.length; i++) {
            args[i] = next();
        }
        return registry.create(keyword, args);
    }

    private static List<String> tokenize(String text) throws RuleSyntaxException {
        String spaced = text.trim().replaceAll("(<=|>=|==|!=|<|>|;)", " $1 ").trim();
        if (spaced.isEmpty()) throw new RuleSyntaxException("The rule is empty");
        return List.of(spaced.split("\\s+"));
    }

    private static int number(String s) throws RuleSyntaxException {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new RuleSyntaxException("Expected a number but found: " + s);
        }
    }

    private boolean peekIs(String word) {
        return pos < tokens.size() && tokens.get(pos).equalsIgnoreCase(word);
    }

    private String next() throws RuleSyntaxException {
        if (pos >= tokens.size()) throw new RuleSyntaxException("The rule ended too early");
        return tokens.get(pos++);
    }

    private void expect(String word) throws RuleSyntaxException {
        if (!peekIs(word)) throw new RuleSyntaxException("Expected " + word);
        pos++;
    }
}