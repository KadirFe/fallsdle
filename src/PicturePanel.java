import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.color.ColorSpace;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.util.Random;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class PicturePanel extends JPanel {

    private static final double[] ZOOMS = {5.0, 3.8, 3.0, 2.4, 1.9, 1.55, 1.3, 1.1, 1.0};
    private static final int COLOR_AFTER = 3;
    private static final Preferences PREFS = Preferences.userNodeForPackage(PicturePanel.class);
    private static final Random RANDOM = new Random(System.nanoTime());

    private GameCharacter target;
    private int guessCount;
    private int wrongGuesses;
    private int round;
    private boolean finished;

    private final ZoomView view = new ZoomView();
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.PAPER_DIM);
    private final JLabel zoomInfo = Theme.label(" ", Theme.BODY.deriveFont(13f), Theme.PAPER_DIM);
    private final JLabel miniStats = Theme.label(" ", Theme.BODY.deriveFont(13f), Theme.PAPER_DIM);
    private final GuessInput input = new GuessInput(this::guess, false);
    private final JPanel guesses = new JPanel();
    private final JButton giveUp = Theme.button("Give up", false);
    private final JButton next = Theme.button("Next picture", false);

    public PicturePanel() {
        super(new BorderLayout(0, 12));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(Theme.label("Whose picture is this?", Theme.HEADING, Theme.PAPER));
        titles.add(status);

        JPanel viewBox = new JPanel(new BorderLayout(0, 8));
        viewBox.setOpaque(false);
        viewBox.add(view, BorderLayout.CENTER);
        viewBox.add(zoomInfo, BorderLayout.SOUTH);
        viewBox.setPreferredSize(new Dimension(420, 450));
        JPanel viewWrap = new JPanel(new BorderLayout());
        viewWrap.setOpaque(false);
        viewWrap.add(viewBox, BorderLayout.NORTH);

        guesses.setLayout(new BoxLayout(guesses, BoxLayout.Y_AXIS));
        guesses.setBackground(Theme.PANEL);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(Theme.PANEL);
        holder.add(guesses, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.PANEL);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(input, BorderLayout.NORTH);
        right.add(scroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(18, 0));
        center.setOpaque(false);
        center.add(viewWrap, BorderLayout.WEST);
        center.add(right, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(giveUp);
        buttons.add(next);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(miniStats, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        giveUp.addActionListener(e -> giveUp());
        next.addActionListener(e -> {
            if (!finished && guessCount > 0) recordLoss();
            start();
        });

        add(titles, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        start();
    }

    private void start() {
        GameCharacter t = null;
        for (int i = 0; i < CharacterData.ALL.size() * 2; i++) {
            GameCharacter c = Game.nextCharacter("fallsdle.picbag", "fallsdle.piclast");
            if (Portraits.hasPicture(c)) {
                t = c;
                break;
            }
        }
        target = t;
        round++;
        guessCount = 0;
        wrongGuesses = 0;
        finished = false;
        guesses.removeAll();
        guesses.revalidate();
        guesses.repaint();
        input.reset();
        giveUp.setEnabled(target != null);
        if (target == null) {
            view.setPicture(null);
            input.setActive(false);
            status.setText("No pictures found. Add pictures to the images folder first.");
            return;
        }
        view.setPicture(Portraits.picture(target));
        view.setZoom(ZOOMS[0], false);
        view.setColor(false);
        updateStatus();
        updateMiniStats();
    }

    private void guess(GameCharacter c) {
        guessCount++;
        boolean right = c.name().equals(target.name());
        guesses.add(guessRow(c, right), 0);
        if (right) {
            finished = true;
            giveUp.setEnabled(false);
            input.setActive(false);
            recordWin();
            revealAll();
            status.setForeground(Theme.GOLD);
            status.setText("Solved! It was " + target.name() + ". " + guessCount + " guess" + (guessCount == 1 ? "" : "es") + ".");
            int roundNow = round;
            GameCharacter solved = target;
            int guessesNow = guessCount;
            Timer t = new Timer(900, e -> {
                if (round == roundNow) {
                    WinDialog.show(this, solved, guessesNow, streak(), maxStreak(), this::start);
                }
            });
            t.setRepeats(false);
            t.start();
        } else {
            wrongGuesses++;
            view.setZoom(ZOOMS[Math.min(wrongGuesses, ZOOMS.length - 1)], true);
            if (wrongGuesses >= COLOR_AFTER) view.setColor(true);
            updateStatus();
        }
        guesses.revalidate();
        guesses.repaint();
    }

    private void giveUp() {
        if (finished || target == null) return;
        finished = true;
        recordLoss();
        input.setActive(false);
        giveUp.setEnabled(false);
        guesses.add(guessRow(target, true), 0);
        revealAll();
        status.setForeground(new Color(0xe38a7e));
        status.setText("You gave up. It was " + target.name() + ". Your picture streak is reset.");
        guesses.revalidate();
        guesses.repaint();
    }

    private void revealAll() {
        view.setColor(true);
        view.setZoom(1.0, true);
        zoomInfo.setText("Full picture");
    }

    private void updateStatus() {
        status.setForeground(Theme.PAPER_DIM);
        status.setText("Round " + round + "  \u00B7  Guesses: " + guessCount);
        double z = ZOOMS[Math.min(wrongGuesses, ZOOMS.length - 1)];
        String zoomText = z <= 1.0 ? "Full picture" : String.format(java.util.Locale.ROOT, "Zoom %.1fx", z);
        String colorText = wrongGuesses >= COLOR_AFTER ? "in color"
            : "colors appear in " + (COLOR_AFTER - wrongGuesses) + " wrong guess" + (COLOR_AFTER - wrongGuesses == 1 ? "" : "es");
        zoomInfo.setText(zoomText + "  \u00B7  " + colorText);
    }

    private JPanel guessRow(GameCharacter c, boolean right) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(right ? Theme.HIT : Theme.MISS);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 3, 0, Theme.PANEL),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        JLabel icon = new JLabel(Portraits.icon(c, 36));
        JLabel name = Theme.label(c.name(), Theme.BOLD.deriveFont(15f), Color.WHITE);
        p.add(icon, BorderLayout.WEST);
        p.add(name, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private int played() { return PREFS.getInt("pic.played", 0); }
    private int wins() { return PREFS.getInt("pic.wins", 0); }
    private int streak() { return PREFS.getInt("pic.streak", 0); }
    private int maxStreak() { return PREFS.getInt("pic.maxStreak", 0); }

    private void recordWin() {
        PREFS.putInt("pic.played", played() + 1);
        PREFS.putInt("pic.wins", wins() + 1);
        int s = streak() + 1;
        PREFS.putInt("pic.streak", s);
        if (s > maxStreak()) PREFS.putInt("pic.maxStreak", s);
        flush();
        updateMiniStats();
    }

    private void recordLoss() {
        PREFS.putInt("pic.played", played() + 1);
        PREFS.putInt("pic.streak", 0);
        flush();
        updateMiniStats();
    }

    private void flush() {
        try {
            PREFS.flush();
        } catch (Exception ignored) {
        }
    }

    private void updateMiniStats() {
        miniStats.setText("Picture mode:  " + played() + " played  \u00B7  " + wins() + " wins  \u00B7  streak "
            + streak() + "  \u00B7  best streak " + maxStreak());
    }

    private static class ZoomView extends JComponent {
        private BufferedImage colorImg;
        private BufferedImage grayImg;
        private boolean inColor;
        private double zoom = 1.0;
        private double shownZoom = 1.0;
        private double focusX = 0.5;
        private double focusY = 0.5;
        private Timer anim;

        ZoomView() {
            setPreferredSize(new Dimension(400, 400));
        }

        void setPicture(BufferedImage img) {
            colorImg = img;
            grayImg = null;
            if (img != null) {
                BufferedImage copy = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = copy.createGraphics();
                g.drawImage(img, 0, 0, null);
                g.dispose();
                grayImg = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null).filter(copy, null);
                focusX = 0.3 + RANDOM.nextDouble() * 0.4;
                focusY = 0.25 + RANDOM.nextDouble() * 0.4;
            }
            repaint();
        }

        void setColor(boolean c) {
            inColor = c;
            repaint();
        }

        void setZoom(double z, boolean animate) {
            zoom = z;
            if (anim != null) anim.stop();
            if (!animate) {
                shownZoom = z;
                repaint();
                return;
            }
            double from = shownZoom;
            long start = System.currentTimeMillis();
            anim = new Timer(15, e -> {
                double t = Math.min(1.0, (System.currentTimeMillis() - start) / 450.0);
                double ease = 1 - Math.pow(1 - t, 3);
                shownZoom = from + (zoom - from) * ease;
                repaint();
                if (t >= 1.0) ((Timer) e.getSource()).stop();
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int size = Math.min(getWidth(), getHeight());
            int ox = (getWidth() - size) / 2;
            int oy = (getHeight() - size) / 2;
            RoundRectangle2D frame = new RoundRectangle2D.Double(ox, oy, size, size, 24, 24);
            g.setColor(Theme.FIELD);
            g.fill(frame);
            BufferedImage img = inColor ? colorImg : grayImg;
            if (img != null) {
                int side = Math.min(img.getWidth(), img.getHeight());
                int baseX = (img.getWidth() - side) / 2;
                int baseY = (img.getHeight() - side) / 2;
                double view = side / Math.max(1.0, shownZoom);
                double vx = baseX + focusX * side - view / 2;
                double vy = baseY + focusY * side - view / 2;
                vx = Math.max(baseX, Math.min(baseX + side - view, vx));
                vy = Math.max(baseY, Math.min(baseY + side - view, vy));
                g.clip(frame);
                g.drawImage(img, ox, oy, ox + size, oy + size,
                    (int) Math.round(vx), (int) Math.round(vy), (int) Math.round(vx + view), (int) Math.round(vy + view), null);
                g.setClip(null);
            }
            g.setColor(Theme.GOLD);
            g.setStroke(new java.awt.BasicStroke(3f));
            g.draw(new RoundRectangle2D.Double(ox + 1.5, oy + 1.5, size - 3, size - 3, 24, 24));
            g.dispose();
        }
    }
}