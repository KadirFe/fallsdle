import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class StatsPanel extends JPanel {

    private final JPanel tiles = new JPanel(new GridLayout(2, 4, 10, 10));
    private final Chart chart = new Chart();

    public StatsPanel() {
        super(new BorderLayout(0, 16));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.label("Your stats", Theme.HEADING, Theme.PAPER), BorderLayout.WEST);
        JButton reset = Theme.button("Reset stats", false);
        reset.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this, "Delete all your stats? This can't be undone.",
                "Reset stats", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) Stats.reset();
        });
        titleRow.add(reset, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);
        tiles.setOpaque(false);
        top.add(tiles, BorderLayout.CENTER);

        JPanel chartBox = new JPanel(new BorderLayout(0, 8));
        chartBox.setOpaque(false);
        chartBox.add(Theme.label("Guesses needed to win", Theme.BOLD.deriveFont(15f), Theme.PAPER), BorderLayout.NORTH);
        chartBox.add(chart, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(chartBox, BorderLayout.CENTER);

        Stats.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        tiles.removeAll();
        tiles.add(tile(String.valueOf(Stats.played()), "Played"));
        tiles.add(tile(String.valueOf(Stats.wins()), "Wins"));
        tiles.add(tile(Stats.winPercent() + "%", "Win rate"));
        tiles.add(tile(Stats.averageGuesses(), "Avg. guesses per win"));
        tiles.add(tile(Stats.best() == 0 ? "-" : String.valueOf(Stats.best()), "Best (fewest guesses)"));
        tiles.add(tile(String.valueOf(Stats.streak()), "Current streak"));
        tiles.add(tile(String.valueOf(Stats.maxStreak()), "Best streak"));
        tiles.add(tile(String.valueOf(Stats.hintsUsed()), "Hints used"));
        tiles.revalidate();
        tiles.repaint();
        chart.repaint();
    }

    private JPanel tile(String value, String caption) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBackground(Theme.FIELD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.LINE),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)));
        JLabel v = Theme.label(value, Theme.TITLE.deriveFont(34f), Theme.GOLD);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel c = Theme.label(caption, Theme.BODY.deriveFont(13f), Theme.PAPER_DIM);
        c.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(v, BorderLayout.CENTER);
        p.add(c, BorderLayout.SOUTH);
        return p;
    }

    private static class Chart extends JPanel {
        Chart() {
            setOpaque(false);
            setPreferredSize(new Dimension(400, 300));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int[] d = Stats.distribution();
            int max = 1;
            for (int v : d) max = Math.max(max, v);
            int last = Stats.lastWinGuesses();
            int lastBucket = last > 0 ? Stats.bucketFor(last) : -1;

            int rows = d.length;
            int gap = 6;
            int rowH = Math.max(18, Math.min(30, (getHeight() - gap * rows) / rows));
            int labelW = 44;
            int maxBar = getWidth() - labelW - 10;
            g.setFont(Theme.BOLD);
            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i < rows; i++) {
                int y = i * (rowH + gap);
                String label = i == rows - 1 ? rows + "+" : String.valueOf(i + 1);
                g.setColor(Theme.PAPER_DIM);
                g.drawString(label, labelW - 10 - fm.stringWidth(label), y + (rowH + fm.getAscent()) / 2 - 2);

                String count = String.valueOf(d[i]);
                int w = Math.max(fm.stringWidth(count) + 16, (int) ((double) d[i] / max * maxBar));
                Color bar = i == lastBucket ? Theme.GOLD : (d[i] > 0 ? Theme.HIT : Theme.LINE);
                g.setColor(bar);
                g.fillRoundRect(labelW, y, w, rowH, 6, 6);
                g.setColor(i == lastBucket ? Theme.INK : Color.WHITE);
                g.drawString(count, labelW + w - fm.stringWidth(count) - 8, y + (rowH + fm.getAscent()) / 2 - 2);
            }
            g.dispose();
        }
    }
}