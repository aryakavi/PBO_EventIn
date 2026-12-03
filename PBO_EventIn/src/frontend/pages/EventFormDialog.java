package frontend.pages;

import backend.CategoryDAO;
import backend.EventDAO;
import frontend.Async;
import frontend.Theme;
import frontend.Ui;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import model.Admin;
import model.Category;
import model.EventItem;

public class EventFormDialog extends javax.swing.JDialog {

    private final Admin admin;
    private final EventItem existing;
    private final Runnable onSaved;

    public EventFormDialog(Window owner, Admin admin, EventItem existing, Runnable onSaved) {
        super(owner, existing == null ? "Buat Event Baru" : "Edit Event", ModalityType.APPLICATION_MODAL);
        this.admin = admin;
        this.existing = existing;
        this.onSaved = onSaved;
        initComponents();
        applyTheme();
        loadCategories();
        if (existing != null) {
            fillForm(existing);
        } else {
            applyDefaults();
        }
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.WHITE);
        setSize(720, 840);
        setMinimumSize(new Dimension(680, 720));
        setLocationRelativeTo(getOwner());

        titleLabel.setText(existing == null ? "Buat Event Baru" : "Edit Event");
        subtitleLabel.setText(existing == null
                ? "Lengkapi data event yang akan dipublikasikan oleh organisasi Anda."
                : "Ubah data event lalu simpan perubahan.");
        btnSimpan.setText(existing == null ? "Simpan Event" : "Simpan Perubahan");

