package Input;

import Launcher.GamePanel;
import UI.Screen;

import java.awt.event.KeyEvent;

/** Keys of the rules window that is shown at the start of every level. */
public class RuleBoxInputHandler extends ScreenInputHandler {
    public RuleBoxInputHandler(KeyboardInputHandler keyboard, Screen screen, GamePanel gp) {
        super("RULE_BOX", keyboard, screen, gp);
        bindKeys();
    }

    @Override
    public void bindKeys() {
        getKeyboard().bindKey(KeyEvent.VK_ENTER, this::startPlaying);
        getKeyboard().bindKey(KeyEvent.VK_SPACE, this::startPlaying);
    }

    private void startPlaying() {
        getGp().getGameStateManager().setPlay();
    }
}