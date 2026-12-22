package Game.GameEntities;

import Launcher.GamePanel;
import Rules.GameEventType;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class FallingRock extends Enemy {
    private enum State { IDLE, SHAKING, FALLING }

    private static final int DAMAGE = 2;
    private static final int TRIGGER_TILES = 5;
    private static final int SHAKE_TICKS = 40;
    private static final int FALL_SPEED = 8;

    private State state = State.IDLE;
    private int ticks = 0;
    private int shakeOffset = 0;

    public FallingRock(GamePanel gp) {
        super(gp, DAMAGE);
        setName("Falling Rock");
        getImages();
    }

    @Override
    public void getImages() {
        BufferedImage sprite = getMaker().objectImageSetup("/Enemy/falling_rock_01");
        if (sprite != null) setSpriteFrames(getDirection(), sprite);
    }

    @Override
    public void update() {
        switch (state) {
            case IDLE -> {
                if (playerBelowInColumn()) {
                    state = State.SHAKING;
                    ticks = 0;
                    getGp().getAudioManager().playSE("rock_shake");
                }
            }
            case SHAKING -> shake();
            case FALLING -> fall();
        }
    }

    private void shake() {
        ticks++;
        shakeOffset = (ticks / 3 % 2 == 0) ? 3 : -3;
        if (ticks >= SHAKE_TICKS) {
            shakeOffset = 0;
            state = State.FALLING;
        }
    }

    private void fall() {
        if (touchesPlayer()) {
            getGp().getAudioManager().playSE("rock_land");
            hurtPlayer();
            remove();
            return;
        }
        if (blockedBelow()) {
            getGp().getRuleEngine().fire(GameEventType.ROCK_FELL);
            getGp().getAudioManager().playSE("rock_land");
            remove();
            return;
        }
        setWorldY(getWorldY() + FALL_SPEED);
    }

    private boolean playerBelowInColumn() {
        Player p = getGp().getPlayer();
        int ts = getGp().getTileSize();
        int rockCol = getWorldX() / ts;
        int playerCol = (p.getWorldX() + p.getSolidArea().x + p.getSolidArea().width / 2) / ts;
        double rowsBelow = (double) (p.getWorldY() - getWorldY()) / ts;
        return rockCol == playerCol && rowsBelow > 0 && rowsBelow <= TRIGGER_TILES;
    }

    private boolean blockedBelow() {
        int ts = getGp().getTileSize();
        Mine mine = getGp().getMine();
        int[][] map = mine.getMapTileNum();
        int col = (getWorldX() + ts / 2) / ts;
        int row = (getWorldY() + ts + FALL_SPEED - 1) / ts;
        if (col < 0 || col >= map.length || row < 0 || row >= map[0].length) return true;
        return mine.getTile()[map[col][row]].isPassable();
    }

    @Override
    public void draw(Graphics2D g2) {
        drawSprite(g2, shakeOffset);
    }
}