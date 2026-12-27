import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class ClassicPanel extends JPanel {

    private static final String[] HEADERS = {"Character", "Gender", "Species", "Age", "Affiliation", "Alignment", "Debut"};

    private GameCharacter target;
    private int guessCount;
    private int round = 0;

    private final JPanel rows = new JPanel();
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.PAPER_DIM);
    private final GuessInput input = new GuessInput(this::guess, true);
    private final JButton newGame = Theme.button("Next character", false);
    private final JLabel reveal = new JLabel();
    private final JButton giveUp = Theme.button("Give up", false);
    private final JButton hint1 = Theme.button(" ", false);
    private final JButton hint2 = Theme.button(" ", false);

    private static final int FLIP_STAGGER_MS = 170;
    private static final int FLIP_DURATION_MS = 380;
    private static final int HINT1_AT = 5;
    private static final int HINT2_AT = 8;
    private boolean finished;
    private int wrongGuesses;
    private boolean hint1Shown;
    private boolean hint2Shown;

    public ClassicPanel() {
        super(new BorderLayout(0, 12));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(Theme.label("Who's in the journal?", Theme.HEADING, Theme.PAPER));
        titles.add(status);
        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setOpaque(false);
        titleRow.add(titles, BorderLayout.CENTER);
        titleRow.add(reveal, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);
        top.add(input, BorderLayout.CENTER);
        JPanel hints = new JPanel(new GridLayout(1, 2, 8, 0));
        hints.setOpaque(false);
        hints.add(hint1);
        hints.add(hint2);
        top.add(hints, BorderLayout.SOUTH);
        hint1.addActionListener(e -> showHint(1));
        hint2.addActionListener(e -> showHint(2));

        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(Theme.PANEL);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(Theme.PANEL);
        holder.add(rows, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.PANEL);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(legend(), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(giveUp);
        buttons.add(newGame);
        bottom.add(buttons, BorderLayout.EAST);
        giveUp.addActionListener(e -> giveUp());
        newGame.addActionListener(e -> {
            if (!finished && guessCount > 0) Stats.recordLoss();
            start(Game.nextCharacter());
        });

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        start(Game.nextCharacter());
    }

    private void start(GameCharacter t) {
        target = t;
        round++;
        guessCount = 0;
        wrongGuesses = 0;
        finished = false;
        hint1Shown = false;
        hint2Shown = false;
        giveUp.setEnabled(true);
        rows.removeAll();
        rows.add(headerRow());
        input.reset();
        reveal.setIcon(null);
        updateStatus();
        updateHints();
        rows.revalidate();
        rows.repaint();
    }

    private void guess(GameCharacter c) {
        guessCount++;
        JPanel row = guessRow(c);
        rows.add(row, 1);
        if (c.name().equals(target.name())) {
            finished = true;
            giveUp.setEnabled(false);
            Stats.recordWin(guessCount);
            input.setActive(false);
            int roundNow = round;
            GameCharacter solved = target;
            int guessesNow = guessCount;
            flip(row, () -> {
                if (round != roundNow) return;
                reveal.setIcon(Portraits.icon(solved, 72));
                status.setForeground(Theme.GOLD);
                status.setText("Solved! It was " + solved.name() + ", first seen in \"" + solved.debutTitle()
                    + "\" (" + solved.debutLabel() + "). " + guessesNow + " guess" + (guessesNow == 1 ? "" : "es") + ".");
                WinDialog.show(this, solved, guessesNow, () -> start(Game.nextCharacter()));
            });
        } else {
            wrongGuesses++;
            updateStatus();
            flip(row, null);
        }
        updateHints();
        rows.revalidate();
        rows.repaint();
    }

    private void giveUp() {
        if (finished) return;
        finished = true;
        Stats.recordLoss();
        input.setActive(false);
        giveUp.setEnabled(false);
        JPanel answerRow = guessRow(target);
        rows.add(answerRow, 1);
        flip(answerRow, null);
        reveal.setIcon(Portraits.icon(target, 72));
        status.setForeground(new Color(0xe38a7e));
        status.setText("You gave up. It was " + target.name() + ", first seen in \"" + target.debutTitle()
            + "\" (" + target.debutLabel() + "). Your streak is reset.");
        updateHints();
        rows.revalidate();
        rows.repaint();
    }

    private void showHint(int n) {
        if (finished) return;
        if (n == 1 && !hint1Shown && wrongGuesses >= HINT1_AT) hint1Shown = true;
        else if (n == 2 && !hint2Shown && wrongGuesses >= HINT2_AT) hint2Shown = true;
        else return;
        Stats.recordHint();
        updateHints();
    }

    private void updateHints() {
        String letter = target.name().substring(0, 1).toUpperCase(Locale.ROOT);
        setupHint(hint1, "Hint 1: debut episode", HINT1_AT, hint1Shown,
            "Debut episode: \"" + target.debutTitle() + "\"");
        setupHint(hint2, "Hint 2: first letter", HINT2_AT, hint2Shown,
            "First letter of the name: " + letter);
    }

    private void setupHint(JButton b, String name, int unlockAt, boolean shown, String revealed) {
        if (shown) {
            b.setText(revealed);
            b.setEnabled(true);
            b.setBackground(Theme.FIELD);
            b.setForeground(Theme.PAPER);
        } else if (finished) {
            b.setText(name);
            b.setEnabled(false);
            b.setBackground(Theme.PANEL);
        } else if (wrongGuesses >= unlockAt) {
            b.setText("Show " + name.toLowerCase(Locale.ROOT));
            b.setEnabled(true);
            b.setBackground(Theme.GOLD);
            b.setForeground(Theme.INK);
        } else {
            int left = unlockAt - wrongGuesses;
            b.setText(name + "  \u00B7  unlocks in " + left + " wrong guess" + (left == 1 ? "" : "es"));
            b.setEnabled(false);
            b.setBackground(Theme.PANEL);
        }
    }

    private void updateStatus() {
        status.setForeground(Theme.PAPER_DIM);
        status.setText("Round " + round + "  \u00B7  Guesses: " + guessCount);
    }

    private JPanel rowPanel() {
        JPanel p = new JPanel(new GridLayout(1, HEADERS.length, 6, 0));
        p.setBackground(Theme.PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        return p;
    }

    private JPanel headerRow() {
        JPanel p = rowPanel();
        for (String h : HEADERS) {
            JLabel l = Theme.label(h.toUpperCase(Locale.ROOT), Theme.BOLD.deriveFont(12f), Theme.PAPER_DIM);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            p.add(l);
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return p;
    }

    private JPanel guessRow(GameCharacter c) {
        JPanel p = rowPanel();
        JLabel name = tile(c.name(), Theme.FIELD);
        name.setIcon(Portraits.icon(c, 46));
        name.setIconTextGap(8);
        name.setHorizontalAlignment(SwingConstants.LEFT);
        name.setText("<html>" + c.name() + "</html>");
        name.setToolTipText(Portraits.hasPicture(c) ? c.name() : "No picture yet: add " + Portraits.expectedFile(c));
        name.setForeground(Theme.SPECIES_COLORS.getOrDefault(c.species(), Theme.PAPER));
        p.add(name);
        p.add(tile(c.gender(), Theme.colorFor(Game.exact(c.gender(), target.gender()))));
        p.add(tile(c.species(), Theme.colorFor(Game.exact(c.species(), target.species()))));
        p.add(tile(c.age(), Theme.colorFor(Game.exact(c.age(), target.age()))));
        p.add(tile(String.join(", ", c.affiliations()), Theme.colorFor(Game.affiliations(c, target))));
        p.add(tile(c.alignment(), Theme.colorFor(Game.exact(c.alignment(), target.alignment()))));
        JLabel debut = tile(c.debutLabel() + Game.debutArrow(c, target), Theme.colorFor(Game.debut(c, target)));
        debut.setToolTipText(c.debutTitle());
        p.add(debut);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return p;
    }

    private void flip(JPanel row, Runnable done) {
        List<FlipTile> tiles = new ArrayList<>();
        Component[] parts = row.getComponents();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i] instanceof FlipTile f) {
                f.progress = 0f;
                tiles.add(f);
            }
        }
        long startTime = System.currentTimeMillis();
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            boolean allDone = true;
            for (int i = 0; i < tiles.size(); i++) {
                float p = (elapsed - (float) i * FLIP_STAGGER_MS) / FLIP_DURATION_MS;
                p = Math.max(0f, Math.min(1f, p));
                tiles.get(i).progress = p;
                tiles.get(i).repaint();
                if (p < 1f) allDone = false;
            }
            if (allDone) {
                timer.stop();
                if (done != null) done.run();
            }
        });
        timer.start();
    }

    private static class FlipTile extends JLabel {
        float progress = 1f;

        FlipTile(String html) {
            super(html, SwingConstants.CENTER);
        }

        @Override
        public void paint(Graphics g0) {
            if (progress >= 1f) {
                super.paint(g0);
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            double scaleY = Math.max(0.02, Math.abs(Math.cos(Math.PI * progress)));
            double mid = getHeight() / 2.0;
            g.translate(0, mid);
            g.scale(1, scaleY);
            g.translate(0, -mid);
            if (progress < 0.5f) {
                g.setColor(Theme.LINE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.FIELD);
                g.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            } else {
                super.paint(g);
            }
            g.dispose();
        }
    }

    private JLabel tile(String text, Color bg) {
        JLabel l = new FlipTile("<html><div style='text-align:center'>" + text + "</div></html>");
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(Color.WHITE);
        l.setFont(Theme.BOLD);
        l.setPreferredSize(new Dimension(110, 60));
        l.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        return l;
    }

    private JPanel legend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        p.add(swatch(Theme.HIT, "Correct"));
        p.add(swatch(Theme.NEAR, "Partial / same season"));
        p.add(swatch(Theme.MISS, "Wrong"));
        p.add(Theme.label("\u25B2\u25BC debut is later / earlier", Theme.BODY.deriveFont(13f), Theme.PAPER_DIM));
        return p;
    }

    private JPanel swatch(Color c, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JPanel box = new JPanel();
        box.setBackground(c);
        box.setPreferredSize(new Dimension(14, 14));
        p.add(box);
        p.add(Theme.label(text, Theme.BODY.deriveFont(13f), Theme.PAPER_DIM));
        p.add(Box.createHorizontalStrut(4));
        return p;
    }
}