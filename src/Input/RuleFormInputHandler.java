package Input;

import Launcher.GamePanel;
import UI.RuleFormScreen;
import UI.Screen;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class RuleFormInputHandler extends ScreenInputHandler {
    private final RuleFormScreen form;

    public RuleFormInputHandler(KeyboardInputHandler keyboard, Screen screen, GamePanel gp) {
        super("RULE_FORM", keyboard, screen, gp);
        this.form = (RuleFormScreen) screen;

        List<String> options = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        for (int i = 0; i < form.getFieldCount(); i++) {
            options.add("Field " + i);
            actions.add(() -> form.changeSelected(1));
        }
        options.add("Save Rule");
        actions.add(form::save);
        options.add("Cancel");
        actions.add(form::cancel);

        screen.setOptions(options);
        setOptionActions(actions);
        screen.setCommandNum(0);
        bindKeys();
    }

    @Override
    public void bindKeys() {
        super.bindKeys();
        getKeyboard().bindKey(KeyEvent.VK_LEFT, () -> form.changeSelected(-1));
        getKeyboard().bindKey(KeyEvent.VK_RIGHT, () -> form.changeSelected(1));
    }
}
