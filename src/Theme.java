import java.awt.Color;
import java.awt.Font;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

public final class Theme {

    private Theme() {}

    public static final Color NIGHT = new Color(0x0d1915);
    public static final Color PANEL = new Color(0x182b25);
    public static final Color FIELD = new Color(0x13231e);
    public static final Color LINE = new Color(0x2c443b);
    public static final Color PAPER = new Color(0xefe4c8);
    public static final Color PAPER_DIM = new Color(0xb9ae94);
    public static final Color INK = new Color(0x1d1a14);
    public static final Color GOLD = new Color(0xe3b54c);

    public static final Color HIT = new Color(0x3d8a4e);
    public static final Color NEAR = new Color(0xc7812a);
    public static final Color MISS = new Color(0x9a3a31);

    public static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 44);
    public static final Font HEADING = new Font(Font.SERIF, Font.BOLD, 22);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 14);

    public static final Map<String, Color> SPECIES_COLORS = Map.ofEntries(
        Map.entry("Human", new Color(0xe8c07a)),
        Map.entry("Pig", new Color(0xf0a9b6)),
        Map.entry("Demon", new Color(0xf2d24b)),
        Map.entry("Gnome", new Color(0xd77b5c)),
        Map.entry("Merman", new Color(0x6fc1c8)),
        Map.entry("Monster", new Color(0x9fb57a)),
        Map.entry("Clone", new Color(0xc8b28a)),
        Map.entry("Robot", new Color(0x9aa7b0)),
        Map.entry("Cosmic Being", new Color(0xb9a3e0)),
        Map.entry("Unicorn", new Color(0xe6b8e8)),
        Map.entry("Game Character", new Color(0x7fb0e8)),
        Map.entry("Goat", new Color(0xd9cfb8)),
        Map.entry("Ghost", new Color(0xb8e0d2)),
        Map.entry("Cherub", new Color(0xf5c6d6))
    );

    public static Color colorFor(Game.Match m) {
        return switch (m) {
            case HIT -> HIT;
            case NEAR -> NEAR;
            case MISS -> MISS;
        };
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBackground(primary ? GOLD : PANEL);
        b.setForeground(primary ? INK : GOLD);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD, 2),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }
}