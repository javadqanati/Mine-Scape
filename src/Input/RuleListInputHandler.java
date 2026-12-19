package Input;

import Launcher.GamePanel;
import UI.RuleFormScreen;
import UI.Screen;

import java.util.List;

public class RuleListInputHandler extends ScreenInputHandler {
    public RuleListInputHandler(KeyboardInputHandler keyboard, Screen screen, GamePanel gp) {
        super("RULE_LIST", keyboard, screen, gp);
        screen.setOptions(List.of("Add Rule", "Delete Last Rule", "Back"));
        setOptionActions(List.of(this::addRule, this::deleteLastRule, this::back));
        screen.setCommandNum(0);
        bindKeys();
    }

    private void addRule() {
        ((RuleFormScreen) getGp().getScreens().get("RULE_FORM")).reset();
        getGp().getGameStateManager().setRuleForm();
    }

    private void deleteLastRule() {
        getGp().getRuleSet().removeLast();
    }

    private void back() {
        getGp().getGameStateManager().setMenu();
    }
}
