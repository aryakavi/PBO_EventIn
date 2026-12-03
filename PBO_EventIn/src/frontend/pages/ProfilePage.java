package frontend.pages;

import backend.AuthDAO;
import backend.ProfileDAO;
import backend.Session;
import frontend.Async;
import frontend.MainFrame;
import frontend.Theme;
import frontend.Ui;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import model.Admin;
import model.Ukm;

public class ProfilePage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final MainFrame mainFrame;

    public ProfilePage(Admin admin, MainFrame mainFrame) {
        this.admin = admin;
        this.mainFrame = mainFrame;
        initComponents();
        applyTheme();
        fill(admin);
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(identityCard);
        Ui.styleCard(formCard);
        Ui.styleButton(btnReset);
        Ui.styleButton(btnSimpan);
        Ui.styleField(namaField);
        Ui.styleField(nimField);
        Ui.styleField(hpField);
        Ui.styleField(emailField);

        infoCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        twoFields.setLayout(new GridLayout(1, 2, 14, 0));

        scrollForm.setBorder(null);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);

        identityName.setText(admin.getNama());
        identityRole.setText(admin.getSingkatanUkm() + " \u00b7 ADMIN");
        idLabel.setText("ID Pengguna #" + admin.getIdPengguna());

        btnReset.addActionListener(e -> fill(admin));
        btnSimpan.addActionListener(e -> save());
    }

    private void fill(Admin a) {
        namaField.setText(a.getNama());
        nimField.setText(a.getNim());
        emailField.setText(a.getEmail());
        hpField.setText(a.getNoHp());
    }

    private void save() {
        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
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

        errorLabel.setText(" ");
        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");
        int idUkm = ((Ukm) selected).getId();
        String nim = nimField.getText().trim();
        String hp = hpField.getText().trim();

        Async.run(() -> new ProfileDAO().update(admin, nama, nim, email, hp, idUkm), updated -> {
            btnSimpan.setEnabled(true);
            btnSimpan.setText("Simpan Perubahan");
            if (updated == null) {
                errorLabel.setText("Gagal memuat ulang data admin.");
                return;
            }
            Session.setAdmin(updated);
            copy(updated);
            identityName.setText(updated.getNama());
            identityRole.setText(updated.getSingkatanUkm() + " \u00b7 ADMIN");
            if (mainFrame != null) {
                mainFrame.updateAdminHeader(updated);
            }
            Ui.success(this, "Profil berhasil diperbarui.");
        }, ex -> {
            btnSimpan.setEnabled(true);
            btnSimpan.setText("Simpan Perubahan");
            errorLabel.setText(ex.getMessage());
        });
    }

    private void copy(Admin updated) {
        admin.setNama(updated.getNama());
        admin.setEmail(updated.getEmail());
        admin.setNim(updated.getNim());
        admin.setNoHp(updated.getNoHp());
        admin.setIdUkm(updated.getIdUkm());
        admin.setNamaUkm(updated.getNamaUkm());
        admin.setSingkatanUkm(updated.getSingkatanUkm());
    }

    @Override
    public void refreshData() {
        Async.run(() -> new AuthDAO().listUkm(), (List<Ukm> list) -> {
            ukmCombo.removeAllItems();
            for (Ukm u : list) {
                ukmCombo.addItem(u);
            }
            for (int i = 0; i < ukmCombo.getItemCount(); i++) {
                if (ukmCombo.getItemAt(i).getId() == admin.getIdUkm()) {
                    ukmCombo.setSelectedIndex(i);
                    break;
                }
            }
        }, ex -> errorLabel.setText("Gagal memuat UKM: " + ex.getMessage()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        identityCard = new javax.swing.JPanel();
        identityTexts = new javax.swing.JPanel();
        identityName = new javax.swing.JLabel();
        identityRole = new javax.swing.JLabel();
        badgePanel = new javax.swing.JPanel();
        adminBadge = new javax.swing.JLabel();
        idLabel = new javax.swing.JLabel();
        formCard = new javax.swing.JPanel();
        formHead = new javax.swing.JPanel();
        formTitle = new javax.swing.JLabel();
        formHint = new javax.swing.JLabel();
        scrollForm = new javax.swing.JScrollPane();
        formInner = new javax.swing.JPanel();
        namaCaption = new javax.swing.JLabel();
        namaField = new javax.swing.JTextField();
        twoFields = new javax.swing.JPanel();
        nimBox = new javax.swing.JPanel();
        nimCaption = new javax.swing.JLabel();
        nimField = new javax.swing.JTextField();
        hpBox = new javax.swing.JPanel();
        hpCaption = new javax.swing.JLabel();
        hpField = new javax.swing.JTextField();
        emailCaption = new javax.swing.JLabel();
        emailField = new javax.swing.JTextField();
        ukmCaption = new javax.swing.JLabel();
        ukmCombo = new javax.swing.JComboBox<Ukm>();
        errorLabel = new javax.swing.JLabel();
        actionsPanel = new javax.swing.JPanel();
        btnReset = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        infoCard = new javax.swing.JPanel();
        securityNote = new javax.swing.JLabel();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Pengaturan Profil");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Perbarui data akun admin dan organisasi yang Anda kelola.");
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        subtitleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout headerTextsLayout = new javax.swing.GroupLayout(headerTexts);
        headerTexts.setLayout(headerTextsLayout);
        headerTextsLayout.setHorizontalGroup(
            headerTextsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(titleLabel)
                .addComponent(subtitleLabel)
        );
        headerTextsLayout.setVerticalGroup(
            headerTextsLayout.createSequentialGroup()
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerTexts)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        identityCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        identityCard.setOpaque(true);
        identityTexts.setOpaque(false);
        identityName.setText("Admin");
        identityName.setFont(new java.awt.Font("Segoe UI", 1, 18));
        identityName.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        identityRole.setText("UKM");
        identityRole.setFont(new java.awt.Font("Segoe UI", 0, 11));
        identityRole.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        badgePanel.setOpaque(false);
        adminBadge.setText("AKUN ADMIN");
        adminBadge.setFont(new java.awt.Font("Segoe UI", 1, 10));
        adminBadge.setBackground(new java.awt.Color(0xDB, 0xEA, 0xFE));
        adminBadge.setForeground(new java.awt.Color(0x1D, 0x4E, 0xD8));
        adminBadge.setOpaque(true);
        adminBadge.setPreferredSize(new java.awt.Dimension(88, 20));
        adminBadge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout badgePanelLayout = new javax.swing.GroupLayout(badgePanel);
        badgePanel.setLayout(badgePanelLayout);
        badgePanelLayout.setHorizontalGroup(
            badgePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(adminBadge)
        );
        badgePanelLayout.setVerticalGroup(
            badgePanelLayout.createSequentialGroup()
                .addComponent(adminBadge, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout identityTextsLayout = new javax.swing.GroupLayout(identityTexts);
        identityTexts.setLayout(identityTextsLayout);
        identityTextsLayout.setHorizontalGroup(
            identityTextsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(identityName)
                .addComponent(identityRole)
                .addComponent(badgePanel)
        );
        identityTextsLayout.setVerticalGroup(
            identityTextsLayout.createSequentialGroup()
                .addComponent(identityName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(identityRole, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(badgePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        idLabel.setText("ID Pengguna #0");
        idLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        idLabel.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        idLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout identityCardLayout = new javax.swing.GroupLayout(identityCard);
        identityCard.setLayout(identityCardLayout);
        identityCardLayout.setHorizontalGroup(
            identityCardLayout.createSequentialGroup()
                .addComponent(identityTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(idLabel)
        );
        identityCardLayout.setVerticalGroup(
            identityCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(identityTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(idLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        formCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        formCard.setOpaque(true);
        formHead.setOpaque(false);
        formTitle.setText("Data Admin");
        formTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        formTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        formHint.setText("Perubahan langsung tersimpan ke tabel pengguna dan admin_ukm.");
        formHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        formHint.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout formHeadLayout = new javax.swing.GroupLayout(formHead);
        formHead.setLayout(formHeadLayout);
        formHeadLayout.setHorizontalGroup(
            formHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(formTitle)
                .addComponent(formHint)
        );
        formHeadLayout.setVerticalGroup(
            formHeadLayout.createSequentialGroup()
                .addComponent(formTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(formHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollForm.setPreferredSize(new java.awt.Dimension(10, 300));
        formInner.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        formInner.setOpaque(true);
        namaCaption.setText("Nama Lengkap *");
        namaCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        namaCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        namaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        namaField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        namaField.setPreferredSize(new java.awt.Dimension(10, 34));
        twoFields.setOpaque(false);
        nimBox.setOpaque(false);
        nimCaption.setText("NIM / NIP");
        nimCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        nimCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        nimField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        nimField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        nimField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout nimBoxLayout = new javax.swing.GroupLayout(nimBox);
        nimBox.setLayout(nimBoxLayout);
        nimBoxLayout.setHorizontalGroup(
            nimBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(nimCaption)
                .addComponent(nimField)
        );
        nimBoxLayout.setVerticalGroup(
            nimBoxLayout.createSequentialGroup()
                .addComponent(nimCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(nimField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        hpBox.setOpaque(false);
        hpCaption.setText("No. Telepon");
        hpCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        hpCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hpField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        hpField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hpField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout hpBoxLayout = new javax.swing.GroupLayout(hpBox);
        hpBox.setLayout(hpBoxLayout);
        hpBoxLayout.setHorizontalGroup(
            hpBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(hpCaption)
                .addComponent(hpField)
        );
        hpBoxLayout.setVerticalGroup(
            hpBoxLayout.createSequentialGroup()
                .addComponent(hpCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(hpField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout twoFieldsLayout = new javax.swing.GroupLayout(twoFields);
        twoFields.setLayout(twoFieldsLayout);
        twoFieldsLayout.setHorizontalGroup(
            twoFieldsLayout.createSequentialGroup()
                .addComponent(nimBox, 0, 0, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(hpBox, 0, 0, Short.MAX_VALUE)
        );
        twoFieldsLayout.setVerticalGroup(
            twoFieldsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(nimBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(hpBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        emailCaption.setText("Email Admin *");
        emailCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        emailCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        emailField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        emailField.setPreferredSize(new java.awt.Dimension(10, 34));
        ukmCaption.setText("Organisasi (UKM) *");
        ukmCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        ukmCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        ukmCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        ukmCombo.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        ukmCombo.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        ukmCombo.setPreferredSize(new java.awt.Dimension(10, 34));
        errorLabel.setText(" ");
        errorLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        errorLabel.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        actionsPanel.setOpaque(false);
        btnReset.setText("Batalkan Perubahan");
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnReset.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnReset.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnReset.setOpaque(true);
        btnReset.setBorderPainted(true);
        btnReset.setFocusPainted(false);
        btnReset.setPreferredSize(new java.awt.Dimension(170, 38));
        btnSimpan.setText("Simpan Perubahan");
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnSimpan.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnSimpan.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnSimpan.setOpaque(true);
        btnSimpan.setBorderPainted(true);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setPreferredSize(new java.awt.Dimension(160, 38));

        javax.swing.GroupLayout actionsPanelLayout = new javax.swing.GroupLayout(actionsPanel);
        actionsPanel.setLayout(actionsPanelLayout);
        actionsPanelLayout.setHorizontalGroup(
            actionsPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnReset)
                .addGap(8, 8, 8)
                .addComponent(btnSimpan)
        );
        actionsPanelLayout.setVerticalGroup(
            actionsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout formInnerLayout = new javax.swing.GroupLayout(formInner);
        formInner.setLayout(formInnerLayout);
        formInnerLayout.setHorizontalGroup(
            formInnerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(namaCaption)
                .addComponent(namaField)
                .addComponent(twoFields)
                .addComponent(emailCaption)
                .addComponent(emailField)
                .addComponent(ukmCaption)
                .addComponent(ukmCombo)
                .addComponent(errorLabel)
                .addComponent(actionsPanel)
        );
        formInnerLayout.setVerticalGroup(
            formInnerLayout.createSequentialGroup()
                .addComponent(namaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(namaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(twoFields, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(emailCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(emailField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(ukmCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(ukmCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(actionsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollForm.setViewportView(formInner);

        javax.swing.GroupLayout formCardLayout = new javax.swing.GroupLayout(formCard);
        formCard.setLayout(formCardLayout);
        formCardLayout.setHorizontalGroup(
            formCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(formHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(scrollForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        formCardLayout.setVerticalGroup(
            formCardLayout.createSequentialGroup()
                .addComponent(formHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(scrollForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        infoCard.setBackground(new java.awt.Color(0xF1, 0xF5, 0xF9));
        infoCard.setOpaque(true);
        securityNote.setText("<html><b>Catatan keamanan:</b> kata sandi tidak dapat diubah dari halaman ini. Hubungi pengelola database untuk reset kata sandi.</html>");
        securityNote.setFont(new java.awt.Font("Segoe UI", 0, 11));
        securityNote.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout infoCardLayout = new javax.swing.GroupLayout(infoCard);
        infoCard.setLayout(infoCardLayout);
        infoCardLayout.setHorizontalGroup(
            infoCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(securityNote)
        );
        infoCardLayout.setVerticalGroup(
            infoCardLayout.createSequentialGroup()
                .addComponent(securityNote, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(identityCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(formCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(infoCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(identityCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(formCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(infoCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel identityCard;
    private javax.swing.JPanel identityTexts;
    private javax.swing.JLabel identityName;
    private javax.swing.JLabel identityRole;
    private javax.swing.JPanel badgePanel;
    private javax.swing.JLabel adminBadge;
    private javax.swing.JLabel idLabel;
    private javax.swing.JPanel formCard;
    private javax.swing.JPanel formHead;
    private javax.swing.JLabel formTitle;
    private javax.swing.JLabel formHint;
    private javax.swing.JScrollPane scrollForm;
    private javax.swing.JPanel formInner;
    private javax.swing.JLabel namaCaption;
    private javax.swing.JTextField namaField;
    private javax.swing.JPanel twoFields;
    private javax.swing.JPanel nimBox;
    private javax.swing.JLabel nimCaption;
    private javax.swing.JTextField nimField;
    private javax.swing.JPanel hpBox;
    private javax.swing.JLabel hpCaption;
    private javax.swing.JTextField hpField;
    private javax.swing.JLabel emailCaption;
    private javax.swing.JTextField emailField;
    private javax.swing.JLabel ukmCaption;
    private javax.swing.JComboBox<Ukm> ukmCombo;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JPanel actionsPanel;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JPanel infoCard;
    private javax.swing.JLabel securityNote;
    // End of variables declaration//GEN-END:variables
}