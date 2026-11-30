package frontend;

import backend.AuthDAO;
import backend.Session;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {

    private final JTextField emailField = Ui.field();
    private final JPasswordField passwordField = Ui.password();
    private final JLabel errorLabel = Ui.label(" ", Theme.regular(12), Theme.DANGER_FG);
    private final JButton loginButton = Ui.button("Masuk Sekarang");

    public LoginFrame() {
        setTitle("EventIn - Login Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 640));
        setSize(560, 700);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(32, 34, 32, 34)));

        form.add(brandRow());
        form.add(Box.createVerticalStrut(26));
        form.add(left(Ui.title("Masuk ke EventIn")));
        form.add(Box.createVerticalStrut(6));
        form.add(left(Ui.subtitle("Kelola event, verifikasi pembayaran, dan check-in tiket.")));
        form.add(Box.createVerticalStrut(24));

        form.add(Ui.formField("Email Admin", emailField, null));
        form.add(Box.createVerticalStrut(14));
        form.add(Ui.formField("Kata Sandi", passwordField, null));

        JCheckBox show = new JCheckBox("Lihat kata sandi");
        show.setOpaque(false);
        show.setFont(Theme.regular(11));
        show.setForeground(Theme.MUTED);
        show.setFocusPainted(false);
        show.addActionListener(e -> passwordField.setEchoChar(show.isSelected() ? (char) 0 : '\u2022'));
        form.add(Box.createVerticalStrut(8));
        form.add(left(show));

        form.add(Box.createVerticalStrut(6));
        form.add(left(errorLabel));

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(e -> doLogin());
        form.add(Box.createVerticalStrut(6));
        form.add(loginButton);
        form.add(Box.createVerticalStrut(18));

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registerRow.setOpaque(false);
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        registerRow.add(Ui.label("Belum memiliki akun admin?", Theme.regular(12), Theme.MUTED));
        JLabel register = Ui.label("Daftar sebagai Admin", Theme.bold(12), Theme.PRIMARY);
        register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });
        registerRow.add(register);
        form.add(registerRow);

        form.setPreferredSize(new Dimension(420, form.getPreferredSize().height));
        root.add(form);
        return root;
    }

    private JPanel brandRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.add(logo(36));
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(Ui.label("EventIn", Theme.bold(18), Theme.TEXT));
        texts.add(Ui.label("Dashboard Penyelenggara", Theme.regular(10), Theme.MUTED));
        row.add(texts);
        return row;
    }

    static JLabel logo(int size) {
        JLabel logo = new JLabel("EI", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Theme.PRIMARY);
        logo.setForeground(Color.WHITE);
        logo.setFont(Theme.bold(Math.round(size * 0.42f)));
        logo.setPreferredSize(new Dimension(size, size));
        logo.setMinimumSize(new Dimension(size, size));
        logo.setMaximumSize(new Dimension(size, size));
        return logo;
    }

    private static Component left(Component c) {
        if (c instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return c;
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email dan kata sandi wajib diisi.");
            return;
        }
        errorLabel.setText(" ");
        setLoading(true);
        Async.run(() -> new AuthDAO().login(email, password), admin -> {
            setLoading(false);
            if (admin == null) {
                errorLabel.setText("Email atau kata sandi salah, atau akun bukan admin.");
                return;
            }
            if (admin.getIdAdminUkm() <= 0) {
                errorLabel.setText("Akun admin ini belum terhubung ke UKM mana pun.");
                return;
            }
            Session.setAdmin(admin);
            new MainFrame(admin).setVisible(true);
            dispose();
        }, ex -> {
            setLoading(false);
            errorLabel.setText("Gagal terhubung: " + ex.getMessage());
        });
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        loginButton.setText(loading ? "Memproses..." : "Masuk Sekarang");
        emailField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
    }
}