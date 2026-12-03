package frontend.pages;

import backend.EventDAO;
import frontend.Async;
import frontend.Theme;
import frontend.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.EventItem;
import model.Participant;

public class EventDetailDialog extends javax.swing.JDialog {

    private final Admin admin;
    private final EventItem event;
    private final Runnable onChanged;

    private final DefaultTableModel model = Ui.readOnlyModel(
            "Nama", "Email", "Kode QR", "Nominal", "Status Bayar", "Check-in");

    public EventDetailDialog(Window owner, Admin admin, EventItem event, Runnable onChanged) {
        super(owner, "Detail Event", ModalityType.APPLICATION_MODAL);
        this.admin = admin;
        this.event = event;
        this.onChanged = onChanged;
        initComponents();
        applyTheme();
        loadParticipants();
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.WHITE);
        setSize(920, 700);
        setMinimumSize(new Dimension(840, 620));
        setLocationRelativeTo(getOwner());

        ((JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createEmptyBorder(22, 24, 20, 24));

        titleLabel.setText(event.getNama());
        tableParticipants.setModel(model);
        Ui.styleTable(tableParticipants, new int[]{170, 210, 110, 100, 110, 90});
        tableParticipants.getColumnModel().getColumn(4).setCellRenderer(Ui.statusRenderer());
        tableParticipants.getColumnModel().getColumn(5).setCellRenderer(Ui.statusRenderer());
        Ui.styleButton(btnEdit);
        Ui.styleButton(btnClose);

        statusHolder.setLayout(new BorderLayout());
        statusHolder.add(Ui.badgeRow(event.getStatus(),
                Theme.statusBg(event.getStatus()), Theme.statusFg(event.getStatus())),
                BorderLayout.EAST);

        infoHolder.setLayout(new GridLayout(2, 3, 14, 12));
        infoHolder.add(infoBox("Kategori", event.getNamaKategori()));
        infoHolder.add(infoBox("Tanggal", event.getTanggalTampil()));
        infoHolder.add(infoBox("Lokasi", event.getLokasi()));
        infoHolder.add(infoBox("Kuota / Harga", event.getPesertaTampil() + " kursi / " + event.getHargaTampil()));
        infoHolder.add(infoBox("Deskripsi", event.getDeskripsi().isEmpty() ? "-" : event.getDeskripsi()));
        infoHolder.add(infoBox("Status Event", event.getStatus()));

        btnEdit.addActionListener(e -> new EventFormDialog(this, admin, event, () -> {
            if (onChanged != null) {
                onChanged.run();
            }
            loadParticipants();
        }).setVisible(true));
        btnClose.addActionListener(e -> dispose());
    }

    private JPanel infoBox(String label, String value) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(Ui.label(label, Theme.regular(10), Theme.MUTED));
        box.add(Box.createVerticalStrut(3));
        JLabel v = Ui.label("<html><body style='width:220px'>" + escape(value) + "</body></html>",
                Theme.bold(12), Theme.TEXT);
        box.add(v);
        return box;
    }

    private String escape(String value) {
        return value == null ? "-" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void loadParticipants() {
        model.setRowCount(0);
        infoLabel.setText("Memuat peserta...");
        Async.run(() -> new EventDAO().participants(event.getIdEvent(), admin.getIdAdminUkm()),
                (List<Participant> list) -> {
                    model.setRowCount(0);
                    for (Participant p : list) {
                        model.addRow(new Object[]{p.getNama(), p.getEmail(), p.getKodeQr(), p.getNominalTampil(),
                            p.getStatusBayar(), p.isHadir() ? "Hadir" : "Belum"});
                    }
                    infoLabel.setText(list.size() + " peserta terdaftar");
                }, ex -> infoLabel.setText("Gagal memuat: " + ex.getMessage()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        statusHolder = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        infoHolder = new javax.swing.JPanel();
        tableHolder = new javax.swing.JPanel();
        tableHeader = new javax.swing.JPanel();
        tableTitle = new javax.swing.JLabel();
        infoLabel = new javax.swing.JLabel();
        scrollParticipants = new javax.swing.JScrollPane();
        tableParticipants = new javax.swing.JTable();
        footerPanel = new javax.swing.JPanel();
        btnClose = new javax.swing.JButton();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Detail Event");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 21));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Informasi event dan daftar peserta terdaftar.");
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        subtitleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout headerTextsLayout = new javax.swing.GroupLayout(headerTexts);
        headerTexts.setLayout(headerTextsLayout);
        headerTextsLayout.setHorizontalGroup(
            headerTextsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        headerTextsLayout.setVerticalGroup(
            headerTextsLayout.createSequentialGroup()
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        statusHolder.setOpaque(false);
        btnEdit.setText("Edit Event");
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnEdit.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnEdit.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnEdit.setOpaque(true);
        btnEdit.setBorderPainted(true);
        btnEdit.setFocusPainted(false);
        btnEdit.setPreferredSize(new java.awt.Dimension(120, 38));

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createSequentialGroup()
                .addComponent(headerTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(statusHolder)
                .addGap(8, 8, 8)
                .addComponent(btnEdit)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(headerTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(statusHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        infoHolder.setOpaque(false);
        infoHolder.setPreferredSize(new java.awt.Dimension(10, 130));
        tableHolder.setOpaque(false);
        tableHeader.setOpaque(false);
        tableTitle.setText("Daftar Peserta");
        tableTitle.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tableTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        infoLabel.setText("Memuat peserta...");
        infoLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        infoLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout tableHeaderLayout = new javax.swing.GroupLayout(tableHeader);
        tableHeader.setLayout(tableHeaderLayout);
        tableHeaderLayout.setHorizontalGroup(
            tableHeaderLayout.createSequentialGroup()
                .addComponent(tableTitle)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(infoLabel)
        );
        tableHeaderLayout.setVerticalGroup(
            tableHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(tableTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(infoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollParticipants.setPreferredSize(new java.awt.Dimension(10, 300));
        tableParticipants.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tableParticipants.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tableParticipants.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollParticipants.setViewportView(tableParticipants);

        javax.swing.GroupLayout tableHolderLayout = new javax.swing.GroupLayout(tableHolder);
        tableHolder.setLayout(tableHolderLayout);
        tableHolderLayout.setHorizontalGroup(
            tableHolderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(tableHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(scrollParticipants, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableHolderLayout.setVerticalGroup(
            tableHolderLayout.createSequentialGroup()
                .addComponent(tableHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(scrollParticipants, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        footerPanel.setOpaque(false);
        btnClose.setText("Tutup");
        btnClose.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnClose.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnClose.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnClose.setOpaque(true);
        btnClose.setBorderPainted(true);
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new java.awt.Dimension(90, 36));

        javax.swing.GroupLayout footerPanelLayout = new javax.swing.GroupLayout(footerPanel);
        footerPanel.setLayout(footerPanelLayout);
        footerPanelLayout.setHorizontalGroup(
            footerPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnClose)
        );
        footerPanelLayout.setVerticalGroup(
            footerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnClose, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(infoHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(tableHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(infoHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(tableHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel statusHolder;
    private javax.swing.JButton btnEdit;
    private javax.swing.JPanel infoHolder;
    private javax.swing.JPanel tableHolder;
    private javax.swing.JPanel tableHeader;
    private javax.swing.JLabel tableTitle;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JScrollPane scrollParticipants;
    private javax.swing.JTable tableParticipants;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JButton btnClose;
    // End of variables declaration//GEN-END:variables
}