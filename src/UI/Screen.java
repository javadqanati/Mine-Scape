package UI;

import Launcher.GamePanel;
import java.util.List;
import java.awt.*;

public class Screen implements CustomFontProvider {
    private final GamePanel gp;
    private int commandNum = 0;
    private List<String> options;
    private final Font font;
    private String notification = "";
    private int    notificationTimer = 0;
    private static final int NOTIFICATION_DURATION = 120;

    public Screen(GamePanel gp, String stateName) {
        this.gp = gp;
        font = getCustomFont();
        ScreenManager.register(stateName, this);
    }


    public int getXforCenteredText(String text, Graphics g2) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return getGp().getScreenWidth() / 2 - length / 2;
    }

    public void draw(Graphics2D g2){
        Color upGradient = new Color(10, 11, 15);
        Color downGradient = new Color(22, 27, 42);

        g2.setPaint(new GradientPaint(
                0, 0, upGradient,
                0, gp.getScreenHeight(), downGradient
        ));

        g2.fillRect(0, 0, gp.getScreenWidth(), gp.getScreenHeight());

        drawNotification(g2, (int) (getGp().getTileSize() * 8.5), (int) (getGp().getTileSize() * 4.5));
    }

    protected void drawNotification(Graphics2D g2, int x, int y) {
        if (notification.isEmpty()) return;
        g2.setFont(font.deriveFont(Font.BOLD, 28f));
        g2.setColor(Color.YELLOW);
        g2.drawString(notification, x, y);

        if (++notificationTimer > NOTIFICATION_DURATION) {
            notification = "";
            notificationTimer = 0;
        }
    }

    /** Draws the current notification horizontally centered (used by screens that do not paint a background). */
    protected void drawNotificationCentered(Graphics2D g2, int y) {
        if (notification.isEmpty()) return;
        g2.setFont(font.deriveFont(Font.BOLD, 28f));
        drawNotification(g2, getXforCenteredText(notification, g2), y);
    }

    public GamePanel getGp() {
        return gp;
    }

    public int getCommandNum() {
        return commandNum;
    }

    public void setCommandNum(int commandNum) {
        this.commandNum = commandNum;
    }

    public void showNotification(String msg) {
        this.notification = msg;
        this.notificationTimer = 0;
    }

    public void resetTimer(){

    }


    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getNumScreenOptions() {
        return options == null ? 0 : options.size();
    }

    public Font getScreenfont() {
        return font;
    }

}