package UI;

import Launcher.GamePanel;
import Rules.RuleSyntaxException;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** The form where the player builds a new rule by choosing an option for each part. */
public class RuleFormScreen extends Screen {
    private static final List<String> OPERATORS = List.of("<", "<=", ">", ">=", "==", "!=");
    private static final List<String> NUMBERS = List.of(
            "0", "1", "2", "3", "4", "5", "6", "8", "10", "15", "20", "30", "45", "60", "90");
    private static final List<String> VARIABLE_LABELS = List.of("(none)", "gold", "time left", "health", "rocks");
    private static final List<String> VARIABLE_TOKENS = List.of("", "gold", "time_left", "health", "rocks");
    private static final List<String> ACTION_LABELS = List.of(
            "add 5 seconds", "add 10 seconds", "add 20 seconds", "add 1 life",
            "remove all rocks", "spawn a falling rock", "spawn an exploding rock");
    private static final List<String> ACTION_TOKENS = List.of(
            "add_time 5", "add_time 10", "add_time 20", "add_life 1",
            "clear_rocks", "spawn falling", "spawn exploding");
    private static final String[] BUTTONS = {"SAVE RULE", "CANCEL"};
    private static final int MESSAGE_DURATION = 180;

    private final List<ChoiceField> fields = new ArrayList<>();
    private final ChoiceField event, variable1, operator1, value1, join, variable2, operator2, value2, action1, action2;
    private String message = "";
    private int messageTimer = 0;

    public RuleFormScreen(GamePanel gp) {
        super(gp, "RULE_FORM");
        event = new ChoiceField("WHEN",
                List.of("gold is collected", "a rock explodes", "a rock falls",
                        "every 10 seconds", "every 20 seconds", "every 30 seconds", "every 60 seconds"),
                List.of("gold_collected", "rock_exploded", "rock_fell",
                        "every 10", "every 20", "every 30", "every 60"));
        variable1 = new ChoiceField("IF", VARIABLE_LABELS, VARIABLE_TOKENS);
        operator1 = ChoiceField.same("IS", OPERATORS);
        value1 = ChoiceField.same("VALUE", NUMBERS);
        join = new ChoiceField("COMBINE", List.of("(none)", "and", "or"), List.of("", "AND", "OR"));
        variable2 = new ChoiceField("ALSO IF", VARIABLE_LABELS, VARIABLE_TOKENS);
        operator2 = ChoiceField.same("IS", OPERATORS);
        value2 = ChoiceField.same("VALUE", NUMBERS);
        action1 = new ChoiceField("DO", ACTION_LABELS, ACTION_TOKENS);
        action2 = new ChoiceField("THEN DO", withNone(ACTION_LABELS, "(none)"), withNone(ACTION_TOKENS, ""));
        fields.addAll(List.of(event, variable1, operator1, value1, join, variable2, operator2, value2, action1, action2));
    }

    private static List<String> withNone(List<String> list, String none) {
        List<String> result = new ArrayList<>();
        result.add(none);
        result.addAll(list);
        return result;
    }

    public int getFieldCount() {
        return fields.size();
    }

    public void changeSelected(int step) {
        int selected = getCommandNum();
        if (selected < fields.size()) {
            fields.get(selected).move(step);
            message = "";
        }
    }

    public void reset() {
        fields.forEach(ChoiceField::reset);
        setCommandNum(0);
        message = "";
    }

    public void save() {
        try {
            getGp().getRuleSet().add(buildRuleText());
            goBackToList();
        } catch (RuleSyntaxException e) {
            message = e.getMessage();
            messageTimer = 0;
        }
    }

    public void cancel() {
        goBackToList();
    }

    private void goBackToList() {
        reset();
        getGp().getScreens().get("RULE_LIST").setCommandNum(0);
        getGp().getGameStateManager().setRuleList();
    }

    /** Turns the chosen options into a rule written in the rule language. */
    private String buildRuleText() throws RuleSyntaxException {
        List<String> conditions = new ArrayList<>();
        addCondition(conditions, variable1, operator1, value1);
        addCondition(conditions, variable2, operator2, value2);

        StringBuilder text = new StringBuilder("WHEN ").append(event.getToken());
        if (conditions.size() == 2) {
            if (join.isEmpty()) {
                throw new RuleSyntaxException("Choose AND or OR to combine the two conditions");
            }
            text.append(" IF ").append(conditions.get(0))
                    .append(' ').append(join.getToken()).append(' ')
                    .append(conditions.get(1));
        } else if (conditions.size() == 1) {
            text.append(" IF ").append(conditions.get(0));
        }
        text.append(" DO ").append(action1.getToken());
        if (!action2.isEmpty()) {
            text.append(" ; ").append(action2.getToken());
        }
        return text.toString();
    }

    private void addCondition(List<String> out, ChoiceField variable, ChoiceField operator, ChoiceField value) {
        if (!variable.isEmpty()) {
            out.add(variable.getToken() + " " + operator.getToken() + " " + value.getToken());
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
        int ts = getGp().getTileSize();
        int screenHeight = getGp().getScreenHeight();

        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 50f));
        g2.setColor(Color.WHITE);
        String title = "New Rule";
        g2.drawString(title, getXforCenteredText(title, g2), (int) (ts * 1.6));

        int top = (int) (ts * 2.5);
        int rows = fields.size() + BUTTONS.length;
        int rowHeight = Math.min((int) (ts * 0.6), (screenHeight - top - ts) / rows);

        g2.setFont(getScreenfont().deriveFont(30f));
        for (int i = 0; i < fields.size(); i++) {
            ChoiceField field = fields.get(i);
            int y = top + i * rowHeight;
            boolean selected = getCommandNum() == i;
            g2.drawString(field.getName(), ts * 3, y);
            g2.drawString(selected ? "< " + field.getLabel() + " >" : field.getLabel(), ts * 7, y);
            if (selected) {
                g2.drawString(">", ts * 3 - ts / 2, y);
            }
        }
        for (int b = 0; b < BUTTONS.length; b++) {
            int index = fields.size() + b;
            int y = top + index * rowHeight + rowHeight / 2;
            int x = getXforCenteredText(BUTTONS[b], g2);
            g2.drawString(BUTTONS[b], x, y);
            if (getCommandNum() == index) {
                g2.drawString(">", x - ts, y);
            }
        }

        g2.setFont(getScreenfont().deriveFont(20f));
        g2.setColor(Color.GRAY);
        String hint = "UP/DOWN: move    LEFT/RIGHT: change    ENTER: confirm";
        g2.drawString(hint, getXforCenteredText(hint, g2), screenHeight - ts / 3);

        if (!message.isEmpty()) {
            g2.setFont(getScreenfont().deriveFont(Font.BOLD, 26f));
            g2.setColor(new Color(230, 80, 80));
            g2.drawString(message, getXforCenteredText(message, g2), screenHeight - ts);
            if (++messageTimer > MESSAGE_DURATION) {
                message = "";
                messageTimer = 0;
            }
        }
    }
}
