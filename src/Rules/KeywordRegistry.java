package Rules;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** Maps a keyword of the rule language to the code that builds its object. */
public class KeywordRegistry<T> {
    private record Entry<E>(int arity, Function<String[], E> factory) {}

    private final Map<String, Entry<T>> entries = new HashMap<>();

    public void register(String keyword, int arity, Function<String[], T> factory) {
        entries.put(keyword, new Entry<>(arity, factory));
    }

    public boolean knows(String keyword) {
        return entries.containsKey(keyword);
    }

    public int arityOf(String keyword) {
        return entries.get(keyword).arity();
    }

    public T create(String keyword, String[] args) throws RuleSyntaxException {
        Entry<T> entry = entries.get(keyword);
        if (entry == null) throw new RuleSyntaxException("Unknown keyword: " + keyword);
        try {
            return entry.factory().apply(args);
        } catch (RuntimeException e) {
            throw new RuleSyntaxException("Bad argument for '" + keyword + "': " + e.getMessage());
        }
    }
}