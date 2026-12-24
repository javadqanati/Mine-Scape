package Input;

import Launcher.GamePanel;
import UI.PlayScreen;
import UI.Screen;

import java.awt.event.KeyEvent;
import java.util.List;

public class PlayScreenInputHandler extends ScreenInputHandler {
    private final GamePanel gp;
    private final Screen screen;

    public PlayScreenInputHandler(KeyboardInputHandler keyboard,
                                  Screen screen,
                                  GamePanel gp) {
        super("PLAY", keyboard, screen, gp);
        this.gp     = gp;
        this.screen = screen;

        getScreen().setOptions(List.of(
                "Next Level",
                "Back to menu"
        ));

        bindKeys();
    }

    @Override
    public void bindKeys() {
        bindNavigationKeys();

        getKeyboard().bindKey(KeyEvent.VK_ENTER, () -> {
            PlayScreen ps = (PlayScreen) screen;
            if (ps.isGameFinished()) {
                boolean lastLevel = !gp.getGameController().getLevelManager().hasNextLevel();
                if (!lastLevel && screen.getCommandNum() == 0) {
                    gp.getGameController().onLevelComplete();
                } else {
                    gp.getGameStateManager().setMenu();
                }
            }
        });


        getKeyboard().bindKey(KeyEvent.VK_P, () -> {
            if (gp.getGameStateManager().isPlaying()) {
                gp.getGameStateManager().setPause();
            } else {
                gp.getGameStateManager().setPlay();
            }
        });
    }
}