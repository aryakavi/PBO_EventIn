package frontend;

import backend.Session;
import frontend.pages.CheckinPage;
import frontend.pages.DashboardPage;
import frontend.pages.EventPage;
import frontend.pages.PaymentPage;
import frontend.pages.ProfilePage;
import frontend.pages.Refreshable;
import frontend.pages.ReportPage;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Admin;

public class MainFrame extends JFrame {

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
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();
    private final JLabel headerName;
    private final JLabel headerRole;

    public MainFrame(Admin admin) {
        this.admin = admin;
        setTitle("EventIn - Dashboard Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 820);
        setLocationRelativeTo(null);

        headerName = Ui.label(admin.getNama(), Theme.bold(12), Theme.TEXT);
        headerRole = Ui.label(admin.getSingkatanUkm() + " · ADMIN", Theme.regular(10), Theme.MUTED);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Theme.BG);
        body.add(buildSidebar(), BorderLayout.WEST);
        content.setBackground(Theme.BG);
        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        showPage("dashboard");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(10, 64));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        brand.add(LoginFrame.logo(34));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(Ui.label("EventIn", Theme.bold(16), Theme.TEXT));
        brandText.add(Ui.label("Dashboard Penyelenggara", Theme.regular(9), Theme.MUTED));
        brand.add(brandText);
        header.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        JPanel accountText = new JPanel();
        accountText.setOpaque(false);
        accountText.setLayout(new BoxLayout(accountText, BoxLayout.Y_AXIS));
        headerName.setAlignmentX(Component.RIGHT_ALIGNMENT);
        headerRole.setAlignmentX(Component.RIGHT_ALIGNMENT);
        accountText.add(headerName);
        accountText.add(headerRole);
        right.add(accountText);

        JButton logout = Ui.buttonSecondary("Keluar");
        logout.setPreferredSize(new Dimension(84, 32));
        logout.addActionListener(e -> doLogout());
        right.add(logout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(212, 10));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));

        JLabel section = Ui.label("MENU", Theme.bold(10), Theme.SIDEBAR_TEXT);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        sidebar.add(section);
        sidebar.add(Box.createVerticalStrut(10));

        for (String[] item : MENU) {
            sidebar.add(menuButton(item[0], item[1]));
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton menuButton(String key, String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.regular(13));
        button.setForeground(Theme.SIDEBAR_TEXT);
        button.setBackground(Theme.SIDEBAR);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showPage(key));
        menuButtons.put(key, button);
        return button;
    }

    private void showPage(String key) {
        JPanel page = pages.get(key);
        if (page == null) {
            page = createPage(key);
            pages.put(key, page);
            content.add(page, key);
        }
        if (page instanceof Refreshable) {
            ((Refreshable) page).refreshData();
        }
        cardLayout.show(content, key);
        markActive(key);
    }

    private void markActive(String key) {
        menuButtons.forEach((k, button) -> {
            boolean active = k.equals(key);
            button.setBackground(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR);
            button.setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            button.setFont(active ? Theme.bold(13) : Theme.regular(13));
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
        headerName.setText(updated.getNama());
        headerRole.setText(updated.getSingkatanUkm() + " · ADMIN");
    }

    private void doLogout() {
        if (!Ui.confirm(this, "Keluar dari dashboard admin?")) {
            return;
        }
        Session.clear();
        new LoginFrame().setVisible(true);
        dispose();
    }
}