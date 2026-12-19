package UI;

import Launcher.GamePanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;

public class RuleListScreen extends Screen {
    private static final List<String> GAME_RULES = List.of(
            "Collect all the gold before the time runs out.",
            "The exit opens only when all the gold is collected.",
            "Falling rocks and exploding rocks hurt you.");
    private static final List<String> BUTTONS = List.of("ADD RULE", "DELETE LAST RULE", "BACK");

    public RuleListScreen(GamePanel gp) {
        super(gp, "RULE_LIST");
    }

    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
        int ts = getGp().getTileSize();
        int left = ts * 2;
        int maxWidth = getGp().getScreenWidth() - ts * 4;

        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 50f));
        g2.setColor(Color.WHITE);
        String title = "Rules";
        g2.drawString(title, getXforCenteredText(title, g2), (int) (ts * 1.6));

        int y = (int) (ts * 2.5);
        y = drawSection(g2, "Game rules", GAME_RULES, left, y, maxWidth);

        List<String> mine = getGp().getRuleSet().describeAll();
        String heading = "Your rules (" + mine.size() + "/" + Rules.RuleSet.MAX_RULES + ")";
        drawSection(g2, heading, mine.isEmpty() ? List.of("none yet") : mine, left, y + ts / 3, maxWidth);

        g2.setFont(getScreenfont().deriveFont(36f));
        g2.setColor(Color.WHITE);
        int buttonY = getGp().getScreenHeight() - (int) (ts * 2.2);
        for (int i = 0; i < BUTTONS.size(); i++) {
            String text = BUTTONS.get(i);
            int x = getXforCenteredText(text, g2);
            int by = buttonY + i * (int) (ts * 0.7);
            g2.drawString(text, x, by);
            if (getCommandNum() == i) {
                g2.drawString(">", x - ts, by);
            }
        }
    }

    private int drawSection(Graphics2D g2, String heading, List<String> items, int x, int y, int maxWidth) {
        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 30f));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString(heading, x, y);
        y += 38;

        g2.setFont(getScreenfont().deriveFont(26f));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        for (String item : items) {
            for (String line : TextWrap.wrap("- " + item, maxWidth, fm)) {
                g2.drawString(line, x, y);
                y += 32;
            }
        }
        return y;
    }
}
