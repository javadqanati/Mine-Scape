package UI;

import java.util.List;

/** One row of the rule form: a name and a list of choices the player cycles through. */
public class ChoiceField {
    private final String name;
    private final List<String> labels;
    private final List<String> tokens;
    private int index = 0;

    public ChoiceField(String name, List<String> labels, List<String> tokens) {
        this.name = name;
        this.labels = labels;
        this.tokens = tokens;
    }

    /** A field whose shown text and rule text are the same. */
    public static ChoiceField same(String name, List<String> values) {
        return new ChoiceField(name, values, values);
    }

    public void move(int step) {
        index = Math.floorMod(index + step, labels.size());
    }

    public void reset() {
        index = 0;
    }

    public String getName() { return name; }
    public String getLabel() { return labels.get(index); }
    public String getToken() { return tokens.get(index); }
    public boolean isEmpty() { return getToken().isEmpty(); }
}
