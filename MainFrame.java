
package ui;

import javax.swing.*;
import java.awt.*;

import service.ReservationManager;

public class MainFrame extends JFrame {

    private final ReservationManager manager;

    private CardLayout cardLayout;
    private JPanel mainContainer;

    private JPanel homeScreen;
    private JPanel applicationScreen;

    private JTabbedPane tabs;
    private JButton themeButton;

    private JPanel headerPanel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;

    public MainFrame(ReservationManager manager) {

        this.manager = manager;

        Theme.apply();

        setTitle("CampuSport - Sports Facility Reservation System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // CREATE HOMEPAGE ONLY
        createHomeScreen();

        // CREATE MAIN APPLICATION
        createApplicationScreen();

        mainContainer.add(homeScreen, "HOME");
        mainContainer.add(applicationScreen, "APP");

        add(mainContainer);

        // Show homepage first
        cardLayout.show(mainContainer, "HOME");

        setVisible(true);
    }

    // ==========================================
    // HOME SCREEN
    // ==========================================

    private void createHomeScreen() {

        homeScreen = new HomePanel(() -> openApplication());
    }

    private void openApplication() {

        cardLayout.show(mainContainer, "APP");

        applyCurrentTheme();

        revalidate();
        repaint();
    }

    // ==========================================
    // MAIN APPLICATION SCREEN
    // ==========================================

    private void createApplicationScreen() {

        applicationScreen = new JPanel(new BorderLayout());

        createHeader();

        tabs = new JTabbedPane();

        tabs.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        tabs.addTab(
            "Dashboard",
            new DashboardPanel(manager)
        );

        tabs.addTab(
            "Students",
            new StudentPanel(manager)
        );

        tabs.addTab(
            "Facilities",
            new FacilityPanel(manager)
        );

        tabs.addTab(
            "Reservations",
            new ReservationPanel(manager)
        );

        tabs.addTab(
            "Calendar",
            new CalendarPanel(manager)
        );

        applicationScreen.add(headerPanel, BorderLayout.NORTH);
        applicationScreen.add(tabs, BorderLayout.CENTER);
    }

    // ==========================================
    // HEADER
    // ==========================================

    private void createHeader() {

        headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(Theme.MAROON);

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        );

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setOpaque(false);

        titleLabel = new JLabel("CAMPUSPORT");

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 26)
        );

        titleLabel.setForeground(Theme.YELLOW);

        subtitleLabel = new JLabel(
            "SPORTS FACILITY RESERVATION SYSTEM"
        );

        subtitleLabel.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );

        subtitleLabel.setForeground(Color.WHITE);

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        themeButton = new JButton();

        themeButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        themeButton.setBackground(Theme.YELLOW);
        themeButton.setForeground(Theme.MAROON);
        themeButton.setFocusPainted(false);

        themeButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        themeButton.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        updateThemeButtonText();

        themeButton.addActionListener(e -> toggleTheme());

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(themeButton, BorderLayout.EAST);
    }

    // ==========================================
    // DARK MODE / LIGHT MODE
    // ==========================================

    private void toggleTheme() {

        Theme.toggleMode();

        SwingUtilities.updateComponentTreeUI(this);

        applyCurrentTheme();

        updateThemeButtonText();

        revalidate();
        repaint();
    }

    private void updateThemeButtonText() {

        if (Theme.darkMode) {
            themeButton.setText("☀ Light Mode");
        } else {
            themeButton.setText("☾ Dark Mode");
        }
    }

    // ==========================================
    // APPLY THEME
    // ==========================================

    private void applyCurrentTheme() {

        Theme.apply(this);

        headerPanel.setBackground(Theme.MAROON);

        titleLabel.setForeground(Theme.YELLOW);
        subtitleLabel.setForeground(Color.WHITE);

        themeButton.setBackground(Theme.YELLOW);
        themeButton.setForeground(Theme.MAROON);

        tabs.setBackground(Theme.BACKGROUND);
        tabs.setForeground(Theme.TEXT);

        headerPanel.repaint();
        tabs.repaint();
    }
}
