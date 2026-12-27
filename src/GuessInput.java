import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class GuessInput extends JPanel {

    private final JTextField field = new JTextField();
    private final DefaultListModel<GameCharacter> model = new DefaultListModel<>();
    private final JList<GameCharacter> list = new JList<>(model);
    private final JButton button = Theme.button("Guess", true);
    private final Set<String> alreadyGuessed = new HashSet<>();
    private final Consumer<GameCharacter> onGuess;
    private final boolean showSpecies;

    public GuessInput(Consumer<GameCharacter> onGuess, boolean showSpecies) {
        super(new BorderLayout(0, 6));
        this.onGuess = onGuess;
        this.showSpecies = showSpecies;
        setOpaque(false);

        field.setFont(Theme.BODY.deriveFont(18f));
        field.setBackground(Theme.FIELD);
        field.setForeground(Theme.PAPER);
        field.setCaretColor(Theme.GOLD);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.LINE, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(field, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);

        list.setVisibleRowCount(5);
        list.setBackground(Theme.FIELD);
        list.setForeground(Theme.PAPER);
        list.setSelectionBackground(Theme.LINE);
        list.setSelectionForeground(Theme.GOLD);
        list.setFont(Theme.BODY);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean selected, boolean focus) {
                GameCharacter c = (GameCharacter) value;
                String text = showSpecies ? c.name() + "   \u00B7   " + c.species() : c.name();
                JLabel lbl = (JLabel) super.getListCellRendererComponent(l, text, index, selected, focus);
                lbl.setIcon(Portraits.icon(c, 28));
                lbl.setIconTextGap(10);
                lbl.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
                return lbl;
            }
        });
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.setPreferredSize(new Dimension(300, 150));

        add(row, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int i = list.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN && i < model.size() - 1) select(i + 1);
                if (e.getKeyCode() == KeyEvent.VK_UP && i > 0) select(i - 1);
            }
        });
        field.addActionListener(e -> submit());
        button.addActionListener(e -> submit());
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) submit();
            }
        });
        refresh();

        addHierarchyListener(e -> {
            if (isShowing() && field.isEnabled()) SwingUtilities.invokeLater(field::requestFocusInWindow);
        });
    }

    private void select(int i) {
        list.setSelectedIndex(i);
        list.ensureIndexIsVisible(i);
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private void refresh() {
        String q = norm(field.getText());
        model.clear();
        for (GameCharacter c : CharacterData.ALL) {
            if (alreadyGuessed.contains(c.name())) continue;
            if (q.isEmpty() || norm(c.name()).contains(q)) model.addElement(c);
        }
        if (!model.isEmpty()) list.setSelectedIndex(0);
    }

    private void submit() {
        if (!field.isEnabled()) return;
        GameCharacter c = list.getSelectedValue();
        if (c == null) return;
        alreadyGuessed.add(c.name());
        field.setText("");
        refresh();
        field.requestFocusInWindow();
        onGuess.accept(c);
    }

    public void reset() {
        alreadyGuessed.clear();
        field.setText("");
        refresh();
        setActive(true);
    }

    public void setActive(boolean active) {
        field.setEnabled(active);
        button.setEnabled(active);
        list.setEnabled(active);
        if (active) field.requestFocusInWindow();
    }
}