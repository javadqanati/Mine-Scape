package Game.GameEntities;

import Launcher.GamePanel;
import Rules.GameEventType;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;

public final class ExplodingRock extends Enemy {
    private enum State { IDLE, ARMED, EXPLODING }

    private static final int DAMAGE = 2;
    private static final double TRIGGER_TILES = 2.5;
    private static final double BLAST_TILES = 1.5;
    private static final int FUSE_TICKS = 90;
    private static final int BLAST_TICKS = 20;

    private State state = State.IDLE;
    private int ticks = 0;

    public ExplodingRock(GamePanel gp) {
        super(gp, DAMAGE);
        setName("Exploding Rock");
        getImages();
    }

    @Override
    public void getImages() {
        BufferedImage sprite = getMaker().objectImageSetup("/Enemy/exploding_rock_01");
        if (sprite != null) setSpriteFrames(getDirection(), sprite);
    }

    @Override
    public void update() {
        switch (state) {
            case IDLE -> {
                if (distanceToPlayerInTiles() <= TRIGGER_TILES) {
                    state = State.ARMED;
                    ticks = 0;
                    getGp().getAudioManager().playSE("fuse");
                }
            }
            case ARMED -> {
                ticks++;
                if (ticks >= FUSE_TICKS) explode();
            }
            case EXPLODING -> {
                ticks++;
                if (ticks >= BLAST_TICKS) remove();
            }
        }
    }

    private void explode() {
        state = State.EXPLODING;
        ticks = 0;
        if (distanceToPlayerInTiles() <= BLAST_TILES) hurtPlayer();
        getGp().getRuleEngine().fire(GameEventType.ROCK_EXPLODED);
        getGp().getAudioManager().playSE("explosion");
    }

    @Override
    public void draw(Graphics2D g2) {
        Point pos = drawSprite(g2, 0);
        if (pos == null) return;
        int ts = getGp().getTileSize();
        if (state == State.ARMED && (ticks / 10) % 2 == 0) {
            g2.setColor(new Color(255, 60, 40, 110));
            g2.fillRect(pos.x, pos.y, ts, ts);
        } else if (state == State.EXPLODING) {
            int r = (int) (BLAST_TILES * ts);
            g2.setColor(new Color(255, 160, 40, 150));
            g2.fillOval(pos.x + ts / 2 - r, pos.y + ts / 2 - r, r * 2, r * 2);
        }
    }
}