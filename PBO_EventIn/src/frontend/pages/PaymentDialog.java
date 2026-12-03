package frontend.pages;

import backend.PaymentDAO;
import frontend.Async;
import frontend.Theme;
import frontend.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Admin;
import model.PaymentItem;

public class PaymentDialog extends javax.swing.JDialog {

    private final Admin admin;
    private final PaymentItem item;
    private final Runnable onChanged;

    public PaymentDialog(Window owner, Admin admin, PaymentItem item, Runnable onChanged) {
        super(owner, "Periksa Transaksi", ModalityType.APPLICATION_MODAL);
        this.admin = admin;
        this.item = item;
        this.onChanged = onChanged;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.WHITE);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        setSize(640, 660);
        setMinimumSize(new Dimension(600, 620));
        setLocationRelativeTo(getOwner());

        Ui.styleButton(btnTolak);
        Ui.styleButton(btnMenunggu);
        Ui.styleButton(btnVerifikasi);
        Ui.styleButton(btnClose);

        warningPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        buttonsRow.setLayout(new GridLayout(1, 3, 8, 0));

        infoHolder.setOpaque(false);
        infoHolder.setLayout(new BoxLayout(infoHolder, BoxLayout.Y_AXIS));
        infoHolder.add(infoRow("ID Tiket", "#" + item.getIdTiket()));
        infoHolder.add(infoRow("Peserta", item.getNamaPeserta() + " (" + item.getEmail() + ")"));
        infoHolder.add(infoRow("Event", item.getNamaEvent()));
        infoHolder.add(infoRow("Jumlah", item.getNominalTampil()));
        infoHolder.add(infoRow("Metode", item.getMetode()));
        infoHolder.add(infoRow("Waktu unggah", item.getWaktuTampil()));
        infoHolder.add(infoRow("Bukti pembayaran", item.getBukti()));

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(LEFT_ALIGNMENT);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JLabel label = Ui.label("Status saat ini", Theme.regular(11), Theme.MUTED);
        label.setPreferredSize(new Dimension(150, 30));
        statusRow.add(label);
        statusRow.add(Ui.badge(item.getStatusBayar(),
                Theme.statusBg(item.getStatusBayar()), Theme.statusFg(item.getStatusBayar())));
        infoHolder.add(javax.swing.Box.createVerticalStrut(6));
        infoHolder.add(statusRow);

