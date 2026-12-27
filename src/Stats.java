import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public final class Stats {

    private Stats() {}

    public static final int BUCKETS = 10;

    private static final Preferences PREFS = Preferences.userNodeForPackage(Stats.class);
    private static final List<Runnable> LISTENERS = new ArrayList<>();

    public static int played() { return PREFS.getInt("stats.played", 0); }
    public static int wins() { return PREFS.getInt("stats.wins", 0); }
    public static int totalWinGuesses() { return PREFS.getInt("stats.totalGuesses", 0); }
    public static int best() { return PREFS.getInt("stats.best", 0); }
    public static int streak() { return PREFS.getInt("stats.streak", 0); }
    public static int maxStreak() { return PREFS.getInt("stats.maxStreak", 0); }
    public static int hintsUsed() { return PREFS.getInt("stats.hints", 0); }

    public static int winPercent() {
        return played() == 0 ? 0 : Math.round(100f * wins() / played());
    }

    public static String averageGuesses() {
        return wins() == 0 ? "-" : String.format(java.util.Locale.ROOT, "%.1f", (double) totalWinGuesses() / wins());
    }

    public static int[] distribution() {
        int[] d = new int[BUCKETS];
        String[] parts = PREFS.get("stats.dist", "").split(",");
        for (int i = 0; i < BUCKETS && i < parts.length; i++) {
            try {
                d[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return d;
    }

    public static int bucketFor(int guesses) {
        return Math.min(guesses, BUCKETS) - 1;
    }

    public static void recordWin(int guesses) {
        PREFS.putInt("stats.played", played() + 1);
        PREFS.putInt("stats.wins", wins() + 1);
        PREFS.putInt("stats.totalGuesses", totalWinGuesses() + guesses);
        if (best() == 0 || guesses < best()) PREFS.putInt("stats.best", guesses);
        int s = streak() + 1;
        PREFS.putInt("stats.streak", s);
        if (s > maxStreak()) PREFS.putInt("stats.maxStreak", s);
        int[] d = distribution();
        d[bucketFor(guesses)]++;
        saveDistribution(d);
        PREFS.putInt("stats.last", guesses);
        save();
    }

    public static void recordLoss() {
        PREFS.putInt("stats.played", played() + 1);
        PREFS.putInt("stats.streak", 0);
        PREFS.putInt("stats.last", 0);
        save();
    }

    public static void recordHint() {
        PREFS.putInt("stats.hints", hintsUsed() + 1);
        save();
    }

    public static int lastWinGuesses() {
        return PREFS.getInt("stats.last", 0);
    }

    public static void reset() {
        for (String k : new String[] {"stats.played", "stats.wins", "stats.totalGuesses", "stats.best",
                "stats.streak", "stats.maxStreak", "stats.hints", "stats.dist", "stats.last"}) {
            PREFS.remove(k);
        }
        save();
    }

    public static void addListener(Runnable r) {
        LISTENERS.add(r);
    }

    private static void saveDistribution(int[] d) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(d[i]);
        }
        PREFS.put("stats.dist", sb.toString());
    }

    private static void save() {
        try {
            PREFS.flush();
        } catch (Exception ignored) {
        }
        for (Runnable r : LISTENERS) r.run();
    }
}