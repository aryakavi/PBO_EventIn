package frontend.pages;

import backend.CheckinDAO;
import frontend.Async;
import frontend.Theme;
import frontend.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.CheckinResult;
import model.CheckinRow;

public class CheckinPage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final DefaultTableModel model = Ui.readOnlyModel(
            "Peserta", "Event", "Kode Tiket", "Waktu Check-in");
    private CheckinResult current;

    public CheckinPage(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(scanCard);
        Ui.styleCard(resultCard);
        Ui.styleCard(historyCard);
        Ui.styleButton(btnCari);
        Ui.styleButton(btnCheckin);
        Ui.styleField(kodeField);

        rowPanel.setLayout(new GridLayout(1, 2, 16, 0));
        resultHolder.setLayout(new BorderLayout());
        resultHolder.setOpaque(false);
        resultHolder.add(emptyResult(), BorderLayout.CENTER);

        tableHistory.setModel(model);
        Ui.styleTable(tableHistory, new int[]{150, 170, 120, 130});

        btnCari.addActionListener(e -> cariTiket());
        btnCheckin.addActionListener(e -> doCheckin());
        kodeField.addActionListener(e -> cariTiket());
    }

    private JComponent emptyResult() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
        JLabel icon = Ui.label("CARI", Theme.bold(11), Theme.MUTED_LIGHT);
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(icon);
        wrap.add(Box.createVerticalStrut(8));
        JLabel text = Ui.label("<html>Belum ada tiket yang dicari.<br>Masukkan kode tiket lalu tekan "
                + "<b>Cari Tiket</b>.</html>", Theme.regular(12), Theme.MUTED);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(text);
        return wrap;
    }

    private void cariTiket() {
        String kode = kodeField.getText().trim();
        if (kode.isEmpty()) {
            Ui.info(this, "Masukkan kode tiket terlebih dahulu.");
            return;
        }
        setBusy(true, "Mencari...");
        Async.run(() -> new CheckinDAO().findByCode(kode, admin.getIdAdminUkm()), result -> {
            setBusy(false, null);
            current = result;
            if (result == null) {
                showResult(null, "Tiket tidak ditemukan",
                        "Kode \"" + kode + "\" tidak terdaftar pada event milik organisasi Anda.");
                return;
            }
            showResult(result, result.getNama(), result.getNamaEvent());
        }, ex -> {
            setBusy(false, null);
            Ui.error(this, "Gagal mencari tiket: " + ex.getMessage());
        });
    }

    private void doCheckin() {
        if (current == null) {
            cariTiket();
            return;
        }
        if (!"Lunas".equalsIgnoreCase(current.getStatusBayar())) {
            Ui.error(this, "Tiket belum lunas (status: " + current.getStatusBayar()
                    + "). Verifikasi pembayaran terlebih dahulu.");
            return;
        }
        if (current.isHadir()) {
            Ui.info(this, "Peserta ini sudah check-in pada " + current.getWaktuTampil() + ".");
            return;
        }
        if (!Ui.confirm(this, "Check-in peserta \"" + current.getNama() + "\" untuk event \""
                + current.getNamaEvent() + "\"?")) {
            return;
        }
        setBusy(true, "Menyimpan...");
        int idTiket = current.getIdTiket();
        Async.run(() -> {
            new CheckinDAO().checkin(idTiket, admin.getIdAdminUkm());
            return true;
        }, ok -> {
            setBusy(false, null);
            Ui.success(this, "Check-in berhasil dicatat.");
            kodeField.setText("");
            current = null;
            resultHolder.removeAll();
            resultHolder.add(emptyResult(), BorderLayout.CENTER);
            resultHolder.revalidate();
            resultHolder.repaint();
            refreshData();
        }, ex -> {
            setBusy(false, null);
            Ui.error(this, "Check-in gagal: " + ex.getMessage());
        });
    }

    private void showResult(CheckinResult r, String title, String subtitle) {
        resultHolder.removeAll();

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JLabel heading = Ui.label("<html><b>" + escape(title) + "</b></html>", Theme.bold(15), Theme.TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(heading);
        box.add(Box.createVerticalStrut(3));
        JLabel sub = Ui.label("<html>" + escape(subtitle) + "</html>", Theme.regular(12), Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(sub);
        box.add(Box.createVerticalStrut(14));

        if (r != null) {
            box.add(detailRow("Peserta", r.getNama()));
            box.add(detailRow("Email", r.getEmail()));
            box.add(detailRow("Event", r.getNamaEvent()));
            box.add(detailRow("Lokasi", r.getLokasi()));
            box.add(detailRow("Kode Tiket", r.getKodeQr()));
            box.add(detailRow("Status Bayar", r.getStatusBayar()));
            box.add(detailRow("Status Hadir", r.isHadir() ? "Sudah check-in " + r.getWaktuTampil() : "Belum check-in"));

            box.add(Box.createVerticalStrut(14));
            JPanel badge = Ui.badgeRow(r.isHadir() ? "SUDAH CHECK-IN" : "SIAP CHECK-IN",
                    r.isHadir() ? Theme.WARN_BG : Theme.SUCCESS_BG,
                    r.isHadir() ? Theme.WARN_FG : Theme.SUCCESS_FG);
            badge.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(badge);
            btnCheckin.setEnabled(!r.isHadir() && "Lunas".equalsIgnoreCase(r.getStatusBayar()));
        } else {
            btnCheckin.setEnabled(false);
        }

        resultHolder.add(box, BorderLayout.NORTH);
        resultHolder.revalidate();
        resultHolder.repaint();
    }

    private JPanel detailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JLabel l = Ui.label(label, Theme.regular(11), Theme.MUTED);
        l.setPreferredSize(new Dimension(110, 26));
        row.add(l, BorderLayout.WEST);
        row.add(Ui.label("<html>" + escape(value == null || value.isEmpty() ? "-" : value) + "</html>",
                Theme.bold(12), Theme.TEXT), BorderLayout.CENTER);
        return row;
    }

    private String escape(String value) {
        return value == null ? "-" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void setBusy(boolean busy, String label) {
        btnCari.setEnabled(!busy);
        btnCheckin.setEnabled(!busy && current != null && !current.isHadir());
        if (label != null) {
            btnCheckin.setText(label);
        } else {
            btnCheckin.setText("Check-in Peserta");
        }
    }

    @Override
    public void refreshData() {
        int id = admin.getIdAdminUkm();
        Async.run(() -> new CheckinDAO().history(id), (List<CheckinRow> list) -> {
            model.setRowCount(0);
            for (CheckinRow r : list) {
                model.addRow(new Object[]{r.getNama(), r.getNamaEvent(), r.getKodeQr(), r.getWaktuTampil()});
            }
            infoLabel.setText(list.size() + " check-in");
        }, ex -> infoLabel.setText("Gagal memuat riwayat"));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        scanCard = new javax.swing.JPanel();
        scanHead = new javax.swing.JPanel();
        scanTitle = new javax.swing.JLabel();
        scanHint = new javax.swing.JLabel();
        inputRow = new javax.swing.JPanel();
        kodeField = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        btnCheckin = new javax.swing.JButton();
        rowPanel = new javax.swing.JPanel();
        resultCard = new javax.swing.JPanel();
        resultTitle = new javax.swing.JLabel();
        resultHolder = new javax.swing.JPanel();
        historyCard = new javax.swing.JPanel();
        historyHead = new javax.swing.JPanel();
        historyTitle = new javax.swing.JLabel();
        infoLabel = new javax.swing.JLabel();
        scrollHistory = new javax.swing.JScrollPane();
        tableHistory = new javax.swing.JTable();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Check-in Tiket");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Masukkan kode tiket peserta secara manual untuk mencatat kehadiran.");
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
        scanCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scanCard.setOpaque(true);
        scanCard.setPreferredSize(new java.awt.Dimension(10, 128));
        scanHead.setOpaque(false);
        scanTitle.setText("Input Kode Tiket");
        scanTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        scanTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        scanHint.setText("Kode tiket tercetak pada e-ticket peserta (contoh: QR-EVENT-001).");
        scanHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        scanHint.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout scanHeadLayout = new javax.swing.GroupLayout(scanHead);
        scanHead.setLayout(scanHeadLayout);
        scanHeadLayout.setHorizontalGroup(
            scanHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(scanTitle)
                .addComponent(scanHint)
        );
        scanHeadLayout.setVerticalGroup(
            scanHeadLayout.createSequentialGroup()
                .addComponent(scanTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(scanHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        inputRow.setOpaque(false);
        kodeField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        kodeField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kodeField.setPreferredSize(new java.awt.Dimension(320, 42));
        btnCari.setText("Cari Tiket");
        btnCari.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCari.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnCari.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnCari.setOpaque(true);
        btnCari.setBorderPainted(true);
        btnCari.setFocusPainted(false);
        btnCari.setPreferredSize(new java.awt.Dimension(120, 40));
        btnCheckin.setText("Check-in Peserta");
        btnCheckin.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCheckin.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnCheckin.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnCheckin.setOpaque(true);
        btnCheckin.setBorderPainted(true);
        btnCheckin.setFocusPainted(false);
        btnCheckin.setPreferredSize(new java.awt.Dimension(160, 40));

        javax.swing.GroupLayout inputRowLayout = new javax.swing.GroupLayout(inputRow);
        inputRow.setLayout(inputRowLayout);
        inputRowLayout.setHorizontalGroup(
            inputRowLayout.createSequentialGroup()
                .addComponent(kodeField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(btnCari)
                .addGap(8, 8, 8)
                .addComponent(btnCheckin)
        );
        inputRowLayout.setVerticalGroup(
            inputRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(kodeField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnCheckin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout scanCardLayout = new javax.swing.GroupLayout(scanCard);
        scanCard.setLayout(scanCardLayout);
        scanCardLayout.setHorizontalGroup(
            scanCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(scanHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(inputRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        scanCardLayout.setVerticalGroup(
            scanCardLayout.createSequentialGroup()
                .addComponent(scanHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(inputRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        rowPanel.setOpaque(false);
        resultCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        resultCard.setOpaque(true);
        resultTitle.setText("Hasil Pencarian");
        resultTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        resultTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        resultHolder.setOpaque(false);

        javax.swing.GroupLayout resultCardLayout = new javax.swing.GroupLayout(resultCard);
        resultCard.setLayout(resultCardLayout);
        resultCardLayout.setHorizontalGroup(
            resultCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(resultTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(resultHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        resultCardLayout.setVerticalGroup(
            resultCardLayout.createSequentialGroup()
                .addComponent(resultTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(resultHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        historyCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        historyCard.setOpaque(true);
        historyHead.setOpaque(false);
        historyTitle.setText("Riwayat Check-in");
        historyTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        historyTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        infoLabel.setText("0 check-in");
        infoLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        infoLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout historyHeadLayout = new javax.swing.GroupLayout(historyHead);
        historyHead.setLayout(historyHeadLayout);
        historyHeadLayout.setHorizontalGroup(
            historyHeadLayout.createSequentialGroup()
                .addComponent(historyTitle)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(infoLabel)
        );
        historyHeadLayout.setVerticalGroup(
            historyHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(historyTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(infoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollHistory.setPreferredSize(new java.awt.Dimension(10, 300));
        tableHistory.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tableHistory.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tableHistory.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollHistory.setViewportView(tableHistory);

        javax.swing.GroupLayout historyCardLayout = new javax.swing.GroupLayout(historyCard);
        historyCard.setLayout(historyCardLayout);
        historyCardLayout.setHorizontalGroup(
            historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(historyHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(scrollHistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        historyCardLayout.setVerticalGroup(
            historyCardLayout.createSequentialGroup()
                .addComponent(historyHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(scrollHistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout rowPanelLayout = new javax.swing.GroupLayout(rowPanel);
        rowPanel.setLayout(rowPanelLayout);
        rowPanelLayout.setHorizontalGroup(
            rowPanelLayout.createSequentialGroup()
                .addComponent(resultCard, 0, 0, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(historyCard, 0, 0, Short.MAX_VALUE)
        );
        rowPanelLayout.setVerticalGroup(
            rowPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(resultCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(historyCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(scanCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(rowPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(scanCard, javax.swing.GroupLayout.DEFAULT_SIZE, 128, 128)
                .addGap(16, 16, 16)
                .addComponent(rowPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel scanCard;
    private javax.swing.JPanel scanHead;
    private javax.swing.JLabel scanTitle;
    private javax.swing.JLabel scanHint;
    private javax.swing.JPanel inputRow;
    private javax.swing.JTextField kodeField;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnCheckin;
    private javax.swing.JPanel rowPanel;
    private javax.swing.JPanel resultCard;
    private javax.swing.JLabel resultTitle;
    private javax.swing.JPanel resultHolder;
    private javax.swing.JPanel historyCard;
    private javax.swing.JPanel historyHead;
    private javax.swing.JLabel historyTitle;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JScrollPane scrollHistory;
    private javax.swing.JTable tableHistory;
    // End of variables declaration//GEN-END:variables
}