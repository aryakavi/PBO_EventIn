package frontend;

import backend.AuthDAO;
import backend.Session;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;

public class LoginFrame extends javax.swing.JFrame {

    public LoginFrame() {
        initComponents();
        applyTheme();
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });
        showPasswordCheck.addActionListener(
                e -> passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : '\u2022'));
        loginButton.addActionListener(e -> doLogin());
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.BG);
        setMinimumSize(new Dimension(520, 640));
        setSize(560, 700);
        setLocationRelativeTo(null);

        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(32, 34, 32, 34)));
        emailField.setBorder(fieldBorder());
        passwordField.setBorder(fieldBorder());
        loginButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static javax.swing.border.Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8));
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        loginCard = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        logoLabel = new javax.swing.JLabel();
        brandTextPanel = new javax.swing.JPanel();
        brandLabel = new javax.swing.JLabel();
        brandSubLabel = new javax.swing.JLabel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        emailCaption = new javax.swing.JLabel();
        emailField = new javax.swing.JTextField();
        passwordCaption = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        showPasswordCheck = new javax.swing.JCheckBox();
        errorLabel = new javax.swing.JLabel();
        loginButton = new javax.swing.JButton();
        registerPanel = new javax.swing.JPanel();
        registerHint = new javax.swing.JLabel();
        registerLink = new javax.swing.JLabel();

        loginCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        loginCard.setOpaque(true);
        loginCard.setPreferredSize(new java.awt.Dimension(420, 470));
        brandPanel.setOpaque(false);
        logoLabel.setText("EI");
        logoLabel.setFont(new java.awt.Font("Segoe UI", 1, 15));
        logoLabel.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        logoLabel.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        logoLabel.setOpaque(true);
        logoLabel.setPreferredSize(new java.awt.Dimension(36, 36));
        logoLabel.setMinimumSize(new java.awt.Dimension(36, 36));
        logoLabel.setMaximumSize(new java.awt.Dimension(36, 36));
        logoLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        brandTextPanel.setOpaque(false);
        brandLabel.setText("EventIn");
        brandLabel.setFont(new java.awt.Font("Segoe UI", 1, 18));
        brandLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        brandSubLabel.setText("Dashboard Penyelenggara");
        brandSubLabel.setFont(new java.awt.Font("Segoe UI", 0, 10));
        brandSubLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout brandTextPanelLayout = new javax.swing.GroupLayout(brandTextPanel);
        brandTextPanel.setLayout(brandTextPanelLayout);
        brandTextPanelLayout.setHorizontalGroup(
            brandTextPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(brandLabel)
                .addComponent(brandSubLabel)
        );
        brandTextPanelLayout.setVerticalGroup(
            brandTextPanelLayout.createSequentialGroup()
                .addComponent(brandLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(brandSubLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout brandPanelLayout = new javax.swing.GroupLayout(brandPanel);
        brandPanel.setLayout(brandPanelLayout);
        brandPanelLayout.setHorizontalGroup(
            brandPanelLayout.createSequentialGroup()
                .addComponent(logoLabel)
                .addGap(10, 10, 10)
                .addComponent(brandTextPanel)
        );
        brandPanelLayout.setVerticalGroup(
            brandPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(logoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(brandTextPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        titleLabel.setText("Masuk ke EventIn");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Kelola event, verifikasi pembayaran, dan check-in tiket.");
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        subtitleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        emailCaption.setText("Email Admin");
        emailCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        emailCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        emailField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setPreferredSize(new java.awt.Dimension(356, 34));
        passwordCaption.setText("Kata Sandi");
        passwordCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        passwordCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        passwordField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        passwordField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        passwordField.setPreferredSize(new java.awt.Dimension(356, 34));
        showPasswordCheck.setText("Lihat kata sandi");
        showPasswordCheck.setFont(new java.awt.Font("Segoe UI", 0, 11));
        showPasswordCheck.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        showPasswordCheck.setOpaque(false);
        errorLabel.setText(" ");
        errorLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        errorLabel.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        loginButton.setText("Masuk Sekarang");
        loginButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        loginButton.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        loginButton.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(true);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new java.awt.Dimension(356, 42));
        registerPanel.setOpaque(false);
        registerHint.setText("Belum memiliki akun admin?");
        registerHint.setFont(new java.awt.Font("Segoe UI", 0, 12));
        registerHint.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        registerLink.setText("Daftar sebagai Admin");
        registerLink.setFont(new java.awt.Font("Segoe UI", 1, 12));
        registerLink.setForeground(new java.awt.Color(0xF9, 0x73, 0x16));

        javax.swing.GroupLayout registerPanelLayout = new javax.swing.GroupLayout(registerPanel);
        registerPanel.setLayout(registerPanelLayout);
        registerPanelLayout.setHorizontalGroup(
            registerPanelLayout.createSequentialGroup()
                .addComponent(registerHint)
                .addGap(4, 4, 4)
                .addComponent(registerLink)
        );
        registerPanelLayout.setVerticalGroup(
            registerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(registerHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(registerLink, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout loginCardLayout = new javax.swing.GroupLayout(loginCard);
        loginCard.setLayout(loginCardLayout);
        loginCardLayout.setHorizontalGroup(
            loginCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(26, 26, 26)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24)
                .addComponent(emailCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(emailField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(passwordCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(passwordField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(showPasswordCheck, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(loginButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(registerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        loginCardLayout.setVerticalGroup(
            loginCardLayout.createSequentialGroup()
                .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(26, 26, 26)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24)
                .addComponent(emailCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(emailField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(passwordCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(passwordField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(showPasswordCheck, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6)
                .addComponent(loginButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(registerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(loginCard)
                .addGap(0, 0, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(loginCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel loginCard;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JPanel brandTextPanel;
    private javax.swing.JLabel brandLabel;
    private javax.swing.JLabel brandSubLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JLabel emailCaption;
    private javax.swing.JTextField emailField;
    private javax.swing.JLabel passwordCaption;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JCheckBox showPasswordCheck;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JButton loginButton;
    private javax.swing.JPanel registerPanel;
    private javax.swing.JLabel registerHint;
    private javax.swing.JLabel registerLink;
    // End of variables declaration//GEN-END:variables
}