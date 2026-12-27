import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class AllCharactersPanel extends JPanel {

    private static final String[] COLUMNS = {"Character", "Gender", "Species", "Age", "Affiliation", "Alignment", "Debut"};

    private record Debut(GameCharacter c) implements Comparable<Debut> {
        @Override
        public int compareTo(Debut o) {
            return Integer.compare(c.debut(), o.c.debut());
        }

        @Override
        public String toString() {
            return c.debutLabel() + "  \u00B7  " + c.debutTitle();
        }
    }

    public AllCharactersPanel() {
        super(new BorderLayout(0, 12));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int col) {
                return col == 6 ? Debut.class : String.class;
            }
        };
        for (GameCharacter c : CharacterData.ALL) {
            model.addRow(new Object[] {
                c.name(), c.gender(), c.species(), c.age(),
                String.join(", ", c.affiliations()), c.alignment(), new Debut(c)
            });
        }

        JTable table = new JTable(model);
        table.setFont(Theme.BODY);
        table.setRowHeight(52);
        table.setBackground(Theme.FIELD);
        table.setForeground(Theme.PAPER);
        table.setGridColor(Theme.LINE);
        table.setSelectionBackground(Theme.LINE);
        table.setSelectionForeground(Theme.GOLD);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer nameRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                GameCharacter c = CharacterData.ALL.stream()
                    .filter(x -> x.name().equals(value)).findFirst().orElse(null);
                l.setFont(Theme.BOLD);
                if (c != null) {
                    l.setIcon(Portraits.icon(c, 42));
                    l.setIconTextGap(10);
                }
                l.setBackground(selected ? Theme.LINE : Theme.FIELD);
                l.setForeground(c == null ? Theme.PAPER : Theme.SPECIES_COLORS.getOrDefault(c.species(), Theme.PAPER));
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return l;
            }
        };
        DefaultTableCellRenderer padded = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return l;
            }
        };
        table.getColumnModel().getColumn(0).setCellRenderer(nameRenderer);
        for (int i = 1; i < COLUMNS.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(padded);
        int[] widths = {230, 80, 130, 90, 240, 100, 240};
        int[] minWidths = {225, 80, 110, 90, 180, 100, 180};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(minWidths[i]);
        }
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint()), col = table.columnAtPoint(e.getPoint());
                String tip = r >= 0 && col >= 0 ? String.valueOf(table.getValueAt(r, col)) : null;
                if (col == 0 && tip != null) {
                    for (GameCharacter c : CharacterData.ALL) {
                        if (c.name().equals(tip) && !Portraits.hasPicture(c)) tip += "  (no picture yet: add " + Portraits.expectedFile(c) + ")";
                    }
                }
                table.setToolTipText(tip);
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.BOLD.deriveFont(12f));
        header.setBackground(Theme.PANEL);
        header.setForeground(Theme.GOLD);
        header.setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JTextField search = new JTextField();
        search.setFont(Theme.BODY.deriveFont(16f));
        search.setBackground(Theme.FIELD);
        search.setForeground(Theme.PAPER);
        search.setCaretColor(Theme.GOLD);
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.LINE, 2),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        JLabel count = Theme.label(CharacterData.ALL.size() + " characters", Theme.BODY, Theme.PAPER_DIM);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String q = search.getText().trim();
                sorter.setRowFilter(q.isEmpty() ? null
                    : RowFilter.regexFilter("(?iu)" + Pattern.quote(q)));
                count.setText(table.getRowCount() + " of " + CharacterData.ALL.size() + " characters");
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(Theme.label("All characters", Theme.HEADING, Theme.PAPER), BorderLayout.WEST);
        titles.add(count, BorderLayout.EAST);
        top.add(titles, BorderLayout.NORTH);
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(Theme.label("Search:", Theme.BOLD, Theme.PAPER_DIM), BorderLayout.WEST);
        searchRow.add(search, BorderLayout.CENTER);
        top.add(searchRow, BorderLayout.CENTER);

        JLabel pictures = Theme.label(" ", Theme.BODY.deriveFont(13f), Theme.PAPER_DIM);
        Runnable updatePictures = () -> pictures.setText("Click a column title to sort.   Pictures: "
            + Portraits.countFound() + " of " + CharacterData.ALL.size() + " found in " + Portraits.FOLDER.getAbsolutePath());
        updatePictures.run();
        JButton reload = Theme.button("Reload pictures", false);
        reload.addActionListener(e -> {
            Portraits.reload();
            updatePictures.run();
            getTopLevelAncestor().repaint();
        });
        JPanel infoRow = new JPanel(new BorderLayout(8, 0));
        infoRow.setOpaque(false);
        infoRow.add(pictures, BorderLayout.CENTER);
        infoRow.add(reload, BorderLayout.EAST);
        top.add(infoRow, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.FIELD);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }
}