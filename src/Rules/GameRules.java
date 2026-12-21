package Rules;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

public final class GameRules {
    private static final String PATH = "/rules/game_rules.txt";
    private static final List<String> LINES = load();

    private GameRules() {}

    public static List<String> getLines() {
        return LINES;
    }

    private static List<String> load() {
        try (InputStream is = GameRules.class.getResourceAsStream(PATH)) {
            if (is == null) return List.of("[could not find " + PATH + "]");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().filter(line -> !line.isBlank()).collect(Collectors.toList());
            }
        } catch (Exception e) {
            return List.of("[could not read the game rules]");
        }
    }
}