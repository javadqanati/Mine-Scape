package Rules;

import Game.GameEntities.Enemy;
import Game.GameEntities.Entity;
import Game.GameEntities.EntityFactory;
import Game.GameEntities.Player;
import Launcher.GamePanel;
import UI.PlayScreen;
import Utils.GameTimer;

import java.util.Set;

/** The only door rules have to the game: they read and change the game through this class. */
public class GameContext {
    public static final Set<String> VARIABLES = Set.of("gold", "time_left", "health", "rocks");
    public static final int FPS = 60;

    private final GamePanel gp;
    private long ticks = 0;

    public GameContext(GamePanel gp) {
        this.gp = gp;
    }

    public void tick() { ticks++; }
    public long getTicks() { return ticks; }
    public void resetTicks() { ticks = 0; }

    public int get(String variable) {
        return switch (variable) {
            case "gold" -> gp.getPlayer().getCollectedGolds();
            case "time_left" -> (int) Math.ceil(timer().getRemainingSeconds());
            case "health" -> gp.getPlayer().getHealth();
            case "rocks" -> gp.getEntityManager().getEnemies().size();
            default -> throw new IllegalArgumentException("Unknown variable: " + variable);
        };
    }

    public void addTime(int seconds) {
        timer().addTime(seconds);
    }

    public void addLife(int amount) {
        Player p = gp.getPlayer();
        p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + amount));
    }

    public void clearRocks() {
        gp.getEntityManager().getEnemies().forEach(Enemy::remove);
    }

    public void spawnRock(String entityType) {
        int ts = gp.getTileSize();
        Player p = gp.getPlayer();
        int col = (p.getWorldX() + p.getSolidArea().x + p.getSolidArea().width / 2) / ts;
        int row = Math.max(0, (p.getWorldY() + p.getSolidArea().y + p.getSolidArea().height / 2) / ts - 2);
        Entity rock = EntityFactory.create(entityType, gp);
        rock.setWorldX(col * ts);
        rock.setWorldY(row * ts);
        gp.getEntityManager().addEnemy((Enemy) rock);
    }

    private GameTimer timer() {
        return ((PlayScreen) gp.getScreenManager().get("PLAY")).getTimer();
    }
}