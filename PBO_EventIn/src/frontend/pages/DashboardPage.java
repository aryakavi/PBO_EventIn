package frontend.pages;

import backend.PaymentDAO;
import backend.ReportDAO;
import frontend.Async;
import frontend.Ui;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.DashboardStats;
import model.PaymentItem;

public class DashboardPage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final DefaultTableModel model = Ui.readOnlyModel(
            "Event", "Tanggal Daftar", "Peserta", "Status");

    public DashboardPage(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(tableCard);
        Ui.styleButton(btnCreateEvent);

        titleLabel.setText("Selamat Datang, " + admin.getNama());
        btnCreateEvent.addActionListener(e -> new EventFormDialog(
                getTopLevelAncestor() == null ? null : (java.awt.Window) getTopLevelAncestor(),
                admin, null, this::refreshData).setVisible(true));

        kpiHolder.setLayout(new GridLayout(1, 4, 16, 0));
        tableEvents.setModel(model);
        Ui.styleTable(tableEvents, new int[]{360, 170, 220, 130});
        tableEvents.getColumnModel().getColumn(3).setCellRenderer(Ui.statusRenderer());
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        int id = admin.getIdAdminUkm();
        Async.run(() -> {
            DashboardStats stats = new ReportDAO().dashboard(id);
            List<PaymentItem> recent = new PaymentDAO().listByAdmin(id);
            return new Object[]{stats, recent};
        }, result -> {
            DashboardStats stats = (DashboardStats) result[0];
            @SuppressWarnings("unchecked")
            List<PaymentItem> recent = (List<PaymentItem>) result[1];

            kpiHolder.removeAll();
            kpiHolder.add(Ui.kpiCard("Total Event", String.valueOf(stats.getTotalEvent()),
                    "Event yang Anda kelola"));
            kpiHolder.add(Ui.kpiCard("Total Peserta", Ui.number(stats.getTotalPeserta()),
                    "Seluruh tiket pada event Anda"));
            kpiHolder.add(Ui.kpiCard("Pendapatan Bersih", stats.getPendapatanTampil(),
                    stats.getPembayaranMenunggu() + " pembayaran menunggu"));
            kpiHolder.add(Ui.kpiCard("Event Aktif", String.valueOf(stats.getEventAktif()),
                    "Event yang belum selesai"));
            kpiHolder.revalidate();
            kpiHolder.repaint();

            model.setRowCount(0);
            int limit = Math.min(5, recent.size());
            for (int i = 0; i < limit; i++) {
                PaymentItem p = recent.get(i);
                model.addRow(new Object[]{p.getNamaEvent(), p.getTanggalDaftarTampil(),
                        p.getNamaPeserta(), p.getStatusBayar()});
            }
            updatedLabel.setText("Diperbarui: " + java.time.LocalTime.now().withNano(0));
        }, ex -> {
            model.setRowCount(0);
            model.addRow(new Object[]{"Gagal memuat data: " + ex.getMessage(), "", "", ""});
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        btnCreateEvent = new javax.swing.JButton();
        kpiHolder = new javax.swing.JPanel();
        tableCard = new javax.swing.JPanel();
        tableHead = new javax.swing.JPanel();
        headTexts = new javax.swing.JPanel();
        activityTitle = new javax.swing.JLabel();
        activityHint = new javax.swing.JLabel();
        updatedLabel = new javax.swing.JLabel();
        scrollEvents = new javax.swing.JScrollPane();
        tableEvents = new javax.swing.JTable();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Selamat Datang");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Berikut ikhtisar aktivitas pendaftaran, pendapatan, dan partisipasi event kemahasiswaan Anda.");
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
        btnCreateEvent.setText("+ Buat Event Baru");
        btnCreateEvent.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCreateEvent.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnCreateEvent.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnCreateEvent.setOpaque(true);
        btnCreateEvent.setBorderPainted(true);
        btnCreateEvent.setFocusPainted(false);
        btnCreateEvent.setPreferredSize(new java.awt.Dimension(166, 38));

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createSequentialGroup()
                .addComponent(headerTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCreateEvent)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(headerTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnCreateEvent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        kpiHolder.setOpaque(false);
        kpiHolder.setPreferredSize(new java.awt.Dimension(10, 96));
        tableCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        tableCard.setOpaque(true);
        tableHead.setOpaque(false);
        headTexts.setOpaque(false);
        activityTitle.setText("Aktivitas Pendaftaran Terbaru");
        activityTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        activityTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        activityHint.setText("5 pendaftaran terakhir pada event yang Anda kelola.");
        activityHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        activityHint.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout headTextsLayout = new javax.swing.GroupLayout(headTexts);
        headTexts.setLayout(headTextsLayout);
        headTextsLayout.setHorizontalGroup(
            headTextsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(activityTitle)
                .addComponent(activityHint)
        );
        headTextsLayout.setVerticalGroup(
            headTextsLayout.createSequentialGroup()
                .addComponent(activityTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(activityHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        updatedLabel.setText(" ");
        updatedLabel.setFont(new java.awt.Font("Segoe UI", 0, 10));
        updatedLabel.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        updatedLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout tableHeadLayout = new javax.swing.GroupLayout(tableHead);
        tableHead.setLayout(tableHeadLayout);
        tableHeadLayout.setHorizontalGroup(
            tableHeadLayout.createSequentialGroup()
                .addComponent(headTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(updatedLabel)
        );
        tableHeadLayout.setVerticalGroup(
            tableHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(headTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(updatedLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollEvents.setPreferredSize(new java.awt.Dimension(10, 320));
        tableEvents.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tableEvents.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tableEvents.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollEvents.setViewportView(tableEvents);

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(tableHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(scrollEvents, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createSequentialGroup()
                .addComponent(tableHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(scrollEvents, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(kpiHolder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(kpiHolder, javax.swing.GroupLayout.DEFAULT_SIZE, 96, 96)
                .addGap(18, 18, 18)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JButton btnCreateEvent;
    private javax.swing.JPanel kpiHolder;
    private javax.swing.JPanel tableCard;
    private javax.swing.JPanel tableHead;
    private javax.swing.JPanel headTexts;
    private javax.swing.JLabel activityTitle;
    private javax.swing.JLabel activityHint;
    private javax.swing.JLabel updatedLabel;
    private javax.swing.JScrollPane scrollEvents;
    private javax.swing.JTable tableEvents;
    // End of variables declaration//GEN-END:variables
}