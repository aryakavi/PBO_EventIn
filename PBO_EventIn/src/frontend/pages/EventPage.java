package frontend.pages;

import backend.EventDAO;
import frontend.Async;
import frontend.Ui;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Admin;
import model.EventItem;

public class EventPage extends javax.swing.JPanel implements Refreshable {

    private final Admin admin;
    private final DefaultTableModel model = Ui.readOnlyModel(
            "Nama Event", "Kategori", "Tanggal", "Lokasi", "Peserta", "Status");
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final List<EventItem> events = new ArrayList<>();

    public EventPage(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Ui.stylePage(this);
        Ui.styleCard(toolbarCard);
        Ui.styleCard(tableCard);
        Ui.styleButton(btnCreateEvent);
        Ui.styleButton(btnReset);
        Ui.styleButton(btnDetail);
        Ui.styleButton(btnEdit);
        Ui.styleButton(btnDelete);
        Ui.styleField(searchField);

        tableEvents.setModel(model);
        tableEvents.setRowSorter(sorter);
        Ui.styleTable(tableEvents, new int[]{280, 110, 180, 240, 90, 90});
        tableEvents.getColumnModel().getColumn(5).setCellRenderer(Ui.statusRenderer());
        tableEvents.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tableEvents.getSelectedRow() >= 0) {
                    openDetail();
                }
            }
        });

        btnCreateEvent.addActionListener(e -> new EventFormDialog(
                getTopLevelAncestor() == null ? null : (java.awt.Window) getTopLevelAncestor(),
                admin, null, this::refreshData).setVisible(true));
        btnDetail.addActionListener(e -> openDetail());
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> deleteSelected());
        btnReset.addActionListener(e -> {
            searchField.setText("");
            kategoriFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
        });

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
        kategoriFilter.addActionListener(e -> applyFilter());
        statusFilter.addActionListener(e -> applyFilter());
    }

    private void applyFilter() {
        String keyword = searchField.getText().trim().toLowerCase();
        String kategori = kategoriFilter.getSelectedItem() == null ? "Semua Kategori" : kategoriFilter.getSelectedItem().toString();
        String status = statusFilter.getSelectedItem() == null ? "Semua Status" : statusFilter.getSelectedItem().toString();

        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();
        if (!keyword.isEmpty()) {
            filters.add(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    return entry.getStringValue(0).toLowerCase().contains(keyword)
                            || entry.getStringValue(3).toLowerCase().contains(keyword);
                }
            });
        }
        if (!"Semua Kategori".equals(kategori)) {
            filters.add(RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(kategori) + "$", 1));
        }
        if (!"Semua Status".equals(status)) {
            filters.add(RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(status) + "$", 5));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private EventItem selectedEvent() {
        int viewRow = tableEvents.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = tableEvents.convertRowIndexToModel(viewRow);
        return modelRow >= 0 && modelRow < events.size() ? events.get(modelRow) : null;
    }

    private void openDetail() {
        EventItem e = selectedEvent();
        if (e == null) {
            Ui.info(this, "Pilih satu event terlebih dahulu.");
            return;
        }
        new EventDetailDialog((java.awt.Window) this.getTopLevelAncestor(), admin, e, this::refreshData).setVisible(true);
    }

    private void openEdit() {
        EventItem e = selectedEvent();
        if (e == null) {
            Ui.info(this, "Pilih satu event yang ingin diubah.");
            return;
        }
        new EventFormDialog((java.awt.Window) this.getTopLevelAncestor(), admin, e, this::refreshData).setVisible(true);
    }

    private void deleteSelected() {
        EventItem e = selectedEvent();
        if (e == null) {
            Ui.info(this, "Pilih satu event yang ingin dihapus.");
            return;
        }
        if (!Ui.confirm(this, "Hapus event \"" + e.getNama() + "\"?\n"
                + "Tiket, pembayaran, dan kehadiran terkait ikut terhapus permanen.")) {
            return;
        }
        Async.run(() -> {
            new EventDAO().delete(e.getIdEvent(), admin.getIdAdminUkm());
            return true;
        }, ok -> {
            Ui.success(this, "Event berhasil dihapus.");
            refreshData();
        }, ex -> Ui.error(this, "Gagal menghapus event: " + ex.getMessage()));
    }

    @Override
    public void refreshData() {
        int id = admin.getIdAdminUkm();
        infoLabel.setText("Memuat...");
        Async.run(() -> new EventDAO().listByAdmin(id), (List<EventItem> list) -> {
            events.clear();
            events.addAll(list);
            model.setRowCount(0);
            Set<String> categories = new LinkedHashSet<>();
            categories.add("Semua Kategori");
            for (EventItem e : list) {
                model.addRow(new Object[]{e.getNama(), e.getNamaKategori(), e.getTanggalTampil(),
                    e.getLokasi(), e.getPesertaTampil(), e.getStatus()});
                if (!e.getNamaKategori().isEmpty() && !"-".equals(e.getNamaKategori())) {
                    categories.add(e.getNamaKategori());
                }
            }
            String selected = kategoriFilter.getSelectedItem() == null ? "Semua Kategori"
                    : kategoriFilter.getSelectedItem().toString();
            kategoriFilter.removeAllItems();
            for (String c : categories) {
                kategoriFilter.addItem(c);
            }
            kategoriFilter.setSelectedItem(selected);
            infoLabel.setText(events.size() + " event");
            applyFilter();
        }, ex -> {
            infoLabel.setText("Gagal memuat");
            Ui.error(this, "Gagal memuat event: " + ex.getMessage());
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
        toolbarCard = new javax.swing.JPanel();
        toolbarRow = new javax.swing.JPanel();
        searchCaption = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        kategoriFilter = new javax.swing.JComboBox<String>();
        statusFilter = new javax.swing.JComboBox<String>();
        btnReset = new javax.swing.JButton();
        infoLabel = new javax.swing.JLabel();
        tableCard = new javax.swing.JPanel();
        scrollEvents = new javax.swing.JScrollPane();
        tableEvents = new javax.swing.JTable();
        footerPanel = new javax.swing.JPanel();
        btnDetail = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();

        headerPanel.setOpaque(false);
        headerTexts.setOpaque(false);
        titleLabel.setText("Kelola Event");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Atur publikasi, pantau kuota, dan lihat daftar peserta event organisasi Anda.");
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
        kategoriFilter.setFont(new java.awt.Font("Segoe UI", 0, 13));
        kategoriFilter.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kategoriFilter.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        kategoriFilter.setPreferredSize(new java.awt.Dimension(160, 34));
        statusFilter.setFont(new java.awt.Font("Segoe UI", 0, 13));
        statusFilter.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        statusFilter.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        statusFilter.setPreferredSize(new java.awt.Dimension(140, 34));
        statusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Aktif", "Selesai" }));
        btnReset.setText("Reset");
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnReset.setBackground(new java.awt.Color(0xF1, 0xF5, 0xF9));
        btnReset.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnReset.setOpaque(true);
        btnReset.setBorderPainted(true);
        btnReset.setFocusPainted(false);
        btnReset.setPreferredSize(new java.awt.Dimension(84, 34));
        infoLabel.setText("0 event");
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
                .addComponent(kategoriFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 160, 160)
                .addGap(8, 8, 8)
                .addComponent(statusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 140, 140)
                .addGap(8, 8, 8)
                .addComponent(btnReset)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(infoLabel)
        );
        toolbarRowLayout.setVerticalGroup(
            toolbarRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(searchCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(searchField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(kategoriFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(statusFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        scrollEvents.setPreferredSize(new java.awt.Dimension(10, 360));
        tableEvents.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tableEvents.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        tableEvents.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        scrollEvents.setViewportView(tableEvents);
        footerPanel.setOpaque(false);
        btnDetail.setText("Detail");
        btnDetail.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnDetail.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnDetail.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnDetail.setOpaque(true);
        btnDetail.setBorderPainted(true);
        btnDetail.setFocusPainted(false);
        btnDetail.setPreferredSize(new java.awt.Dimension(84, 34));
        btnEdit.setText("Edit");
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnEdit.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnEdit.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnEdit.setOpaque(true);
        btnEdit.setBorderPainted(true);
        btnEdit.setFocusPainted(false);
        btnEdit.setPreferredSize(new java.awt.Dimension(84, 34));
        btnDelete.setText("Hapus");
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnDelete.setBackground(new java.awt.Color(0xFE, 0xE2, 0xE2));
        btnDelete.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        btnDelete.setOpaque(true);
        btnDelete.setBorderPainted(true);
        btnDelete.setFocusPainted(false);
        btnDelete.setPreferredSize(new java.awt.Dimension(84, 34));

        javax.swing.GroupLayout footerPanelLayout = new javax.swing.GroupLayout(footerPanel);
        footerPanel.setLayout(footerPanelLayout);
        footerPanelLayout.setHorizontalGroup(
            footerPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnDetail)
                .addGap(8, 8, 8)
                .addComponent(btnEdit)
                .addGap(8, 8, 8)
                .addComponent(btnDelete)
        );
        footerPanelLayout.setVerticalGroup(
            footerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnDetail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(scrollEvents, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createSequentialGroup()
                .addComponent(scrollEvents, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
    private javax.swing.JButton btnCreateEvent;
    private javax.swing.JPanel toolbarCard;
    private javax.swing.JPanel toolbarRow;
    private javax.swing.JLabel searchCaption;
    private javax.swing.JTextField searchField;
    private javax.swing.JComboBox<String> kategoriFilter;
    private javax.swing.JComboBox<String> statusFilter;
    private javax.swing.JButton btnReset;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JPanel tableCard;
    private javax.swing.JScrollPane scrollEvents;
    private javax.swing.JTable tableEvents;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnDelete;
    // End of variables declaration//GEN-END:variables
}