package UI;

import Launcher.GamePanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

public class MainScreen extends Screen {
    private static final List<String> OPTIONS = List.of("NEW GAME", "LOAD GAME", "RULES", "SETTINGS", "QUIT");

    public MainScreen(GamePanel gp) {
        super(gp, "MENU");
    }

    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
        String text = "Mine Escape";
        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 76F));
        g2.setColor(Color.DARK_GRAY);
        int x = getXforCenteredText(text, g2);
        int y = getGp().getTileSize() * 3;
        g2.drawString(text, x, y);

        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 73F));
        g2.setColor(Color.GRAY);
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 70F));
        g2.setColor(Color.WHITE);
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        g2.setFont(getScreenfont().deriveFont(36F));
        for (int i = 0; i < OPTIONS.size(); i++) {
            text = OPTIONS.get(i);
            x = getXforCenteredText(text, g2);
            y += (i == 0) ? (int) (getGp().getTileSize() * 3.2) : getGp().getTileSize();
            g2.drawString(text, x, y);
            if (getCommandNum() == i) {
                g2.drawString(">", x - getGp().getTileSize(), y);
            }
        }
    }
}
