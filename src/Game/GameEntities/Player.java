package Game.GameEntities;

import Game.GameEntities.Powerup.PowerUp;
import Input.PlayerInputHandler;
import Launcher.GamePanel;
import Rules.GameEventType;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;

public final class Player extends Character {
    private static final List<PowerUp> powerUps=new ArrayList<>();
    private static final LinkedList<Point> trail=new LinkedList<>();
    private static int collectedGolds;
    private static boolean invincible=false;
    private static int invincibleCounter = 0;
    private final  PlayerInputHandler playerInputHandler;
    private final  int screenX;
    private final  int screenY;
    private enum Mine implements DirectionType {
        UP, DOWN, LEFT, RIGHT
    }
    private final EnumMap<Mine, BufferedImage[]> miningSprites = new EnumMap<>(Mine.class);

    private boolean mining = false;
    private int miningTicks = 0;

    private static final int MINING_DURATION = 22;
    private static final int PASSABLE_TILE_ID = 1;
    public Player(GamePanel gp, PlayerInputHandler handler) {
        super(gp);
        this.playerInputHandler = handler;
        this.screenX=gp.getScreenWidth() / 2 - (gp.getTileSize() / 2);
        this.screenY=gp.getScreenHeight() / 2 - (gp.getTileSize() / 2);
    }

    public void setDefaultPosition() {
        int tileSize = getGp().getTileSize();
        setWorldX(12 * tileSize);
        setWorldY(12 * tileSize);
    }

    public void restoreLife() {
        setMaxHealth(6);
        setHealth(getMaxHealth());
        invincible = false;
        invincibleCounter = 0;
    }

    public void takeDamage(int amount){
        if (invincible) return;
        setHealth(Math.max(0, getHealth()) - amount);
        invincible = true;
        invincibleCounter = 0;
    }

    @Override
    public void update() {
        checkGameOver();
        handleInput();
        updateMiningAnimation();
        updateInvincibility();
        updateTrail();
    }

    @Override
    public void getImages() {
        loadMoveSprite("/Player/Move/javaneaksposht", "/Player/Move/javaneposht",
                "/Player/Move/nim2", "/Player/Move/nim2edame",
                "/Player/Move/nim", "/Player/Move/nimedame",
                "/Player/Move/javane", "/Player/Move/javaneaks");


        loadMineSprites("/Player/Hit/up_01", "/Player/Hit/up_02",
                "/Player/Hit/left_01", "/Player/Hit/left_02",
                "/Player/Hit/right_01", "/Player/Hit/right_02",
                "/Player/Hit/down_01", "/Player/Hit/down_02");
    }

    private void loadMineSprites(String pathUp1, String pathUp2,
                                 String pathLeft1, String pathLeft2,
                                 String pathRight1, String pathRight2,
                                 String pathDown1, String pathDown2) {

        BufferedImage up1 = getMaker().characterSkinSetup(pathUp1);
        BufferedImage up2 = getMaker().characterSkinSetup(pathUp2);
        BufferedImage left1 = getMaker().characterSkinSetup(pathLeft1);
        BufferedImage left2 = getMaker().characterSkinSetup(pathLeft2);
        BufferedImage right1 = getMaker().characterSkinSetup(pathRight1);
        BufferedImage right2 = getMaker().characterSkinSetup(pathRight2);
        BufferedImage down1 = getMaker().characterSkinSetup(pathDown1);
        BufferedImage down2 = getMaker().characterSkinSetup(pathDown2);

        miningSprites.put(Mine.UP, new BufferedImage[]{up1, up2});
        miningSprites.put(Mine.DOWN, new BufferedImage[]{down1, down2});
        miningSprites.put(Mine.LEFT, new BufferedImage[]{left1, left2});
        miningSprites.put(Mine.RIGHT, new BufferedImage[]{right1, right2});
    }

    @Override
    public void draw(Graphics2D g2) {

        BufferedImage img;

        if (mining) {
            Mine dir = getMiningDirection();
            BufferedImage[] frames = miningSprites.get(dir);
            img = frames[getSpriteNum() - 1];
        } else {
            img = getCurrentSprite();
        }

        if (img != null) {
            g2.drawImage(img, screenX, screenY, null);
        }
    }

    private Mine getMiningDirection() {
        if (getDirection() == UP()) return Mine.UP;
        if (getDirection() == DOWN()) return Mine.DOWN;
        if (getDirection() == LEFT()) return Mine.LEFT;
        return Mine.RIGHT;
    }

    @Override
    protected Point calculateScreenPosition() {
        return new Point(screenX, screenY);
    }

    @Override
    protected boolean isOnScreen() {
        return true;
    }

    private void handleInput() {

        if (mining) return;

        if (playerInputHandler.isMovementKeyPressed()) {
            handleMovementInput();
        }

        if (playerInputHandler.isMinePressed()) {
            handleMineInput();
        }

        if (mining) return;

        if (playerInputHandler.isMovementKeyPressed()) {
            animate(10);
            movePlayer();
        }
    }

