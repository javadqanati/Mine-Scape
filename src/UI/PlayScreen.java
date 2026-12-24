package UI;

import Game.GameEntities.Entity;
import Game.GameEntities.Gold;
import Game.GameEntities.PlayerLife;
import Launcher.GamePanel;
import Utils.GameTimer;
import static Game.GameEntities.Entity.DOWN;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PlayScreen extends Screen implements GameFinishable {
    private final BufferedImage goldImg;
    private final BufferedImage full_heart, half_heart, heart_blank;
    private static final GameTimer timer  = new GameTimer(400);
    private static boolean gameFinished   = false;
    private static boolean optionsOn      = false;

    public PlayScreen(GamePanel gp) {
        super(gp, "PLAY");

        Entity gold = new Gold(gp);
        Entity playerLife     = new PlayerLife(gp);

        goldImg = gold.getCurrentSprite(DOWN(), 0);

        BufferedImage[] heartFrames = playerLife.getDownSprites();
        full_heart  = heartFrames[0];
        half_heart  = heartFrames[1];
        heart_blank = heartFrames[2];
    }


    @Override
    public void setGameFinished(boolean finished) {
        gameFinished = finished;
        if (finished) {
            getGp().getAudioManager().playSE("Next Level");
            optionsOn = true;
        }
    }

    public void resetTimer() {
        timer.reset();
        gameFinished   = false;
        optionsOn      = false;
    }

    private void drawPlayerLife(Graphics2D g2) {
        int maxLife     = getGp().getPlayer().getMaxHealth();
        int currentLife = getGp().getPlayer().getHealth();
        int tileSize    = getGp().getTileSize();
        int totalHearts = maxLife / 2;
        int startX      = (getGp().getScreenWidth() - totalHearts * tileSize) / 2;
        int y           = tileSize / 2;

        for (int i = 0; i < totalHearts; i++) {
            BufferedImage heart;
            if (currentLife >= 2) {
                heart = full_heart; currentLife -= 2;
            } else if (currentLife == 1) {
                heart = half_heart; currentLife -= 1;
            } else {
                heart = heart_blank;
            }
            g2.drawImage(heart, startX + i * tileSize, y, tileSize, tileSize, null);
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (optionsOn) {
            boolean lastLevel = !getGp().getGameController().getLevelManager().hasNextLevel();

            g2.setFont(getScreenfont().deriveFont(Font.BOLD, 50f));
            g2.setColor(Color.BLUE);
            String title = lastLevel ? "You Escaped the Mine!" : "Level Complete!";
            int x = getXforCenteredText(title, g2);
            int y = getGp().getTileSize() * 3;
            g2.drawString(title, x, y);

            g2.setFont(getScreenfont().deriveFont(Font.BOLD, 36f));
            g2.setColor(Color.white);
            y += (int) (getGp().getTileSize() * 3.5);

            if (!lastLevel) {
                String next = "Next Level";
                x = getXforCenteredText(next, g2);
                g2.drawString(next, x, y);
                if (getCommandNum() == 0) {
                    g2.drawString(">", x - getGp().getTileSize(), y);
                }
                y += getGp().getTileSize();
            }

            String quit = "Quit";
            x = getXforCenteredText(quit, g2);
            g2.drawString(quit, x, y);
            if (lastLevel || getCommandNum() == 1) {
                g2.drawString(">", x - getGp().getTileSize(), y);
            }
            return;
        }

        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 30f));
        g2.setColor(Color.WHITE);
        g2.drawImage(goldImg,
                getGp().getTileSize()/2, getGp().getTileSize()/2,
                getGp().getTileSize(), getGp().getTileSize(), null);
        g2.drawString("x " + getGp().getPlayer().getCollectedGolds(), 74, 65);

        boolean isPlaying = getGp().getGameStateManager().isPlaying();
        timer.update(isPlaying);
        if (timer.isFinished()) {
            getGp().getGameStateManager().setGameOver();
            return;
        }
        g2.drawString("Time: " + timer.getFormatted(), getGp().getTileSize()*15, 65);
        drawExitProgress(g2);

        drawPlayerLife(g2);
        drawNotificationCentered(g2, getGp().getTileSize() * 3);
    }

    private void drawExitProgress(Graphics2D g2) {
        int required = getGp().getGameController().getLevelManager().getGoldRequired();
        if (required <= 0) return;
        int mined = getGp().getPlayer().getLevelGold();
        g2.setFont(getScreenfont().deriveFont(Font.BOLD, 24f));
        if (mined >= required) {
            g2.setColor(new Color(120, 230, 120));
            g2.drawString("Exit is open!", 48, 176);
        } else {
            g2.setColor(Color.WHITE);
            g2.drawString("Gold for exit: " + mined + "/" + required, 48, 176);
        }
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public GameTimer getTimer() {
        return timer;
    }

}