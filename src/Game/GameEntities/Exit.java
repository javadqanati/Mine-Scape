package Game.GameEntities;

import Launcher.GamePanel;
import UI.GameFinishable;
import UI.Screen;

import java.awt.image.BufferedImage;

/** The exit of a level. It stays locked until the player has mined the gold the level asks for. */
public final class Exit extends Entity implements Interactable {
    private BufferedImage lockedSprite;

    public Exit(GamePanel gp) {
        super(gp);
        setName("Exit");
        setPassable(false);
        getImages();
    }

    @Override
    public void getImages() {
        BufferedImage exitSprite = getMaker().objectImageSetup("/Object/doorS");
        if (exitSprite != null) {
            setSpriteFrames(getDirection(), exitSprite);
        }
        lockedSprite = getMaker().objectImageSetup("/Object/door_iron");
    }

    private int goldMissing() {
        int required = getGp().getGameController().getLevelManager().getGoldRequired();
        return required - getGp().getPlayer().getLevelGold();
    }

    @Override
    public BufferedImage getCurrentSprite(DirectionType dirType, int num) {
        if (goldMissing() > 0 && lockedSprite != null) {
            return lockedSprite;
        }
        return super.getCurrentSprite(dirType, num);
    }

    @Override
    public void onPlayerInteract(Player player) {
        int missing = goldMissing();
        Screen screen = getGp().getScreenManager().all().get("PLAY");
        if (missing > 0) {
            screen.showNotification("The exit is locked. Mine " + missing + " more gold.");
            return;
        }
        if (screen instanceof GameFinishable finishable) {
            finishable.setGameFinished(true);
        }
    }
}