        btnVerifikasi.addActionListener(e -> update("Lunas"));
        btnTolak.addActionListener(e -> update("Ditolak"));
        btnMenunggu.addActionListener(e -> update("Menunggu"));
        btnClose.addActionListener(e -> dispose());
    }

    private JPanel infoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        JLabel l = Ui.label(label, Theme.regular(11), Theme.MUTED);
        l.setPreferredSize(new Dimension(150, 30));
        row.add(l, BorderLayout.WEST);
        JLabel v = Ui.label("<html>" + escape(value) + "</html>", Theme.bold(12), Theme.TEXT);
        row.add(v, BorderLayout.CENTER);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        return row;
    }

    private String escape(String value) {
        return value == null ? "-" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void update(String status) {
        if (!Ui.confirm(this, "Ubah status pembayaran tiket #" + item.getIdTiket() + " menjadi \"" + status + "\"?")) {
            return;
        }
        setBusy(true);
        Async.run(() -> {
            new PaymentDAO().updateStatus(item.getIdTiket(), status, admin.getIdAdminUkm());
            return true;
        }, ok -> {
            setBusy(false);
            Ui.success(this, "Status pembayaran berhasil diubah menjadi " + status + ".");
            if (onChanged != null) {
                onChanged.run();
            }
            dispose();
        }, ex -> {
            setBusy(false);
            Ui.error(this, "Gagal mengubah status: " + ex.getMessage());
        });
    }

    private void setBusy(boolean busy) {
        btnVerifikasi.setEnabled(!busy);
        btnTolak.setEnabled(!busy);
        btnMenunggu.setEnabled(!busy);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        infoHolder = new javax.swing.JPanel();
        warningPanel = new javax.swing.JPanel();
        warningLabel = new javax.swing.JLabel();
        footerPanel = new javax.swing.JPanel();
        buttonsRow = new javax.swing.JPanel();
        btnTolak = new javax.swing.JButton();
        btnMenunggu = new javax.swing.JButton();
        btnVerifikasi = new javax.swing.JButton();
        closeRow = new javax.swing.JPanel();
        btnClose = new javax.swing.JButton();

        headerPanel.setOpaque(false);
        titleLabel.setText("Periksa Transaksi");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 21));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Verifikasi bukti pembayaran peserta. Perubahan status langsung tersimpan.");
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        subtitleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createSequentialGroup()
                .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(subtitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        infoHolder.setOpaque(false);
        warningPanel.setBackground(new java.awt.Color(0xFE, 0xF3, 0xC7));
        warningPanel.setOpaque(true);
        warningLabel.setText("<html><b>Catatan:</b> pembayaran diverifikasi manual oleh admin. Pastikan nominal dan bukti transfer sesuai sebelum menekan tombol verifikasi.</html>");
        warningLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        warningLabel.setForeground(new java.awt.Color(0x92, 0x40, 0x0E));

        javax.swing.GroupLayout warningPanelLayout = new javax.swing.GroupLayout(warningPanel);
        warningPanel.setLayout(warningPanelLayout);
        warningPanelLayout.setHorizontalGroup(
            warningPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(warningLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        warningPanelLayout.setVerticalGroup(
            warningPanelLayout.createSequentialGroup()
                .addComponent(warningLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        footerPanel.setOpaque(false);
        buttonsRow.setOpaque(false);
        btnTolak.setText("Tolak / Gagal");
        btnTolak.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnTolak.setBackground(new java.awt.Color(0xFE, 0xE2, 0xE2));
        btnTolak.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        btnTolak.setOpaque(true);
        btnTolak.setBorderPainted(true);
        btnTolak.setFocusPainted(false);
        btnTolak.setPreferredSize(new java.awt.Dimension(10, 38));
        btnMenunggu.setText("Kembalikan ke Menunggu");
        btnMenunggu.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnMenunggu.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnMenunggu.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnMenunggu.setOpaque(true);
        btnMenunggu.setBorderPainted(true);
        btnMenunggu.setFocusPainted(false);
        btnMenunggu.setPreferredSize(new java.awt.Dimension(10, 38));
        btnVerifikasi.setText("Verifikasi / Lunas");
        btnVerifikasi.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnVerifikasi.setBackground(new java.awt.Color(0xDC, 0xFC, 0xE7));
        btnVerifikasi.setForeground(new java.awt.Color(0x16, 0x65, 0x34));
        btnVerifikasi.setOpaque(true);
        btnVerifikasi.setBorderPainted(true);
        btnVerifikasi.setFocusPainted(false);
        btnVerifikasi.setPreferredSize(new java.awt.Dimension(10, 38));

        javax.swing.GroupLayout buttonsRowLayout = new javax.swing.GroupLayout(buttonsRow);
        buttonsRow.setLayout(buttonsRowLayout);
        buttonsRowLayout.setHorizontalGroup(
            buttonsRowLayout.createSequentialGroup()
                .addComponent(btnTolak, 0, 0, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnMenunggu, 0, 0, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnVerifikasi, 0, 0, Short.MAX_VALUE)
        );
        buttonsRowLayout.setVerticalGroup(
            buttonsRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(btnTolak, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnMenunggu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVerifikasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        closeRow.setOpaque(false);
        btnClose.setText("Tutup");
        btnClose.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnClose.setBackground(new java.awt.Color(0xF1, 0xF5, 0xF9));
        btnClose.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnClose.setOpaque(true);
        btnClose.setBorderPainted(true);
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new java.awt.Dimension(84, 34));

        javax.swing.GroupLayout closeRowLayout = new javax.swing.GroupLayout(closeRow);
        closeRow.setLayout(closeRowLayout);
        closeRowLayout.setHorizontalGroup(
            closeRowLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnClose)
        );
        closeRowLayout.setVerticalGroup(
            closeRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnClose, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout footerPanelLayout = new javax.swing.GroupLayout(footerPanel);
        footerPanel.setLayout(footerPanelLayout);
        footerPanelLayout.setHorizontalGroup(
            footerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(buttonsRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(closeRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        footerPanelLayout.setVerticalGroup(
            footerPanelLayout.createSequentialGroup()
                .addComponent(buttonsRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(closeRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(infoHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(warningPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(infoHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(warningPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel infoHolder;
    private javax.swing.JPanel warningPanel;
    private javax.swing.JLabel warningLabel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JPanel buttonsRow;
    private javax.swing.JButton btnTolak;
    private javax.swing.JButton btnMenunggu;
    private javax.swing.JButton btnVerifikasi;
    private javax.swing.JPanel closeRow;
    private javax.swing.JButton btnClose;
    // End of variables declaration//GEN-END:variables
}