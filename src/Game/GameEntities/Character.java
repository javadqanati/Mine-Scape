package Game.GameEntities;

import Launcher.GamePanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Character extends Entity {
    private int health;
    private int maxHealth;
    private int speed;
    private boolean collisionOn = false;

    public Character(GamePanel gp) {
        super(gp);
        setSolidArea(new Rectangle(8, 16, 32, 32));
        setSolidAreaDefaultX(getSolidArea().x);
        setSolidAreaDefaultY(getSolidArea().y);
    }

    public abstract void update();
    protected void animate(int frameThreshold) {
        super.animate(frameThreshold);
    }

    protected void loadMoveSprite() {
        BufferedImage up1 = getMaker().characterSkinSetup("/Player/Move/javaneaksposht");
        BufferedImage up2 = getMaker().characterSkinSetup("/Player/Move/javaneposht");
        BufferedImage left1 = getMaker().characterSkinSetup("/Player/Move/nim2");
        BufferedImage left2 = getMaker().characterSkinSetup("/Player/Move/nim2edame");
        BufferedImage right1 = getMaker().characterSkinSetup("/Player/Move/nim");
        BufferedImage right2 = getMaker().characterSkinSetup("/Player/Move/nimedame");
        BufferedImage down1 = getMaker().characterSkinSetup("/Player/Move/javane");
        BufferedImage down2 = getMaker().characterSkinSetup("/Player/Move/javaneaks");

        setSpriteFrames(UP(), up1, up2);
        setSpriteFrames(DOWN(), down1, down2);
        setSpriteFrames(LEFT(), left1, left2);
        setSpriteFrames(RIGHT(), right1, right2);
    }

    public boolean isCollisionOn()             { return collisionOn; }
    public void setCollisionOn(boolean collisionOn) { this.collisionOn = collisionOn; }
    public int getHealth()                     { return health; }
    public void setHealth(int health)          { this.health = health; }
    public int getMaxHealth()                  { return maxHealth; }
    public void setMaxHealth(int maxHealth)    { this.maxHealth = maxHealth; }
    public int getSpeed()                      { return speed; }
    public void setSpeed(int speed)            { this.speed = speed; }
}