        headerPanel.setBorder(BorderFactory.createEmptyBorder(22, 24, 14, 24));
        formBody.setBorder(BorderFactory.createEmptyBorder(4, 24, 10, 24));
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 24, 16, 24)));

        scrollEventForm.setBorder(null);
        scrollEventForm.getViewport().setBackground(Theme.WHITE);
        scrollEventForm.getVerticalScrollBar().setUnitIncrement(16);

        datesRow.setLayout(new GridLayout(1, 2, 14, 0));
        numbersRow.setLayout(new GridLayout(1, 2, 14, 0));

        Ui.styleField(namaField);
        Ui.styleField(posterField);
        Ui.styleField(kuotaField);
        Ui.styleField(hargaField);
        Ui.styleField(lokasiField);
        Ui.styleButton(btnBatal);
        Ui.styleButton(btnSimpan);
        Ui.styleButton(btnPilih);
        kategoriCombo.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        configureSpinner(mulaiSpinner);
        configureSpinner(selesaiSpinner);

        deskripsiArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        scrollDesc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> save());
        btnPilih.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih banner event");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                posterField.setText("events/" + chooser.getSelectedFile().getName());
            }
        });
    }

    private static void configureSpinner(JSpinner spinner) {
        spinner.setModel(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy HH:mm"));
        spinner.setFont(Theme.regular(13));
        spinner.setPreferredSize(new Dimension(200, 40));
    }

    /** Nilai awal yang wajar untuk event baru. */
    private void applyDefaults() {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDateTime mulai = now.plusDays(1).withHour(9).withMinute(0);
        LocalDateTime selesai = mulai.withHour(15);
        mulaiSpinner.setValue(toDate(mulai));
        selesaiSpinner.setValue(toDate(selesai));
        kuotaField.setText("100");
        hargaField.setText("0");
    }

    private void loadCategories() {
        kategoriCombo.removeAllItems();
        Async.run(() -> new CategoryDAO().list(), (List<Category> list) -> {
            kategoriCombo.removeAllItems();
            for (Category c : list) {
                kategoriCombo.addItem(c);
            }
            if (existing != null) {
                for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
                    Category c = kategoriCombo.getItemAt(i);
                    if (c.getId() == existing.getIdKategori()) {
                        kategoriCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }, ex -> errorLabel.setText("Gagal memuat kategori: " + ex.getMessage()));
    }

    private void fillForm(EventItem e) {
        namaField.setText(e.getNama());
        posterField.setText(e.getPoster());
        kuotaField.setText(String.valueOf(e.getKuota()));
        hargaField.setText(String.format("%.0f", e.getHarga()));
        lokasiField.setText(e.getLokasi());
        deskripsiArea.setText(e.getDeskripsi());
        if (e.getTanggalMulai() != null) {
            mulaiSpinner.setValue(toDate(e.getTanggalMulai()));
        }
        if (e.getTanggalSelesai() != null) {
            selesaiSpinner.setValue(toDate(e.getTanggalSelesai()));
        }
    }

    private Date toDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime toLocalDate(Date date) {
        return new Timestamp(date.getTime()).toLocalDateTime();
    }

    private void save() {
        String nama = namaField.getText().trim();
        String lokasi = lokasiField.getText().trim();
        Object cat = kategoriCombo.getSelectedItem();

        if (nama.isEmpty()) {
            errorLabel.setText("Nama event wajib diisi.");
            return;
        }
        if (!(cat instanceof Category)) {
            errorLabel.setText("Pilih kategori event.");
            return;
        }
        if (lokasi.isEmpty()) {
            errorLabel.setText("Lokasi event wajib diisi.");
            return;
        }
        int kuota;
        double harga;
        try {
            kuota = Integer.parseInt(kuotaField.getText().trim().replace(".", "").replace(",", ""));
            if (kuota <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            errorLabel.setText("Kapasitas kursi harus angka lebih dari 0.");
            return;
        }
        try {
            String raw = hargaField.getText().trim().replace("Rp", "").replace(".", "").replace(",", "").trim();
            harga = raw.isEmpty() ? 0 : Double.parseDouble(raw);
            if (harga < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            errorLabel.setText("Harga tiket tidak valid.");
            return;
        }

        LocalDateTime mulai = toLocalDate((Date) mulaiSpinner.getValue());
        LocalDateTime selesai = toLocalDate((Date) selesaiSpinner.getValue());
        if (selesai.isBefore(mulai)) {
            errorLabel.setText("Tanggal selesai tidak boleh sebelum tanggal mulai.");
            return;
        }

        EventItem e = new EventItem();
        e.setIdEvent(existing == null ? 0 : existing.getIdEvent());
        e.setIdKategori(((Category) cat).getId());
        e.setNama(nama);
        e.setDeskripsi(deskripsiArea.getText().trim());
        e.setTanggalMulai(mulai);
        e.setTanggalSelesai(selesai);
        e.setLokasi(lokasi);
        e.setKuota(kuota);
        e.setHarga(harga);
        e.setPoster(posterField.getText().trim());

        errorLabel.setText(" ");
        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");
        Async.run(() -> {
            EventDAO dao = new EventDAO();
            if (existing == null) {
                return dao.create(e, admin.getIdAdminUkm());
            }
            dao.update(e, admin.getIdAdminUkm());
            return e.getIdEvent();
        }, id -> {
            if (onSaved != null) {
                onSaved.run();
            }
            Ui.success(this, existing == null ? "Event berhasil dibuat." : "Perubahan event berhasil disimpan.");
            dispose();
        }, ex -> {
            btnSimpan.setEnabled(true);
            btnSimpan.setText(existing == null ? "Simpan Event" : "Simpan Perubahan");
            errorLabel.setText(ex.getMessage());
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        scrollEventForm = new javax.swing.JScrollPane();
        formBody = new javax.swing.JPanel();
        namaBox = new javax.swing.JPanel();
        namaCaption = new javax.swing.JLabel();
        namaField = new javax.swing.JTextField();
        kategoriBox = new javax.swing.JPanel();
        kategoriCaption = new javax.swing.JLabel();
        kategoriCombo = new javax.swing.JComboBox<Category>();
        posterBox = new javax.swing.JPanel();
        posterCaption = new javax.swing.JLabel();
        posterRow = new javax.swing.JPanel();
        posterField = new javax.swing.JTextField();
        btnPilih = new javax.swing.JButton();
        posterHint = new javax.swing.JLabel();
        datesRow = new javax.swing.JPanel();
        mulaiBox = new javax.swing.JPanel();
        mulaiCaption = new javax.swing.JLabel();
        mulaiSpinner = new javax.swing.JSpinner();
        selesaiBox = new javax.swing.JPanel();
        selesaiCaption = new javax.swing.JLabel();
        selesaiSpinner = new javax.swing.JSpinner();
        numbersRow = new javax.swing.JPanel();
        kuotaBox = new javax.swing.JPanel();
        kuotaCaption = new javax.swing.JLabel();
        kuotaField = new javax.swing.JTextField();
        hargaBox = new javax.swing.JPanel();
        hargaCaption = new javax.swing.JLabel();
        hargaField = new javax.swing.JTextField();
        lokasiBox = new javax.swing.JPanel();
        lokasiCaption = new javax.swing.JLabel();
        lokasiField = new javax.swing.JTextField();
        descBox = new javax.swing.JPanel();
        descCaption = new javax.swing.JLabel();
        scrollDesc = new javax.swing.JScrollPane();
        deskripsiArea = new javax.swing.JTextArea();
        footerPanel = new javax.swing.JPanel();
        errorLabel = new javax.swing.JLabel();
        buttonsRow = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        headerPanel.setOpaque(false);
        titleLabel.setText("Buat Event Baru");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 21));
        titleLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        subtitleLabel.setText("Lengkapi data event yang akan dipublikasikan oleh organisasi Anda.");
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
        scrollEventForm.setPreferredSize(new java.awt.Dimension(10, 560));
        formBody.setOpaque(false);
        namaBox.setOpaque(false);
        namaCaption.setText("Nama Event *");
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
        kategoriBox.setOpaque(false);
        kategoriCaption.setText("Kategori Event *");
        kategoriCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        kategoriCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kategoriCombo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        kategoriCombo.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kategoriCombo.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        kategoriCombo.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout kategoriBoxLayout = new javax.swing.GroupLayout(kategoriBox);
        kategoriBox.setLayout(kategoriBoxLayout);
        kategoriBoxLayout.setHorizontalGroup(
            kategoriBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(kategoriCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(kategoriCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        kategoriBoxLayout.setVerticalGroup(
            kategoriBoxLayout.createSequentialGroup()
                .addComponent(kategoriCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(kategoriCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        posterBox.setOpaque(false);
        posterCaption.setText("Banner / Poster Event");
        posterCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        posterCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        posterRow.setOpaque(false);
        posterField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        posterField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        posterField.setPreferredSize(new java.awt.Dimension(10, 34));
        btnPilih.setText("Pilih...");
        btnPilih.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPilih.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnPilih.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnPilih.setOpaque(true);
        btnPilih.setBorderPainted(true);
        btnPilih.setFocusPainted(false);
        btnPilih.setPreferredSize(new java.awt.Dimension(86, 40));

        javax.swing.GroupLayout posterRowLayout = new javax.swing.GroupLayout(posterRow);
        posterRow.setLayout(posterRowLayout);
        posterRowLayout.setHorizontalGroup(
            posterRowLayout.createSequentialGroup()
                .addComponent(posterField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnPilih, 86, 86, 86)
        );
        posterRowLayout.setVerticalGroup(
            posterRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(posterField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPilih, javax.swing.GroupLayout.DEFAULT_SIZE, 40, javax.swing.GroupLayout.DEFAULT_SIZE)
        );
        posterHint.setText("Path file pada bucket image_event (opsional).");
        posterHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        posterHint.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));

        javax.swing.GroupLayout posterBoxLayout = new javax.swing.GroupLayout(posterBox);
        posterBox.setLayout(posterBoxLayout);
        posterBoxLayout.setHorizontalGroup(
            posterBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(posterCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(posterRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(posterHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        posterBoxLayout.setVerticalGroup(
            posterBoxLayout.createSequentialGroup()
                .addComponent(posterCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(posterRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(posterHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        datesRow.setOpaque(false);
        mulaiBox.setOpaque(false);
        mulaiCaption.setText("Tanggal Mulai *");
        mulaiCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        mulaiCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        mulaiSpinner.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mulaiSpinner.setPreferredSize(new java.awt.Dimension(10, 40));

        javax.swing.GroupLayout mulaiBoxLayout = new javax.swing.GroupLayout(mulaiBox);
        mulaiBox.setLayout(mulaiBoxLayout);
        mulaiBoxLayout.setHorizontalGroup(
            mulaiBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(mulaiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(mulaiSpinner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        mulaiBoxLayout.setVerticalGroup(
            mulaiBoxLayout.createSequentialGroup()
                .addComponent(mulaiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(mulaiSpinner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        selesaiBox.setOpaque(false);
        selesaiCaption.setText("Tanggal Selesai");
        selesaiCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        selesaiCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        selesaiSpinner.setFont(new java.awt.Font("Segoe UI", 0, 13));
        selesaiSpinner.setPreferredSize(new java.awt.Dimension(10, 40));

        javax.swing.GroupLayout selesaiBoxLayout = new javax.swing.GroupLayout(selesaiBox);
        selesaiBox.setLayout(selesaiBoxLayout);
        selesaiBoxLayout.setHorizontalGroup(
            selesaiBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(selesaiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(selesaiSpinner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        selesaiBoxLayout.setVerticalGroup(
            selesaiBoxLayout.createSequentialGroup()
                .addComponent(selesaiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(selesaiSpinner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout datesRowLayout = new javax.swing.GroupLayout(datesRow);
        datesRow.setLayout(datesRowLayout);
        datesRowLayout.setHorizontalGroup(
            datesRowLayout.createSequentialGroup()
                .addComponent(mulaiBox, 0, 0, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(selesaiBox, 0, 0, Short.MAX_VALUE)
        );
        datesRowLayout.setVerticalGroup(
            datesRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(mulaiBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(selesaiBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        numbersRow.setOpaque(false);
        kuotaBox.setOpaque(false);
        kuotaCaption.setText("Kapasitas Kursi *");
        kuotaCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        kuotaCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kuotaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        kuotaField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        kuotaField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout kuotaBoxLayout = new javax.swing.GroupLayout(kuotaBox);
        kuotaBox.setLayout(kuotaBoxLayout);
        kuotaBoxLayout.setHorizontalGroup(
            kuotaBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(kuotaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(kuotaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        kuotaBoxLayout.setVerticalGroup(
            kuotaBoxLayout.createSequentialGroup()
                .addComponent(kuotaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(kuotaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        hargaBox.setOpaque(false);
        hargaCaption.setText("Harga Tiket (Rp) *");
        hargaCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        hargaCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hargaField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        hargaField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        hargaField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout hargaBoxLayout = new javax.swing.GroupLayout(hargaBox);
        hargaBox.setLayout(hargaBoxLayout);
        hargaBoxLayout.setHorizontalGroup(
            hargaBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(hargaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(hargaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        hargaBoxLayout.setVerticalGroup(
            hargaBoxLayout.createSequentialGroup()
                .addComponent(hargaCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(hargaField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout numbersRowLayout = new javax.swing.GroupLayout(numbersRow);
        numbersRow.setLayout(numbersRowLayout);
        numbersRowLayout.setHorizontalGroup(
            numbersRowLayout.createSequentialGroup()
                .addComponent(kuotaBox, 0, 0, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(hargaBox, 0, 0, Short.MAX_VALUE)
        );
        numbersRowLayout.setVerticalGroup(
            numbersRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(kuotaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(hargaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        lokasiBox.setOpaque(false);
        lokasiCaption.setText("Lokasi Event *");
        lokasiCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lokasiCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        lokasiField.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lokasiField.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        lokasiField.setPreferredSize(new java.awt.Dimension(10, 34));

        javax.swing.GroupLayout lokasiBoxLayout = new javax.swing.GroupLayout(lokasiBox);
        lokasiBox.setLayout(lokasiBoxLayout);
        lokasiBoxLayout.setHorizontalGroup(
            lokasiBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lokasiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(lokasiField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        lokasiBoxLayout.setVerticalGroup(
            lokasiBoxLayout.createSequentialGroup()
                .addComponent(lokasiCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lokasiField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        descBox.setOpaque(false);
        descCaption.setText("Deskripsi Event");
        descCaption.setFont(new java.awt.Font("Segoe UI", 1, 12));
        descCaption.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        scrollDesc.setPreferredSize(new java.awt.Dimension(10, 100));
        deskripsiArea.setFont(new java.awt.Font("Segoe UI", 0, 13));
        deskripsiArea.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        deskripsiArea.setRows(4);
        deskripsiArea.setColumns(20);
        scrollDesc.setViewportView(deskripsiArea);

        javax.swing.GroupLayout descBoxLayout = new javax.swing.GroupLayout(descBox);
        descBox.setLayout(descBoxLayout);
        descBoxLayout.setHorizontalGroup(
            descBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(descCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(scrollDesc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        descBoxLayout.setVerticalGroup(
            descBoxLayout.createSequentialGroup()
                .addComponent(descCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(scrollDesc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout formBodyLayout = new javax.swing.GroupLayout(formBody);
        formBody.setLayout(formBodyLayout);
        formBodyLayout.setHorizontalGroup(
            formBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(namaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(kategoriBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(posterBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(datesRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(numbersRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lokasiBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(descBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        formBodyLayout.setVerticalGroup(
            formBodyLayout.createSequentialGroup()
                .addComponent(namaBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(kategoriBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(posterBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(datesRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(numbersRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lokasiBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(descBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        scrollEventForm.setViewportView(formBody);
        footerPanel.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        footerPanel.setOpaque(true);
        errorLabel.setText(" ");
        errorLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        errorLabel.setForeground(new java.awt.Color(0xB9, 0x1C, 0x1C));
        buttonsRow.setOpaque(false);
        btnBatal.setText("Batal");
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnBatal.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnBatal.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        btnBatal.setOpaque(true);
        btnBatal.setBorderPainted(true);
        btnBatal.setFocusPainted(false);
        btnBatal.setPreferredSize(new java.awt.Dimension(90, 38));
        btnSimpan.setText("Simpan Event");
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnSimpan.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        btnSimpan.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        btnSimpan.setOpaque(true);
        btnSimpan.setBorderPainted(true);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setPreferredSize(new java.awt.Dimension(150, 38));

        javax.swing.GroupLayout buttonsRowLayout = new javax.swing.GroupLayout(buttonsRow);
        buttonsRow.setLayout(buttonsRowLayout);
        buttonsRowLayout.setHorizontalGroup(
            buttonsRowLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnBatal)
                .addGap(10, 10, 10)
                .addComponent(btnSimpan)
        );
        buttonsRowLayout.setVerticalGroup(
            buttonsRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout footerPanelLayout = new javax.swing.GroupLayout(footerPanel);
        footerPanel.setLayout(footerPanelLayout);
        footerPanelLayout.setHorizontalGroup(
            footerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(errorLabel)
                .addComponent(buttonsRow)
        );
        footerPanelLayout.setVerticalGroup(
            footerPanelLayout.createSequentialGroup()
                .addComponent(errorLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(buttonsRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(scrollEventForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(scrollEventForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(footerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JScrollPane scrollEventForm;
    private javax.swing.JPanel formBody;
    private javax.swing.JPanel namaBox;
    private javax.swing.JLabel namaCaption;
    private javax.swing.JTextField namaField;
    private javax.swing.JPanel kategoriBox;
    private javax.swing.JLabel kategoriCaption;
    private javax.swing.JComboBox<Category> kategoriCombo;
    private javax.swing.JPanel posterBox;
    private javax.swing.JLabel posterCaption;
    private javax.swing.JPanel posterRow;
    private javax.swing.JTextField posterField;
    private javax.swing.JButton btnPilih;
    private javax.swing.JLabel posterHint;
    private javax.swing.JPanel datesRow;
    private javax.swing.JPanel mulaiBox;
    private javax.swing.JLabel mulaiCaption;
    private javax.swing.JSpinner mulaiSpinner;
    private javax.swing.JPanel selesaiBox;
    private javax.swing.JLabel selesaiCaption;
    private javax.swing.JSpinner selesaiSpinner;
    private javax.swing.JPanel numbersRow;
    private javax.swing.JPanel kuotaBox;
    private javax.swing.JLabel kuotaCaption;
    private javax.swing.JTextField kuotaField;
    private javax.swing.JPanel hargaBox;
    private javax.swing.JLabel hargaCaption;
    private javax.swing.JTextField hargaField;
    private javax.swing.JPanel lokasiBox;
    private javax.swing.JLabel lokasiCaption;
    private javax.swing.JTextField lokasiField;
    private javax.swing.JPanel descBox;
    private javax.swing.JLabel descCaption;
    private javax.swing.JScrollPane scrollDesc;
    private javax.swing.JTextArea deskripsiArea;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JPanel buttonsRow;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    // End of variables declaration//GEN-END:variables
}