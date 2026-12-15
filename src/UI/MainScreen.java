package UI;

import Launcher.GamePanel;

import java.awt.*;

public class MainScreen extends Screen {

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
        text = "NEW GAME";
        x = getXforCenteredText(text, g2);
        y += (int) (getGp().getTileSize() * 3.5);
        g2.drawString(text, x, y);
        if(getCommandNum() == 0){
            g2.drawString(">", x - getGp().getTileSize(), y);
        }

        text = "LOAD GAME";
        x = getXforCenteredText(text, g2);
        y += getGp().getTileSize();
        g2.drawString(text, x, y);
        if(getCommandNum() == 1){
            g2.drawString(">", x - getGp().getTileSize(), y);
        }

        text = "SETTINGS";
        x = getXforCenteredText(text, g2);
        y += getGp().getTileSize();
        g2.drawString(text, x, y);
        if(getCommandNum() == 2){
            g2.drawString(">", x - getGp().getTileSize(), y);
        }

        text = "QUIT";
        x = getXforCenteredText(text, g2);
        y += getGp().getTileSize();
        g2.drawString(text, x, y);
        if(getCommandNum() == 3){
            g2.drawString(">", x - getGp().getTileSize(), y);
        }
    }
}