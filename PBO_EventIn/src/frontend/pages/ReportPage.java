package frontend.pages;

import backend.ReportDAO;
import frontend.Async;
import frontend.Ui;
import java.awt.GridLayout;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.DashboardStats;
import model.ReportRow;

public class ReportPage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final DefaultTableModel model = Ui.readOnlyModel(
            "Peserta", "Email", "Status Bayar", "Kehadiran", "Sertifikat");
    private List<ReportRow> rows;

    public ReportPage(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(tableCard);
        Ui.styleButton(btnExport);

        kpiHolder.setLayout(new GridLayout(1, 4, 16, 0));
        tableReport.setModel(model);
        Ui.styleTable(tableReport, new int[]{180, 240, 130, 120, 140});
        tableReport.getColumnModel().getColumn(2).setCellRenderer(Ui.statusRenderer());
        tableReport.getColumnModel().getColumn(3).setCellRenderer(Ui.statusRenderer());

        btnExport.addActionListener(e -> exportCsv());
    }

    private void exportCsv() {
        if (rows == null || rows.isEmpty()) {
            Ui.info(this, "Belum ada data untuk diekspor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan sebagai CSV");
        chooser.setSelectedFile(new File("laporan-eventin.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getAbsolutePath() + ".csv");
        }
        try (PrintWriter pw = new PrintWriter(target, StandardCharsets.UTF_8)) {
            pw.println("Peserta;Email;Status Bayar;Kehadiran;Sertifikat");
            for (ReportRow r : rows) {
                pw.println(csv(r.getNama()) + ";" + csv(r.getEmail()) + ";" + csv(r.getStatusBayar())
                        + ";" + csv(r.getHadirTampil()) + ";" + csv(r.getStatusSertifikat()));
            }
            Ui.success(this, "Laporan tersimpan di:\n" + target.getAbsolutePath());
        } catch (Exception ex) {
            Ui.error(this, "Gagal mengekspor CSV: " + ex.getMessage());
        }
    }

    private String csv(String value) {
        String v = value == null ? "" : value.replace(";", ",").replace("\n", " ");
        return "\"" + v + "\"";
    }

    @Override
    public void refreshData() {
        int id = admin.getIdAdminUkm();
        infoLabel.setText("Memuat...");
        Async.run(() -> {
            DashboardStats stats = new ReportDAO().dashboard(id);
            List<ReportRow> list = new ReportDAO().rows(id);
            return new Object[]{stats, list};
        }, result -> {
            DashboardStats stats = (DashboardStats) result[0];
            @SuppressWarnings("unchecked")
            List<ReportRow> list = (List<ReportRow>) result[1];
            rows = list;

            int pendaftar = list.size();
            int hadir = 0;
            for (ReportRow r : list) {
                if (r.isHadir()) {
                    hadir++;
                }
            }
            double rate = pendaftar == 0 ? 0 : (hadir * 100.0 / pendaftar);

            kpiHolder.removeAll();
            kpiHolder.add(Ui.kpiCard("Total Pendaftar", Ui.number(pendaftar),
                    "Tiket pada semua event Anda"));
            kpiHolder.add(Ui.kpiCard("Total Hadir", Ui.number(hadir),
                    "Peserta yang sudah check-in"));
            kpiHolder.add(Ui.kpiCard("Pendapatan", stats.getPendapatanTampil(),
                    "Dari tiket berstatus Lunas"));
            kpiHolder.add(Ui.kpiCard("Tingkat Kehadiran", String.format("%.1f%%", rate),
                    "Hadir dibanding total pendaftar"));
            kpiHolder.revalidate();
            kpiHolder.repaint();

            model.setRowCount(0);
            for (ReportRow r : list) {
                model.addRow(new Object[]{r.getNama(), r.getEmail(), r.getStatusBayar(),
                    r.getHadirTampil(), r.getStatusSertifikat()});
            }
            infoLabel.setText(pendaftar + " baris data");
        }, ex -> {
            infoLabel.setText("Gagal memuat");
            Ui.error(this, "Gagal memuat laporan: " + ex.getMessage());
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        btnExport = new javax.swing.JButton();
        kpiHolder = new javax.swing.JPanel();
        tableCard = new javax.swing.JPanel();
        tableHead = new javax.swing.JPanel();
        headTexts = new javax.swing.JPanel();
        reportTitle = new javax.swing.JLabel();
        infoLabel = new javax.swing.JLabel();
        scrollReport = new javax.swing.JScrollPane();
        tableReport = new javax.swing.JTable();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Laporan Event");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Rekap pendaftaran, kehadiran, dan pendapatan seluruh event organisasi Anda.");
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
        btnExport.setText("Ekspor CSV");
        btnExport.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnExport.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnExport.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnExport.setOpaque(true);
        btnExport.setBorderPainted(true);
        btnExport.setFocusPainted(false);
        btnExport.setPreferredSize(new java.awt.Dimension(130, 38));

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createSequentialGroup()
                .addComponent(headerTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnExport)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(headerTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnExport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        kpiHolder.setOpaque(false);
        kpiHolder.setPreferredSize(new java.awt.Dimension(10, 96));
        tableCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        tableCard.setOpaque(true);
        tableHead.setOpaque(false);
        headTexts.setOpaque(false);
        reportTitle.setText("Rekap Peserta");
        reportTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        reportTitle.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));

        javax.swing.GroupLayout headTextsLayout = new javax.swing.GroupLayout(headTexts);
        headTexts.setLayout(headTextsLayout);
        headTextsLayout.setHorizontalGroup(
            headTextsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(reportTitle)
        );
        headTextsLayout.setVerticalGroup(
            headTextsLayout.createSequentialGroup()
                .addComponent(reportTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        infoLabel.setText("0 baris data");
        infoLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        infoLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout tableHeadLayout = new javax.swing.GroupLayout(tableHead);
        tableHead.setLayout(tableHeadLayout);
        tableHeadLayout.setHorizontalGroup(
            tableHeadLayout.createSequentialGroup()
                .addComponent(headTexts)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(infoLabel)
        );
        tableHeadLayout.setVerticalGroup(
            tableHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(headTexts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(infoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollReport.setPreferredSize(new java.awt.Dimension(10, 380));
        tableReport.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tableReport.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tableReport.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollReport.setViewportView(tableReport);

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(tableHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(scrollReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createSequentialGroup()
                .addComponent(tableHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(scrollReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addGap(16, 16, 16)
                .addComponent(kpiHolder, javax.swing.GroupLayout.DEFAULT_SIZE, 96, 96)
                .addGap(16, 16, 16)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JButton btnExport;
    private javax.swing.JPanel kpiHolder;
    private javax.swing.JPanel tableCard;
    private javax.swing.JPanel tableHead;
    private javax.swing.JPanel headTexts;
    private javax.swing.JLabel reportTitle;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JScrollPane scrollReport;
    private javax.swing.JTable tableReport;
    // End of variables declaration//GEN-END:variables
}