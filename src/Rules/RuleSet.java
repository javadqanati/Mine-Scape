package Rules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The rules the player has defined. Every change is saved to a text file. */
public class RuleSet {
    public static final int MAX_RULES = 5;
    private static final Logger LOGGER = Logger.getLogger(RuleSet.class.getName());

    private final List<Rule> rules = new CopyOnWriteArrayList<>();
    private final RuleParser parser = new RuleParser();
    private final Path file;

    public RuleSet(Path file) {
        this.file = file;
    }

    public void add(Rule rule) {
        rules.add(rule);
        save();
    }

    public void add(String text) throws RuleSyntaxException {
        if (rules.size() >= MAX_RULES) {
            throw new RuleSyntaxException("You can have at most " + MAX_RULES + " rules");
        }
        add(parser.parse(text));
    }

    public void removeLast() {
        if (rules.isEmpty()) return;
        rules.remove(rules.size() - 1);
        save();
    }

    public void clear() {
        rules.clear();
        save();
    }

    public List<Rule> getRules() {
        return rules;
    }

    public List<String> describeAll() {
        return rules.stream().map(Rule::describe).toList();
    }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || rules.size() >= MAX_RULES) continue;
                try {
                    rules.add(parser.parse(line));
                } catch (RuleSyntaxException e) {
                    LOGGER.log(Level.WARNING, "Skipped invalid saved rule: " + line, e);
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read the rules file", e);
        }
    }

    private void save() {
        try {
            Files.write(file, rules.stream().map(Rule::getSource).toList());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not save the rules file", e);
        }
    }
}