    private void handleMovementInput(){
        if (playerInputHandler.isUpPressed())         setDirection(UP());
        else if (playerInputHandler.isDownPressed())  setDirection(DOWN());
        else if (playerInputHandler.isLeftPressed())  setDirection(LEFT());
        else if (playerInputHandler.isRightPressed()) setDirection(RIGHT());
    }

    private void handleMineInput() {

        int tileSize = getGp().getTileSize();

        int col = (getWorldX() + getSolidArea().x
                + getSolidArea().width / 2) / tileSize;

        int row = (getWorldY() + getSolidArea().y
                + getSolidArea().height / 2) / tileSize;

        if (getDirection() == UP()) {
            row--;
        } else if (getDirection() == DOWN()) {
            row++;
        } else if (getDirection() == LEFT()) {
            col--;
        } else if (getDirection() == RIGHT()) {
            col++;
        }

        Game.GameEntities.Mine mineMap = getGp().getMine();

        int[][] map = mineMap.getMapTileNum();
        Tile[] tiles = mineMap.getTile();

        // Check map boundaries
        if (col < 0 || col >= map.length ||
                row < 0 || row >= map[0].length) {
            return;
        }

        // Get the target tile
        int tileNum = map[col][row];

        // Check if the target tile is minable
        if (tileNum >= 0 && tileNum < tiles.length &&
                tiles[tileNum] != null &&
                tiles[tileNum].isMinable()) {

            mine();
        }
    }


    private void mine() {

        if (mining) return;

        int tileSize = getGp().getTileSize();

        // Get the center of the player's collision area
        int playerCol = (getWorldX() + getSolidArea().x
                + getSolidArea().width / 2) / tileSize;

        int playerRow = (getWorldY() + getSolidArea().y
                + getSolidArea().height / 2) / tileSize;

        int targetCol = playerCol;
        int targetRow = playerRow;

        if (getDirection() == UP()) {
            targetRow--;
        } else if (getDirection() == DOWN()) {
            targetRow++;
        } else if (getDirection() == LEFT()) {
            targetCol--;
        } else if (getDirection() == RIGHT()) {
            targetCol++;
        }

        Game.GameEntities.Mine mineMap = getGp().getMine();

        int[][] map = mineMap.getMapTileNum();
        Tile[] tiles = mineMap.getTile();


        if (targetCol < 0 || targetCol >= map.length ||
                targetRow < 0 || targetRow >= map[0].length) {
            return;
        }

        int tileNum = map[targetCol][targetRow];

        if (tileNum < 0 || tileNum >= tiles.length ||
                tiles[tileNum] == null ||
                !tiles[tileNum].isMinable()) {
            return;
        }

        mining = true;
        miningTicks = 0;
        setSpriteNum(1);

        // Add one gold
        collectedGolds++;
        getGp().getRuleEngine().fire(GameEventType.GOLD_COLLECTED);
        // Replace mined tile with a passable floor tile
        map[targetCol][targetRow] = PASSABLE_TILE_ID;
    }

    private void movePlayer() {
        setCollisionOn(false);
        getChecker().checkTile(this);
        getChecker().checkObject(this, true);
//
//        List<Enemy> enemies = getGp().getEntityManager().getEnemies();
//        getChecker().checkEntity(this, enemies);

        if (!isCollisionOn()) {
            DirectionType dir = getDirection();
            if      (dir == UP())    setWorldY(getWorldY() - getSpeed());
            else if (dir == DOWN())  setWorldY(getWorldY() + getSpeed());
            else if (dir == LEFT())  setWorldX(getWorldX() - getSpeed());
            else if (dir == RIGHT()) setWorldX(getWorldX() + getSpeed());
        }
    }

    private void updateInvincibility() {
        if (!invincible) return;
        if (++invincibleCounter > 60) {
            invincible = false;
            invincibleCounter = 0;
        }
    }

    private void updateTrail() {
        Point pos = new Point(getWorldX(), getWorldY());
        if (trail.isEmpty() || !trail.getLast().equals(pos)) {
            trail.add(pos);
            if (trail.size() > 50) trail.removeFirst();
        }
    }

    private void updateMiningAnimation() {

        if (!mining) return;

        animate(10);

        miningTicks++;

        if (miningTicks >= MINING_DURATION) {
            mining = false;
            miningTicks = 0;
            setSpriteNum(1);
        }
    }

    private void checkGameOver() {
        if (getHealth() > 0) return;
        getGp().getGameStateManager().setGameOver();
        getGp().getAudioManager().playSE("Game Over");
    }

    public void addPowerUp(PowerUp pu)    { powerUps.add(pu); }
    public List<PowerUp> getPowerUps()    { return powerUps; }
    public LinkedList<Point> getTrail()   { return trail; }
    public int getCollectedGolds()    { return collectedGolds; }
    public void usePowerUp(String type) {
        powerUps.removeIf(pu -> {
            if (pu.getType().equals(type)) {
                pu.apply();
                return true;
            }
            return false;
        });
    }
    public boolean isInvincible()         { return !invincible; }
    public static void setInvincible(boolean invincible) {
        Player.invincible = invincible;
    }
    public int getScreenX()               { return screenX; }
    public int getScreenY()               { return screenY; }
    public static void setCollectedGolds(int collectedGolds) {
        Player.collectedGolds = collectedGolds;
    }
}