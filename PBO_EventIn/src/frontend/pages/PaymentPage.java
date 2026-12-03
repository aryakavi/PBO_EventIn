package frontend.pages;

import backend.PaymentDAO;
import frontend.Async;
import frontend.Ui;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Admin;
import model.PaymentItem;

public class PaymentPage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final DefaultTableModel model = Ui.readOnlyModel(
            "ID Tiket", "Peserta", "Event", "Jumlah", "Status");
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final List<PaymentItem> items = new ArrayList<>();

    public PaymentPage(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(toolbarCard);
        Ui.styleCard(tableCard);
        Ui.styleButton(btnPeriksa);
        Ui.styleField(searchField);

        tablePayments.setModel(model);
        tablePayments.setRowSorter(sorter);
        Ui.styleTable(tablePayments, new int[]{90, 200, 300, 130, 120});
        tablePayments.getColumnModel().getColumn(4).setCellRenderer(Ui.statusRenderer());
        tablePayments.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablePayments.getSelectedRow() >= 0) {
                    openDetail();
                }
            }
        });

        btnPeriksa.addActionListener(e -> openDetail());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        statusFilter.addActionListener(e -> applyFilter());
    }

    private void applyFilter() {
        String keyword = searchField.getText().trim().toLowerCase();
        String status = statusFilter.getSelectedItem() == null ? "Semua Status"
                : statusFilter.getSelectedItem().toString();
        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();
        if (!keyword.isEmpty()) {
            filters.add(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    return entry.getStringValue(1).toLowerCase().contains(keyword)
                            || entry.getStringValue(2).toLowerCase().contains(keyword)
                            || entry.getStringValue(0).contains(keyword);
                }
            });
        }
        if (!"Semua Status".equals(status)) {
            filters.add(RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(status) + "$", 4));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private PaymentItem selectedItem() {
        int viewRow = tablePayments.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = tablePayments.convertRowIndexToModel(viewRow);
        return modelRow >= 0 && modelRow < items.size() ? items.get(modelRow) : null;
    }

    private void openDetail() {
        PaymentItem item = selectedItem();
        if (item == null) {
            Ui.info(this, "Pilih satu transaksi terlebih dahulu.");
            return;
        }
        new PaymentDialog((Window) this.getTopLevelAncestor(), admin, item, this::refreshData).setVisible(true);
    }

    @Override
    public void refreshData() {
        int id = admin.getIdAdminUkm();
        infoLabel.setText("Memuat...");
        Async.run(() -> new PaymentDAO().listByAdmin(id), (List<PaymentItem> list) -> {
            items.clear();
            items.addAll(list);
            model.setRowCount(0);
            for (PaymentItem p : list) {
                model.addRow(new Object[]{"#" + p.getIdTiket(), p.getNamaPeserta(), p.getNamaEvent(),
                    p.getNominalTampil(), p.getStatusBayar()});
            }
            infoLabel.setText(list.size() + " transaksi");
            applyFilter();
        }, ex -> {
            infoLabel.setText("Gagal memuat");
            Ui.error(this, "Gagal memuat pembayaran: " + ex.getMessage());
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        headerTexts = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        toolbarCard = new javax.swing.JPanel();
        toolbarRow = new javax.swing.JPanel();
        searchCaption = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        statusFilter = new javax.swing.JComboBox<String>();
        infoLabel = new javax.swing.JLabel();
        tableCard = new javax.swing.JPanel();
        scrollPayments = new javax.swing.JScrollPane();
        tablePayments = new javax.swing.JTable();
        footerPanel = new javax.swing.JPanel();
        btnPeriksa = new javax.swing.JButton();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Verifikasi Pembayaran");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Periksa bukti pembayaran peserta dan ubah status tiket event Anda.");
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
        toolbarCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        toolbarCard.setOpaque(true);
        toolbarCard.setPreferredSize(new java.awt.Dimension(10, 68));
        toolbarRow.setOpaque(false);
        searchCaption.setText("Cari");
        searchCaption.setFont(new java.awt.Font("Segoe UI", 0, 12));
        searchCaption.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        searchField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        searchField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        searchField.setPreferredSize(new java.awt.Dimension(240, 34));
        statusFilter.setFont(new java.awt.Font("Segoe UI", 0, 13));
        statusFilter.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        statusFilter.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        statusFilter.setPreferredSize(new java.awt.Dimension(160, 34));
        statusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Menunggu", "Lunas", "Ditolak", "Belum Bayar", "Batal" }));
        infoLabel.setText("0 transaksi");
        infoLabel.setFont(new java.awt.Font("Segoe UI", 0, 11));
        infoLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        infoLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout toolbarRowLayout = new javax.swing.GroupLayout(toolbarRow);
        toolbarRow.setLayout(toolbarRowLayout);
        toolbarRowLayout.setHorizontalGroup(
            toolbarRowLayout.createSequentialGroup()
                .addComponent(searchCaption)
                .addGap(8, 8, 8)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 240, 240)
                .addGap(8, 8, 8)
                .addComponent(statusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 160, 160)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(infoLabel)
        );
        toolbarRowLayout.setVerticalGroup(
            toolbarRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(searchCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(searchField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(statusFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(infoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout toolbarCardLayout = new javax.swing.GroupLayout(toolbarCard);
        toolbarCard.setLayout(toolbarCardLayout);
        toolbarCardLayout.setHorizontalGroup(
            toolbarCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(toolbarRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        toolbarCardLayout.setVerticalGroup(
            toolbarCardLayout.createSequentialGroup()
                .addComponent(toolbarRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        tableCard.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        tableCard.setOpaque(true);
        scrollPayments.setPreferredSize(new java.awt.Dimension(10, 360));
        tablePayments.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tablePayments.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tablePayments.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollPayments.setViewportView(tablePayments);
        footerPanel.setOpaque(false);
        btnPeriksa.setText("Periksa Transaksi");
        btnPeriksa.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPeriksa.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnPeriksa.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnPeriksa.setOpaque(true);
        btnPeriksa.setBorderPainted(true);
        btnPeriksa.setFocusPainted(false);
        btnPeriksa.setPreferredSize(new java.awt.Dimension(170, 38));

        javax.swing.GroupLayout footerPanelLayout = new javax.swing.GroupLayout(footerPanel);
        footerPanel.setLayout(footerPanelLayout);
        footerPanelLayout.setHorizontalGroup(
            footerPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnPeriksa)
        );
        footerPanelLayout.setVerticalGroup(
            footerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnPeriksa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(scrollPayments, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createSequentialGroup()
                .addComponent(scrollPayments, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(toolbarCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(toolbarCard, javax.swing.GroupLayout.DEFAULT_SIZE, 68, 68)
                .addGap(14, 14, 14)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerTexts;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel toolbarCard;
    private javax.swing.JPanel toolbarRow;
    private javax.swing.JLabel searchCaption;
    private javax.swing.JTextField searchField;
    private javax.swing.JComboBox<String> statusFilter;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JPanel tableCard;
    private javax.swing.JScrollPane scrollPayments;
    private javax.swing.JTable tablePayments;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JButton btnPeriksa;
    // End of variables declaration//GEN-END:variables
}