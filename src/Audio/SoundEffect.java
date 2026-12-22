package Audio;

import java.net.URL;

public final class SoundEffect extends Sound {

    public SoundEffect() {
        super();
        setSoundEffect("Gold", "memory_fragment");
        setSoundEffect("Cursor", "cursor");
        setSoundEffect("Next Level", "level_up");
        setSoundEffect("Game Over", "game_over");
        setSoundEffect("confirm", "confirm");
        setSoundEffect("denied", "denied");
        setSoundEffect("exit_open", "exit_open");
        setSoundEffect("explosion", "explosion");
        setSoundEffect("fuse", "fuse");
        setSoundEffect("Game Over", "game_over");
        setSoundEffect("gold", "gold");
        setSoundEffect("hurt", "hurt");
        setSoundEffect("mine", "mine");
        setSoundEffect("powerup", "powerup");
        setSoundEffect("rock_land", "rock_land");
        setSoundEffect("rock_shake", "rock_shake");
    }

    public void setSoundEffect(String name, String path) {
        getClipUrls().put(name, getClass().getResource("/sound/sfx/" + path + ".wav"));
    }

    public void setEffect(String name) {
        URL url = getClipUrls().get(name);
        if (url != null) {
            loadClip(url);
        }
    }

    public void play() {
        if (getClip() != null) {
            getClip().stop();
            getClip().setFramePosition(0);
            getClip().start();
        }
    }
}