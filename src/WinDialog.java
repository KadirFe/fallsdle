import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class WinDialog {

    private WinDialog() {}

    public static void show(Component parent, GameCharacter c, int guesses, Runnable onNext) {
        show(parent, c, guesses, Stats.streak(), Stats.maxStreak(), onNext);
    }

    public static void show(Component parent, GameCharacter c, int guesses, int streak, int bestStreak, Runnable onNext) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, "You got it!", JDialog.ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.PANEL);
        root.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.GOLD, 3),
            BorderFactory.createEmptyBorder(24, 32, 24, 32)));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(centered(Theme.label("You got it!", Theme.TITLE.deriveFont(38f), Theme.GOLD)));
        center.add(Box.createVerticalStrut(14));
        center.add(centered(new JLabel(Portraits.icon(c, 170))));
        center.add(Box.createVerticalStrut(14));
        center.add(centered(Theme.label(c.name(), Theme.HEADING.deriveFont(26f), Theme.PAPER)));
        center.add(Box.createVerticalStrut(4));
        center.add(centered(Theme.label("First seen in \"" + c.debutTitle() + "\" (" + c.debutLabel() + ")",
            Theme.BODY, Theme.PAPER_DIM)));
        center.add(Box.createVerticalStrut(4));
        center.add(centered(Theme.label(c.species() + "  \u00B7  " + String.join(", ", c.affiliations()),
            Theme.BODY, Theme.PAPER_DIM)));

        JPanel numbers = new JPanel(new GridLayout(1, 3, 10, 0));
        numbers.setOpaque(false);
        numbers.add(stat(String.valueOf(guesses), guesses == 1 ? "Guess" : "Guesses"));
        numbers.add(stat(String.valueOf(streak), "Current streak"));
        numbers.add(stat(String.valueOf(bestStreak), "Best streak"));

        String verdict = guesses == 1 ? "First try!"
            : guesses <= 3 ? "Amazing!"
            : guesses <= 6 ? "Nice work, Mbasakk."
            : "You cracked it in the end!";
        JLabel verdictLabel = Theme.label(verdict, Theme.BOLD.deriveFont(15f), Theme.PAPER);
        verdictLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel middle = new JPanel(new BorderLayout(0, 12));
        middle.setOpaque(false);
        middle.add(verdictLabel, BorderLayout.NORTH);
        middle.add(numbers, BorderLayout.CENTER);

        JButton next = Theme.button("Next character", true);
        JButton close = Theme.button("Close", false);
        next.addActionListener(e -> {
            d.dispose();
            onNext.run();
        });
        close.addActionListener(e -> d.dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(next);
        buttons.add(close);

        JPanel bottom = new JPanel(new BorderLayout(0, 18));
        bottom.setOpaque(false);
        bottom.add(middle, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        root.add(center, BorderLayout.NORTH);
        root.add(bottom, BorderLayout.CENTER);

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        root.getActionMap().put("close", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(next);
        d.pack();
        d.setMinimumSize(new Dimension(460, d.getHeight()));
        d.setResizable(false);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private static JComponent centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    private static JPanel stat(String value, String caption) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBackground(Theme.FIELD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.LINE),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel v = Theme.label(value, Theme.TITLE.deriveFont(30f), Theme.GOLD);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel c = Theme.label(caption, Theme.BODY.deriveFont(13f), Theme.PAPER_DIM);
        c.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(v, BorderLayout.CENTER);
        p.add(c, BorderLayout.SOUTH);
        return p;
    }
}