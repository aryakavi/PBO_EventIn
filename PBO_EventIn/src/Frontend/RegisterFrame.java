package frontend;

import backend.AuthDAO;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import model.Admin;
import model.Ukm;

public class RegisterFrame extends JFrame {

    private final JTextField namaField = Ui.field();
    private final JTextField nimField = Ui.field();
    private final JTextField emailField = Ui.field();
    private final JTextField hpField = Ui.field();
    private final JComboBox<Ukm> ukmCombo = Ui.comboObjects();
    private final JPasswordField passwordField = Ui.password();
    private final JPasswordField confirmField = Ui.password();
    private final JLabel errorLabel = Ui.label(" ", Theme.regular(12), Theme.DANGER_FG);
    private final JButton submit = Ui.button("Daftar Sekarang");

    public RegisterFrame() {
        setTitle("EventIn - Registrasi Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(600, 640));
        setSize(640, 760);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
        loadUkm();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        JLabel back = Ui.label("← Kembali ke Login", Theme.bold(12), Theme.PRIMARY);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        card.add(back);
        card.add(Box.createVerticalStrut(16));

        card.add(left(Ui.title("Daftar sebagai Admin")));
        card.add(Box.createVerticalStrut(5));
        card.add(left(Ui.subtitle("Akun admin terhubung ke satu UKM dan mengelola event UKM tersebut.")));
        card.add(Box.createVerticalStrut(20));

        card.add(Ui.formField("Nama Lengkap *", namaField, null));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("Nomor Induk (NIM / NIP / NIK)", nimField, null));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("Email Admin *", emailField, "Gunakan email aktif yang belum terdaftar."));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("No. Telepon (WhatsApp)", hpField, null));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("Asal Organisasi (UKM) *", ukmCombo, null));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("Kata Sandi *", passwordField, "Minimal 8 karakter."));
        card.add(Box.createVerticalStrut(12));
        card.add(Ui.formField("Ulangi Kata Sandi *", confirmField, null));

        card.add(Box.createVerticalStrut(10));
        card.add(left(errorLabel));

        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        submit.addActionListener(e -> doRegister());
        card.add(Box.createVerticalStrut(6));
        card.add(submit);

        card.setPreferredSize(new Dimension(520, card.getPreferredSize().height));

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(560, 700));
        root.add(scroll);
        return root;
    }

    private static Component left(Component c) {
        if (c instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return c;
    }

    private void loadUkm() {
        ukmCombo.removeAllItems();
        ukmCombo.addItem(new Ukm(-1, "Memuat data UKM...", ""));
        ukmCombo.setEnabled(false);
        Async.run(() -> new AuthDAO().listUkm(), (List<Ukm> list) -> {
            ukmCombo.removeAllItems();
            for (Ukm u : list) {
                ukmCombo.addItem(u);
            }
            ukmCombo.setEnabled(true);
        }, ex -> {
            ukmCombo.removeAllItems();
            errorLabel.setText("Gagal memuat UKM: " + ex.getMessage());
        });
    }

    private void doRegister() {
        String nama = namaField.getText().trim();
        String nim = nimField.getText().trim();
        String email = emailField.getText().trim();
        String hp = hpField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        Object selected = ukmCombo.getSelectedItem();

        if (nama.isEmpty()) {
            errorLabel.setText("Nama lengkap wajib diisi.");
            return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            errorLabel.setText("Email tidak valid.");
            return;
        }
        if (!(selected instanceof Ukm) || ((Ukm) selected).getId() <= 0) {
            errorLabel.setText("Pilih organisasi (UKM) terlebih dahulu.");
            return;
        }
        if (pass.length() < 8) {
            errorLabel.setText("Kata sandi minimal 8 karakter.");
            return;
        }
        if (!pass.equals(confirm)) {
            errorLabel.setText("Konfirmasi kata sandi tidak sama.");
            return;
        }

        errorLabel.setText(" ");
        submit.setEnabled(false);
        submit.setText("Menyimpan...");
        int idUkm = ((Ukm) selected).getId();
        Async.run(() -> new AuthDAO().register(nama, nim, email, hp, idUkm, pass), (Admin admin) -> {
            submit.setEnabled(true);
            submit.setText("Daftar Sekarang");
            Ui.success(this, "Registrasi admin berhasil. Silakan login dengan akun baru Anda.");
            new LoginFrame().setVisible(true);
            dispose();
        }, ex -> {
            submit.setEnabled(true);
            submit.setText("Daftar Sekarang");
            errorLabel.setText(ex.getMessage());
        });
    }
}