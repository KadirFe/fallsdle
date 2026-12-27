import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Image;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public final class Portraits {

    private Portraits() {}

    public static final File FOLDER = new File("images");

    private static final String[] EXTENSIONS = {".png", ".jpg", ".jpeg", ".gif"};
    private static final Map<String, BufferedImage> ORIGINALS = new HashMap<>();
    private static final Map<String, ImageIcon> ICONS = new HashMap<>();

    public static String fileBase(GameCharacter c) {
        return c.name().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    public static String expectedFile(GameCharacter c) {
        return "images/" + fileBase(c) + ".png";
    }

    public static BufferedImage picture(GameCharacter c) {
        return original(c);
    }

    public static boolean hasPicture(GameCharacter c) {
        return original(c) != null;
    }

    private static final double[] SCALES = {1.0, 1.25, 1.5, 1.75, 2.0, 2.5, 3.0};

    public static ImageIcon icon(GameCharacter c, int size) {
        return ICONS.computeIfAbsent(c.name() + "@" + size, k -> {
            BufferedImage src = original(c);
            Image[] variants = new Image[SCALES.length];
            for (int i = 0; i < SCALES.length; i++) {
                int px = (int) Math.round(size * SCALES[i]);
                variants[i] = src != null ? rounded(src, px) : badge(c, px);
            }
            return new ImageIcon(new BaseMultiResolutionImage(variants));
        });
    }

    public static void reload() {
        ORIGINALS.clear();
        ICONS.clear();
    }

    public static int countFound() {
        int n = 0;
        for (GameCharacter c : CharacterData.ALL) if (hasPicture(c)) n++;
        return n;
    }

    private static BufferedImage original(GameCharacter c) {
        String key = c.name();
        if (ORIGINALS.containsKey(key)) return ORIGINALS.get(key);
        BufferedImage img = null;
        for (String ext : EXTENSIONS) {
            File f = new File(FOLDER, fileBase(c) + ext);
            if (f.isFile()) {
                try {
                    img = ImageIO.read(f);
                } catch (Exception e) {
                    System.err.println("Could not read " + f + ": " + e.getMessage());
                }
                if (img != null) break;
            }
        }
        ORIGINALS.put(key, img);
        return img;
    }

    private static BufferedImage rounded(BufferedImage src, int size) {
        int side = Math.min(src.getWidth(), src.getHeight());
        int x = (src.getWidth() - side) / 2;
        int y = (src.getHeight() - side) / 2;

        BufferedImage square = shrink(src.getSubimage(x, y, side, side), size);

        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        smooth(g);
        int arc = size / 4;
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, size, size, arc, arc);
        g.setComposite(AlphaComposite.SrcIn);
        g.drawImage(square, 0, 0, size, size, null);
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(Theme.LINE);
        g.setStroke(new BasicStroke(Math.max(1f, size / 32f)));
        g.drawRoundRect(0, 0, size - 1, size - 1, arc, arc);
        g.dispose();
        return out;
    }

    private static BufferedImage shrink(BufferedImage img, int target) {
        BufferedImage cur = img;
        int w = cur.getWidth();
        while (w / 2 >= target) {
            w /= 2;
            BufferedImage half = new BufferedImage(w, w, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = half.createGraphics();
            smooth(g);
            g.drawImage(cur, 0, 0, w, w, null);
            g.dispose();
            cur = half;
        }
        return cur;
    }

    private static BufferedImage badge(GameCharacter c, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        smooth(g);
        g.setColor(Theme.SPECIES_COLORS.getOrDefault(c.species(), Theme.PAPER_DIM));
        g.fillOval(0, 0, size - 1, size - 1);
        String text = initials(c.name());
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, size * 2 / 5)));
        g.setColor(Theme.INK);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (size - fm.stringWidth(text)) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return out;
    }

    private static String initials(String name) {
        String n = name.replaceFirst("^(Sheriff|Deputy|Agent|Lazy|The|Blind|Mrs\\.)\\s", "");
        StringBuilder sb = new StringBuilder();
        for (String w : n.split("\\s+")) if (!w.isEmpty() && sb.length() < 2) sb.append(w.substring(0, 1).toUpperCase(Locale.ROOT));
        return sb.toString();
    }

    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}