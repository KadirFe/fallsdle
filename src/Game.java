import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;

public final class Game {

    private Game() {}

    public enum Match { HIT, NEAR, MISS }

    private static final Random RANDOM = new Random(System.nanoTime());

    private static final Preferences PREFS = Preferences.userNodeForPackage(Game.class);
    private static final String BAG_KEY = "fallsdle.bag";
    private static final String LAST_KEY = "fallsdle.last";

    public static GameCharacter nextCharacter() {
        return nextCharacter(BAG_KEY, LAST_KEY);
    }

    public static GameCharacter nextCharacter(String bagKey, String lastKey) {
        List<String> bag = loadBag(bagKey);
        if (bag.isEmpty()) {
            for (GameCharacter c : CharacterData.ALL) bag.add(c.name());
            Collections.shuffle(bag, RANDOM);
            String last = PREFS.get(lastKey, "");
            if (bag.size() > 1 && bag.get(0).equals(last)) Collections.swap(bag, 0, bag.size() - 1);
        }
        String name = bag.remove(0);
        saveBag(bagKey, bag);
        PREFS.put(lastKey, name);
        return find(name);
    }

    private static List<String> loadBag(String bagKey) {
        List<String> bag = new ArrayList<>();
        String saved = PREFS.get(bagKey, "");
        if (!saved.isEmpty()) {
            for (String name : saved.split("\\|")) {
                if (find(name) != null) bag.add(name);
            }
        }
        return bag;
    }

    private static void saveBag(String bagKey, List<String> bag) {
        PREFS.put(bagKey, String.join("|", bag));
        try {
            PREFS.flush();
        } catch (Exception ignored) {
        }
    }

    private static GameCharacter find(String name) {
        for (GameCharacter c : CharacterData.ALL) {
            if (c.name().equals(name)) return c;
        }
        return null;
    }

    public static Match exact(String guess, String target) {
        return guess.equals(target) ? Match.HIT : Match.MISS;
    }

    public static Match affiliations(GameCharacter guess, GameCharacter target) {
        long shared = guess.affiliations().stream().filter(target.affiliations()::contains).count();
        if (shared == guess.affiliations().size() && shared == target.affiliations().size()) return Match.HIT;
        return shared > 0 ? Match.NEAR : Match.MISS;
    }

    public static Match debut(GameCharacter guess, GameCharacter target) {
        if (guess.debut() == target.debut()) return Match.HIT;
        return guess.season() == target.season() ? Match.NEAR : Match.MISS;
    }

    public static String debutArrow(GameCharacter guess, GameCharacter target) {
        if (guess.debut() == target.debut()) return "";
        return guess.debut() < target.debut() ? " \u25B2" : " \u25BC";
    }
}