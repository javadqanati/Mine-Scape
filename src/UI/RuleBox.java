package UI;

import Launcher.GamePanel;
import Rules.GameRules;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class RuleBox extends Screen {
    private static final float FONT_SIZE = 26f;

    public RuleBox(GamePanel gp) {
        super(gp, "RULE_BOX");
    }

    @Override
    public void draw(Graphics2D g2) {
        int padding = getGp().getTileSize();
        int x = padding * 2;
        int y = padding / 2;
        int width = getGp().getScreenWidth() - padding * 4;

        g2.setFont(getCustomFont().deriveFont(Font.PLAIN, FONT_SIZE));
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = buildLines(fm, width - padding * 2);
        int lineHeight = fm.getHeight();
        int height = lines.size() * lineHeight + padding * 2;

        drawSubWindow(g2, x, y, width, height);
        drawText(g2, lines, x + padding, y + padding, lineHeight);
    }

    private List<String> buildLines(FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        lines.add("Game rules:");
        for (String rule : GameRules.getLines()) {
            lines.addAll(TextWrap.wrap("- " + rule, maxWidth, fm));
        }
        int required = getGp().getGameController().getLevelManager().getGoldRequired();
        if (required > 0) {
            lines.add("- Gold needed in this level: " + required);
        }
        lines.add("");
        lines.add("Your rules:");
        List<String> mine = getGp().getRuleSet().describeAll();
        if (mine.isEmpty()) {
            lines.add("- none yet (add them from the main menu)");
        }
        for (String rule : mine) {
            lines.addAll(TextWrap.wrap("- " + rule, maxWidth, fm));
        }
        return lines;
    }

    private void drawSubWindow(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(15, 28, 67, 200));
        g2.fillRoundRect(x, y, w, h, 35, 35);

        g2.setStroke(new BasicStroke(5));
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(x + 5, y + 5, w - 10, h - 10, 35, 35);
    }

    private void drawText(Graphics2D g2, List<String> lines, int startX, int startY, int lineHeight) {
        g2.setColor(Color.WHITE);
        int y = startY;
        for (String line : lines) {
            g2.drawString(line, startX, y);
            y += lineHeight;
        }
    }
}