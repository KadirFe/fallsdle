import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Fallsdle {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Fallsdle::createWindow);
    }

    private static void createWindow() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("TabbedPane.selected", Theme.GOLD);
            UIManager.put("TabbedPane.contentAreaColor", Theme.PANEL);
        } catch (Exception ignored) {
        }

        JFrame frame = new JFrame("Fallsdle");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.NIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = Theme.label("Fallsdle", Theme.TITLE, Theme.GOLD);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel tagline = Theme.label("Guess the Gravity Falls character.", Theme.BODY, Theme.PAPER_DIM);
        tagline.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);
        header.add(tagline, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.setBackground(Theme.PANEL);
        tabs.setForeground(Theme.INK);
        tabs.addTab("Play", new ClassicPanel());
        tabs.addTab("All Characters", new AllCharactersPanel());
        tabs.addTab("Stats", new StatsPanel());
        Runnable recolorTabs = () -> {
            for (int i = 0; i < tabs.getTabCount(); i++) {
                tabs.setForegroundAt(i, i == tabs.getSelectedIndex() ? Theme.INK : Theme.PAPER);
            }
        };
        tabs.addChangeListener(e -> recolorTabs.run());
        recolorTabs.run();

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(900, 700));
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}