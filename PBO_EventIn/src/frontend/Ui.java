package frontend;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/** Helper UI sederhana: komponen Swing standar dengan warna dan jarak yang konsisten. */
public final class Ui {

    private Ui() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) {
        return label(text, Theme.bold(24), Theme.TEXT);
    }

    public static JLabel subtitle(String text) {
        return label(text, Theme.regular(12), Theme.MUTED);
    }

    public static JLabel hint(String text) {
        return label(text, Theme.regular(11), Theme.MUTED_LIGHT);
    }

    // ---------------------------------------------------------------- tombol

    public static JButton button(String text) {
        return button(text, Theme.PRIMARY, Color.WHITE);
    }

    public static JButton buttonSecondary(String text) {
        return button(text, Theme.WHITE, Theme.TEXT);
    }

    public static JButton buttonDanger(String text) {
        return button(text, Theme.DANGER_BG, Theme.DANGER_FG);
    }

    public static JButton buttonSuccess(String text) {
        return button(text, Theme.SUCCESS_BG, Theme.SUCCESS_FG);
    }

    public static JButton buttonGhost(String text) {
        return button(text, Theme.SOFT, Theme.TEXT);
    }

    private static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.bold(12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.equals(Theme.WHITE) ? Theme.BORDER : bg),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ----------------------------------------------------------------- input

    public static JTextField field() {
        JTextField f = new JTextField();
        sizeField(f);
        return f;
    }

    public static JPasswordField password() {
        JPasswordField f = new JPasswordField();
        sizeField(f);
        return f;
    }

    private static void sizeField(JTextField f) {
        f.setFont(Theme.regular(13));
        f.setForeground(Theme.TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        f.setPreferredSize(new Dimension(240, 34));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
    }

    // ----------------------------------------------------------------- panel

    public static JPanel panel(LayoutManager layout, Color bg, Color border) {
        JPanel p = new JPanel(layout);
        p.setBackground(bg);
        if (border != null) {
            p.setBorder(BorderFactory.createLineBorder(border));
        }
        return p;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Theme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return p;
    }

    public static void styleForm(JPanel p) {
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
    }

    public static void styleCard(JPanel p) {
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
    }

    public static void styleField(javax.swing.text.JTextComponent f) {
        f.setFont(Theme.regular(13));
        f.setForeground(Theme.TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static void styleButton(JButton b) {
        b.setFont(Theme.bold(12));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        Color bg = b.getBackground();
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.equals(Theme.WHITE) ? Theme.BORDER : bg),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JPanel form(String title, String subtitle, JComponent action, JComponent body) {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(title(title));
        texts.add(Box.createVerticalStrut(4));
        texts.add(subtitle(subtitle));
        header.add(texts, BorderLayout.CENTER);
        if (action != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            right.add(action);
            header.add(right, BorderLayout.EAST);
        }
        root.add(header, BorderLayout.NORTH);
        if (body != null) {
            root.add(body, BorderLayout.CENTER);
        }
        return root;
    }

    public static JPanel kpiCard(String title, String value, String note) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        p.add(label(title, Theme.regular(12), Theme.MUTED), BorderLayout.NORTH);
        p.add(label(value, Theme.bold(24), Theme.TEXT), BorderLayout.CENTER);
        p.add(label(note, Theme.regular(11), Theme.MUTED_LIGHT), BorderLayout.SOUTH);
        return p;
    }

    public static JPanel kpiRow(int gap) {
        JPanel row = new JPanel(new GridLayout(1, 4, gap, 0));
        row.setOpaque(false);
        return row;
    }

    public static JPanel formField(String labelText, JComponent field, String hintText) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(label(labelText, Theme.bold(12), Theme.TEXT));
        box.add(Box.createVerticalStrut(5));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(field);
        if (hintText != null && !hintText.isEmpty()) {
            box.add(Box.createVerticalStrut(4));
            box.add(hint(hintText));
        }
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    public static JComboBox<String> combo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        styleCombo(cb);
        cb.setPreferredSize(new Dimension(160, 34));
        return cb;
    }

    public static <T> JComboBox<T> comboObjects() {
        JComboBox<T> cb = new JComboBox<>();
        styleCombo(cb);
        cb.setPreferredSize(new Dimension(240, 34));
        return cb;
    }

    private static void styleCombo(JComboBox<?> cb) {
        cb.setFont(Theme.regular(13));
        cb.setForeground(Theme.TEXT);
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
    }

    // ----------------------------------------------------------------- label

    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(Theme.bold(10));
        l.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        return l;
    }

    public static JPanel badgeRow(String text, Color bg, Color fg) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(badge(text, bg, fg));
        return p;
    }

    public static TableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                String text = value == null ? "" : value.toString();
                l.setOpaque(true);
                l.setBackground(Theme.statusBg(text));
                l.setForeground(Theme.statusFg(text));
                l.setFont(Theme.bold(11));
                l.setHorizontalAlignment(SwingConstants.CENTER);
                return l;
            }
        };
    }

    // ----------------------------------------------------------------- tabel

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void styleTable(JTable table, int[] widths) {
        table.setRowHeight(38);
        table.setFont(Theme.regular(12));
        table.setForeground(Theme.TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(0xF1, 0xF5, 0xF9));
        table.setSelectionForeground(Theme.TEXT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.SOFT);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        if (table.getRowSorter() == null) {
            table.setAutoCreateRowSorter(true);
        }

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.bold(12));
        header.setForeground(Theme.MUTED);
        header.setBackground(Theme.SOFT);
        header.setPreferredSize(new Dimension(10, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.setReorderingAllowed(false);

        if (widths != null) {
            for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }
    }

    public static JScrollPane tableScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.setBackground(Color.WHITE);
        JViewport vp = sp.getViewport();
        vp.setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        return sp;
    }

    // ---------------------------------------------------------------- dialog

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void success(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String number(int value) {
        return String.format("%,d", value).replace(',', '.');
    }
}