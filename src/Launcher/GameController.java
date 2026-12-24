package Launcher;

import Utils.GameStateManager;
import Game.Level.LevelManager;


public class GameController {
    private final GamePanel gp;
    private final LevelManager lvlMgr;
    private final GameStateManager gameStateManager;

    public GameController(GamePanel gp, LevelManager lvlMgr, GameStateManager gameStateManager) {
        this.gp = gp;
        this.lvlMgr = lvlMgr;
        this.gameStateManager = gameStateManager;

    }

    public void onLevelComplete() {
        if (!lvlMgr.hasNextLevel()) {
            gp.getGameStateManager().setMenu();
            return;
        }
        lvlMgr.nextLevel();
        gp.getEntitySetter().loadEntities(lvlMgr.getEntityConfigs(), lvlMgr.getEnemyConfigs());
        loadPlayScreenForLevel(lvlMgr.getCurrentIndex());
    }

    public LevelManager getLevelManager() {
        return lvlMgr;
    }

    public void restartGame() {
        gp.getPlayerManager().resetPlayer();
        gp.getScreenManager().get("PLAY").resetTimer();
        lvlMgr.loadCurrentLevel();
        gameStateManager.setPlay();
    }

    public void setUpGame() {
        gp.getPlayerManager().resetPlayer();
        gp.getScreenManager().get("PLAY").resetTimer();
        lvlMgr.loadCurrentLevel();
        gameStateManager.setMenu();

    }


    public void loadPlayScreenForLevel(int levelIndex) {
        gp.getPlayerManager().resetPlayer();
        gp.getScreenManager().get("PLAY").resetTimer();
        gp.getRuleEngine().reset();
        gameStateManager.setLoad();
    }

    public void startNewGameFromMenu() {
        gp.getRuleEngine().reset();
        lvlMgr.startNewGame();
        gp.getEntitySetter().loadEntities(
                lvlMgr.getEntityConfigs(),
                lvlMgr.getEnemyConfigs()
        );
        loadPlayScreenForLevel(1);
    }

    public void loadGame() {
        gp.getRuleEngine().reset();
        lvlMgr.loadProgressAndBegin();
        gp.getEntitySetter().loadEntities(
                lvlMgr.getEntityConfigs(),
                lvlMgr.getEnemyConfigs()
        );
        loadPlayScreenForLevel(lvlMgr.getCurrentIndex() + 1);
    }
}