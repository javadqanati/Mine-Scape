package Game.GameEntities;

import Launcher.GamePanel;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class Enemy extends Entity {
    private final int damage;
    private boolean removed = false;

    public Enemy(GamePanel gp, int damage) {
        super(gp);
        this.damage = damage;
        int ts = gp.getTileSize();
        setSolidArea(new Rectangle(8, 8, ts - 16, ts - 16));
    }

    public abstract void update();

    private static Rectangle worldBounds(Entity e) {
        Rectangle sa = e.getSolidArea();
        return new Rectangle(e.getWorldX() + sa.x, e.getWorldY() + sa.y, sa.width, sa.height);
    }

    protected boolean touchesPlayer() {
        return worldBounds(this).intersects(worldBounds(getGp().getPlayer()));
    }

    protected double distanceToPlayerInTiles() {
        Player p = getGp().getPlayer();
        double dx = p.getWorldX() - getWorldX();
        double dy = p.getWorldY() - getWorldY();
        return Math.hypot(dx, dy) / getGp().getTileSize();
    }

    protected void hurtPlayer() {
        getGp().getPlayer().takeDamage(damage);
    }

    protected Point drawSprite(Graphics2D g2, int offsetX) {
        if (!isOnScreen()) return null;
        Point pos = calculateScreenPosition();
        BufferedImage img = getCurrentSprite();
        if (img != null) g2.drawImage(img, pos.x + offsetX, pos.y, null);
        return pos;
    }

    protected void remove() { removed = true; }
    public boolean isRemoved() { return removed; }
    public int getDamage() { return damage; }
}
