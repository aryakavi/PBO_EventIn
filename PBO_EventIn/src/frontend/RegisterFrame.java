package frontend;

import backend.AuthDAO;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import model.Admin;
import model.Ukm;

public class RegisterFrame extends javax.swing.JFrame {

    public RegisterFrame() {
        initComponents();
        applyTheme();
        loadUkm();
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.BG);
        setMinimumSize(new Dimension(600, 640));
        setSize(640, 760);
        setLocationRelativeTo(null);

        registerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        scrollRegister.setBorder(null);
        scrollRegister.getViewport().setBackground(Theme.BG);
        scrollRegister.getVerticalScrollBar().setUnitIncrement(16);

        Ui.styleField(namaField);
        Ui.styleField(nimField);
        Ui.styleField(emailField);
        Ui.styleField(hpField);
        Ui.styleField(passwordField);
        Ui.styleField(confirmField);
        Ui.styleButton(btnSubmit);

        backLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        btnSubmit.addActionListener(e -> doRegister());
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
        btnSubmit.setEnabled(false);
        btnSubmit.setText("Menyimpan...");
        int idUkm = ((Ukm) selected).getId();
        Async.run(() -> new AuthDAO().register(nama, nim, email, hp, idUkm, pass), (Admin admin) -> {
            btnSubmit.setEnabled(true);
            btnSubmit.setText("Daftar Sekarang");
            Ui.success(this, "Registrasi admin berhasil. Silakan login dengan akun baru Anda.");
            new LoginFrame().setVisible(true);
            dispose();
        }, ex -> {
            btnSubmit.setEnabled(true);
            btnSubmit.setText("Daftar Sekarang");
            errorLabel.setText(ex.getMessage());
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollRegister = new javax.swing.JScrollPane();
        registerCard = new javax.swing.JPanel();
        backLabel = new javax.swing.JLabel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        namaBox = new javax.swing.JPanel();
        namaCaption = new javax.swing.JLabel();
        namaField = new javax.swing.JTextField();
        nimBox = new javax.swing.JPanel();
        nimCaption = new javax.swing.JLabel();
        nimField = new javax.swing.JTextField();
        emailBox = new javax.swing.JPanel();
        emailCaption = new javax.swing.JLabel();
        emailField = new javax.swing.JTextField();
        emailHint = new javax.swing.JLabel();
        hpBox = new javax.swing.JPanel();
        hpCaption = new javax.swing.JLabel();
        hpField = new javax.swing.JTextField();
        ukmBox = new javax.swing.JPanel();
        ukmCaption = new javax.swing.JLabel();
        ukmCombo = new javax.swing.JComboBox<Ukm>();
        passBox = new javax.swing.JPanel();
        passCaption = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        passHint = new javax.swing.JLabel();
        confirmBox = new javax.swing.JPanel();
        confirmCaption = new javax.swing.JLabel();
        confirmField = new javax.swing.JPasswordField();
        errorLabel = new javax.swing.JLabel();
        btnSubmit = new javax.swing.JButton();

        scrollRegister.setPreferredSize(new java.awt.Dimension(560, 700));
        registerCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        registerCard.setOpaque(true);
        backLabel.setText("← Kembali ke Login");
        backLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        backLabel.setForeground(new java.awt.Color(0xF9, 0x73, 0x16));
        titleLabel.setText("Daftar sebagai Admin");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Akun admin terhubung ke satu UKM dan mengelola event UKM tersebut.");
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        subtitleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        namaBox.setOpaque(false);
        namaCaption.setText("Nama Lengkap *");
        namaCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        namaCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        namaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        namaField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        namaField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout namaBoxLayout = new javax.swing.GroupLayout(namaBox);
        namaBox.setLayout(namaBoxLayout);
        namaBoxLayout.setHorizontalGroup(
            namaBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(namaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(namaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        namaBoxLayout.setVerticalGroup(
            namaBoxLayout.createSequentialGroup()
                .addComponent(namaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(namaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        nimBox.setOpaque(false);
        nimCaption.setText("Nomor Induk (NIM / NIP / NIK)");
        nimCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        nimCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        nimField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        nimField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        nimField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout nimBoxLayout = new javax.swing.GroupLayout(nimBox);
        nimBox.setLayout(nimBoxLayout);
        nimBoxLayout.setHorizontalGroup(
            nimBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(nimCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(nimField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        nimBoxLayout.setVerticalGroup(
            nimBoxLayout.createSequentialGroup()
                .addComponent(nimCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(nimField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        emailBox.setOpaque(false);
        emailCaption.setText("Email Admin *");
        emailCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        emailCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        emailField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setPreferredSize(new java.awt.Dimension(10, 34));
        emailHint.setText("Gunakan email aktif yang belum terdaftar.");
        emailHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        emailHint.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));

        javax.swing.GroupLayout emailBoxLayout = new javax.swing.GroupLayout(emailBox);
        emailBox.setLayout(emailBoxLayout);
        emailBoxLayout.setHorizontalGroup(
            emailBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(emailCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(emailField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(emailHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        emailBoxLayout.setVerticalGroup(
            emailBoxLayout.createSequentialGroup()
                .addComponent(emailCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(emailField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(emailHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        hpBox.setOpaque(false);
        hpCaption.setText("No. Telepon (WhatsApp)");
        hpCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        hpCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hpField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        hpField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hpField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout hpBoxLayout = new javax.swing.GroupLayout(hpBox);
        hpBox.setLayout(hpBoxLayout);
        hpBoxLayout.setHorizontalGroup(
            hpBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(hpCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(hpField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        hpBoxLayout.setVerticalGroup(
            hpBoxLayout.createSequentialGroup()
                .addComponent(hpCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(hpField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        ukmBox.setOpaque(false);
        ukmCaption.setText("Asal Organisasi (UKM) *");
        ukmCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        ukmCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        ukmCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        ukmCombo.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        ukmCombo.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        ukmCombo.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout ukmBoxLayout = new javax.swing.GroupLayout(ukmBox);
        ukmBox.setLayout(ukmBoxLayout);
        ukmBoxLayout.setHorizontalGroup(
            ukmBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(ukmCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(ukmCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        ukmBoxLayout.setVerticalGroup(
            ukmBoxLayout.createSequentialGroup()
                .addComponent(ukmCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(ukmCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        passBox.setOpaque(false);
        passCaption.setText("Kata Sandi *");
        passCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        passCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        passwordField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        passwordField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        passwordField.setPreferredSize(new java.awt.Dimension(10, 34));
        passHint.setText("Minimal 8 karakter.");
        passHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        passHint.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));

        javax.swing.GroupLayout passBoxLayout = new javax.swing.GroupLayout(passBox);
        passBox.setLayout(passBoxLayout);
        passBoxLayout.setHorizontalGroup(
            passBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(passCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(passwordField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(passHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        passBoxLayout.setVerticalGroup(
            passBoxLayout.createSequentialGroup()
                .addComponent(passCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(passwordField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(passHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        confirmBox.setOpaque(false);
        confirmCaption.setText("Ulangi Kata Sandi *");
        confirmCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        confirmCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        confirmField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        confirmField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        confirmField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout confirmBoxLayout = new javax.swing.GroupLayout(confirmBox);
        confirmBox.setLayout(confirmBoxLayout);
        confirmBoxLayout.setHorizontalGroup(
            confirmBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(confirmCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(confirmField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        confirmBoxLayout.setVerticalGroup(
            confirmBoxLayout.createSequentialGroup()
                .addComponent(confirmCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(confirmField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        errorLabel.setText(" ");
        errorLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        errorLabel.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        btnSubmit.setText("Daftar Sekarang");
        btnSubmit.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnSubmit.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnSubmit.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnSubmit.setOpaque(true);
        btnSubmit.setBorderPainted(true);
        btnSubmit.setFocusPainted(false);

        javax.swing.GroupLayout registerCardLayout = new javax.swing.GroupLayout(registerCard);
        registerCard.setLayout(registerCardLayout);
        registerCardLayout.setHorizontalGroup(
            registerCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(backLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20)
                .addComponent(namaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(nimBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(emailBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(hpBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(ukmBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(passBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(confirmBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(btnSubmit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        registerCardLayout.setVerticalGroup(
            registerCardLayout.createSequentialGroup()
                .addComponent(backLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(namaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(nimBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(emailBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(hpBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(ukmBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(passBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(confirmBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnSubmit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollRegister.setViewportView(registerCard);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(scrollRegister)
                .addGap(0, 0, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(scrollRegister, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane scrollRegister;
    private javax.swing.JPanel registerCard;
    private javax.swing.JLabel backLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel namaBox;
    private javax.swing.JLabel namaCaption;
    private javax.swing.JTextField namaField;
    private javax.swing.JPanel nimBox;
    private javax.swing.JLabel nimCaption;
    private javax.swing.JTextField nimField;
    private javax.swing.JPanel emailBox;
    private javax.swing.JLabel emailCaption;
    private javax.swing.JTextField emailField;
    private javax.swing.JLabel emailHint;
    private javax.swing.JPanel hpBox;
    private javax.swing.JLabel hpCaption;
    private javax.swing.JTextField hpField;
    private javax.swing.JPanel ukmBox;
    private javax.swing.JLabel ukmCaption;
    private javax.swing.JComboBox<Ukm> ukmCombo;
    private javax.swing.JPanel passBox;
    private javax.swing.JLabel passCaption;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel passHint;
    private javax.swing.JPanel confirmBox;
    private javax.swing.JLabel confirmCaption;
    private javax.swing.JPasswordField confirmField;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JButton btnSubmit;
    // End of variables declaration//GEN-END:variables
}