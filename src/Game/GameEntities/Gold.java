package Game.GameEntities;

import Launcher.GamePanel;
import Rules.GameEventType;

import java.awt.image.BufferedImage;

public final class Gold extends Entity implements Interactable{

    public Gold(GamePanel gp) {
        super(gp);
        setName("Gold");
        getImages();
    }

    @Override
    public void getImages() {
        BufferedImage sprite = getMaker().objectImageSetup("/Object/gold");

        if (sprite != null) {
            setSpriteFrames(getDirection(), sprite);
        }
    }

    @Override
    public void onPlayerInteract(Player player) {
        getGp().getAudioManager().playSE("Gold");
        Player.setCollectedGolds(player.getCollectedGolds() + 1);
        getGp().getRuleEngine().fire(GameEventType.GOLD_COLLECTED);
        player.getGp().getEntityManager().getEntities().remove(this);
    }
}