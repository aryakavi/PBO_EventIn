package frontend;

import backend.Session;
import frontend.pages.CheckinPage;
import frontend.pages.DashboardPage;
import frontend.pages.EventPage;
import frontend.pages.PaymentPage;
import frontend.pages.ProfilePage;
import frontend.pages.Refreshable;
import frontend.pages.ReportPage;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import model.Admin;

public class MainFrame extends javax.swing.JFrame {

    private static final String[][] MENU = {
        {"dashboard", "Dashboard"},
        {"event", "Event Saya"},
        {"payment", "Pembayaran"},
        {"checkin", "Check-in Tiket"},
        {"report", "Laporan"},
        {"profile", "Pengaturan"},
    };

    private final Admin admin;
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    public MainFrame(Admin admin) {
        this.admin = admin;
        initComponents();
        applyTheme();
        buildMenu();
        menuSectionLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        headerNameLabel.setText(admin.getNama());
        headerRoleLabel.setText(admin.getSingkatanUkm() + " \u2022 ADMIN");
        showPage("dashboard");
    }

    private void applyTheme() {
        getContentPane().setBackground(Theme.BG);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 820);
        setLocationRelativeTo(null);

        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        accountPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        logoutButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(Theme.BG);
    }

    private void buildMenu() {
        menuButtons.put("dashboard", menuDashboard);
        menuButtons.put("event", menuEvent);
        menuButtons.put("payment", menuPayment);
        menuButtons.put("checkin", menuCheckin);
        menuButtons.put("report", menuReport);
        menuButtons.put("profile", menuProfile);
        menuButtons.forEach((key, button) -> {
            button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            button.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            button.addActionListener(e -> showPage(key));
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!key.equals(activeKey)) {
                        button.setBackground(Theme.SIDEBAR_ACTIVE);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!key.equals(activeKey)) {
                        button.setBackground(Theme.SIDEBAR);
                    }
                }
            });
        });
        logoutButton.addActionListener(e -> doLogout());
    }

    private String activeKey = "dashboard";

    private void showPage(String key) {
        JPanel page = pages.get(key);
        if (page == null) {
            page = createPage(key);
            pages.put(key, page);
            contentPanel.add(page, key);
        }
        if (page instanceof Refreshable) {
            ((Refreshable) page).refreshData();
        }
        cardLayout.show(contentPanel, key);
        markActive(key);
    }

    private void markActive(String key) {
        activeKey = key;
        menuButtons.forEach((k, button) -> {
            boolean active = k.equals(key);
            button.setBackground(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR);
            button.setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            button.setFont(button.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
        });
    }

    private JPanel createPage(String key) {
        switch (key) {
            case "event":
                return new EventPage(admin);
            case "payment":
                return new PaymentPage(admin);
            case "checkin":
                return new CheckinPage(admin);
            case "report":
                return new ReportPage(admin);
            case "profile":
                return new ProfilePage(admin, this);
            case "dashboard":
            default:
                return new DashboardPage(admin);
        }
    }

    public void openPage(String key) {
        showPage(key);
    }

    /** Dipanggil halaman profil setelah data admin berubah. */
    public void updateAdminHeader(Admin updated) {
        headerNameLabel.setText(updated.getNama());
        headerRoleLabel.setText(updated.getSingkatanUkm() + " \u2022 ADMIN");
    }

    private void doLogout() {
        if (!Ui.confirm(this, "Keluar dari dashboard admin?")) {
            return;
        }
        Session.clear();
        new LoginFrame().setVisible(true);
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        logoLabel = new javax.swing.JLabel();
        brandTextPanel = new javax.swing.JPanel();
        brandNameLabel = new javax.swing.JLabel();
        brandTaglineLabel = new javax.swing.JLabel();
        accountPanel = new javax.swing.JPanel();
        headerNameLabel = new javax.swing.JLabel();
        headerRoleLabel = new javax.swing.JLabel();
        logoutButton = new javax.swing.JButton();
        bodyPanel = new javax.swing.JPanel();
        sidebarPanel = new javax.swing.JPanel();
        menuSectionLabel = new javax.swing.JLabel();
        menuDashboard = new javax.swing.JButton();
        menuEvent = new javax.swing.JButton();
        menuPayment = new javax.swing.JButton();
        menuCheckin = new javax.swing.JButton();
        menuReport = new javax.swing.JButton();
        menuProfile = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();

        headerPanel.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        headerPanel.setOpaque(true);
        brandPanel.setOpaque(false);
        logoLabel.setText("EI");
        logoLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        logoLabel.setBackground(new java.awt.Color(0xF9, 0x73, 0x16));
        logoLabel.setForeground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        logoLabel.setOpaque(true);
        logoLabel.setPreferredSize(new java.awt.Dimension(34, 34));
        logoLabel.setMinimumSize(new java.awt.Dimension(34, 34));
        logoLabel.setMaximumSize(new java.awt.Dimension(34, 34));
        logoLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        brandTextPanel.setOpaque(false);
        brandNameLabel.setText("EventIn");
        brandNameLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        brandNameLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        brandTaglineLabel.setText("Dashboard Penyelenggara");
        brandTaglineLabel.setFont(new java.awt.Font("Segoe UI", 0, 9));
        brandTaglineLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));

        javax.swing.GroupLayout brandTextPanelLayout = new javax.swing.GroupLayout(brandTextPanel);
        brandTextPanel.setLayout(brandTextPanelLayout);
        brandTextPanelLayout.setHorizontalGroup(
            brandTextPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(brandNameLabel)
                .addComponent(brandTaglineLabel)
        );
        brandTextPanelLayout.setVerticalGroup(
            brandTextPanelLayout.createSequentialGroup()
                .addComponent(brandNameLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(brandTaglineLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        accountPanel.setOpaque(false);
        headerNameLabel.setText("Admin");
        headerNameLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        headerNameLabel.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        headerNameLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        headerRoleLabel.setText("UKM");
        headerRoleLabel.setFont(new java.awt.Font("Segoe UI", 0, 10));
        headerRoleLabel.setForeground(new java.awt.Color(0x64, 0x74, 0x8B));
        headerRoleLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout accountPanelLayout = new javax.swing.GroupLayout(accountPanel);
        accountPanel.setLayout(accountPanelLayout);
        accountPanelLayout.setHorizontalGroup(
            accountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                .addComponent(headerNameLabel)
                .addComponent(headerRoleLabel)
        );
        accountPanelLayout.setVerticalGroup(
            accountPanelLayout.createSequentialGroup()
                .addComponent(headerNameLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(headerRoleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        logoutButton.setText("Keluar");
        logoutButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        logoutButton.setBackground(new java.awt.Color(0xFF, 0xFF, 0xFF));
        logoutButton.setForeground(new java.awt.Color(0x0F, 0x17, 0x2A));
        logoutButton.setOpaque(true);
        logoutButton.setBorderPainted(true);
        logoutButton.setFocusPainted(false);
        logoutButton.setPreferredSize(new java.awt.Dimension(84, 32));

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createSequentialGroup()
                .addComponent(brandPanel)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(accountPanel)
                .addGap(12, 12, 12)
                .addComponent(logoutButton)
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(accountPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(logoutButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        bodyPanel.setOpaque(false);
        sidebarPanel.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        sidebarPanel.setOpaque(true);
        sidebarPanel.setPreferredSize(new java.awt.Dimension(212, 10));
        menuSectionLabel.setText("MENU");
        menuSectionLabel.setFont(new java.awt.Font("Segoe UI", 1, 10));
        menuSectionLabel.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuDashboard.setText("Dashboard");
        menuDashboard.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuDashboard.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuDashboard.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuDashboard.setOpaque(true);
        menuDashboard.setBorderPainted(false);
        menuDashboard.setFocusPainted(false);
        menuDashboard.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuEvent.setText("Event Saya");
        menuEvent.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuEvent.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuEvent.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuEvent.setOpaque(true);
        menuEvent.setBorderPainted(false);
        menuEvent.setFocusPainted(false);
        menuEvent.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuEvent.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuPayment.setText("Pembayaran");
        menuPayment.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuPayment.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuPayment.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuPayment.setOpaque(true);
        menuPayment.setBorderPainted(false);
        menuPayment.setFocusPainted(false);
        menuPayment.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuPayment.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuCheckin.setText("Check-in Tiket");
        menuCheckin.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuCheckin.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuCheckin.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuCheckin.setOpaque(true);
        menuCheckin.setBorderPainted(false);
        menuCheckin.setFocusPainted(false);
        menuCheckin.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuCheckin.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuReport.setText("Laporan");
        menuReport.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuReport.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuReport.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuReport.setOpaque(true);
        menuReport.setBorderPainted(false);
        menuReport.setFocusPainted(false);
        menuReport.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuReport.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuProfile.setText("Pengaturan");
        menuProfile.setFont(new java.awt.Font("Segoe UI", 0, 13));
        menuProfile.setBackground(new java.awt.Color(0x0F, 0x17, 0x2A));
        menuProfile.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        menuProfile.setOpaque(true);
        menuProfile.setBorderPainted(false);
        menuProfile.setFocusPainted(false);
        menuProfile.setMaximumSize(new java.awt.Dimension(32767, 38));
        menuProfile.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(menuSectionLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(menuDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(menuEvent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(menuPayment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(menuCheckin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(menuReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
                .addComponent(menuProfile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4)
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(menuSectionLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(menuDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(menuEvent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(menuPayment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(menuCheckin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(menuReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(menuProfile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addGap(0, 0, Short.MAX_VALUE)
        );
        contentPanel.setBackground(new java.awt.Color(0xF8, 0xFA, 0xFC));
        contentPanel.setOpaque(true);

        javax.swing.GroupLayout bodyPanelLayout = new javax.swing.GroupLayout(bodyPanel);
        bodyPanel.setLayout(bodyPanelLayout);
        bodyPanelLayout.setHorizontalGroup(
            bodyPanelLayout.createSequentialGroup()
                .addComponent(sidebarPanel, 212, 212, 212)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        bodyPanelLayout.setVerticalGroup(
            bodyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(bodyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(headerPanel, 64, 64, 64)
                .addComponent(bodyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JPanel brandTextPanel;
    private javax.swing.JLabel brandNameLabel;
    private javax.swing.JLabel brandTaglineLabel;
    private javax.swing.JPanel accountPanel;
    private javax.swing.JLabel headerNameLabel;
    private javax.swing.JLabel headerRoleLabel;
    private javax.swing.JButton logoutButton;
    private javax.swing.JPanel bodyPanel;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JLabel menuSectionLabel;
    private javax.swing.JButton menuDashboard;
    private javax.swing.JButton menuEvent;
    private javax.swing.JButton menuPayment;
    private javax.swing.JButton menuCheckin;
    private javax.swing.JButton menuReport;
    private javax.swing.JButton menuProfile;
    private javax.swing.JPanel contentPanel;
    // End of variables declaration//GEN-END:variables
}