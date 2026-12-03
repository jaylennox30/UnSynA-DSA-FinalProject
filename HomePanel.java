
package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class HomePanel extends JPanel {

    private final Runnable onPlay;

    private final Color MAROON = new Color(128, 0, 32);
    private final Color DARK = new Color(20, 27, 29);
    private final Color YELLOW = new Color(245, 195, 50);

    public HomePanel(Runnable onPlay) {

        this.onPlay = onPlay;

        setLayout(new BorderLayout());
        setBackground(DARK);

        createHomeScreen();
    }

    // =========================================
    // HOME SCREEN
    // =========================================

    private void createHomeScreen() {

        JPanel background = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                int width = getWidth();
                int height = getHeight();

                // Background gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(18, 30, 32),
                    width, height, new Color(75, 8, 30)
                );

                g2.setPaint(gradient);
                g2.fillRect(0, 0, width, height);

                // Decorative background circles
                g2.setColor(new Color(255, 255, 255, 12));

                g2.fillOval(
                    width - 400, 20, 450, 450
                );

                g2.fillOval(
                    width - 320, height - 250, 350, 350
                );

                // Sports court lines
                g2.setColor(new Color(255, 255, 255, 30));
                g2.setStroke(new BasicStroke(2));

                g2.drawLine(
                    width / 2, 0,
                    width / 2, height
                );

                g2.drawOval(
                    width / 2 + 70,
                    height / 2 - 110,
                    220, 220
                );

                g2.drawRect(
                    width / 2 + 40,
                    40,
                    Math.max(0, width / 2 - 80),
                    Math.max(0, height - 80)
                );

                drawSportsBall(g2, width, height);

                g2.dispose();
            }
        };

        background.setBorder(
            new EmptyBorder(25, 50, 35, 50)
        );

        // Header
        JPanel header = createHeader();

        background.add(header, BorderLayout.NORTH);

        // Main hero content
        JPanel hero = createHeroSection();

        background.add(hero, BorderLayout.CENTER);

        add(background, BorderLayout.CENTER);
    }

    // =========================================
    // HEADER
    // =========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel logoPanel = new JPanel();

        logoPanel.setLayout(
            new BoxLayout(logoPanel, BoxLayout.Y_AXIS)
        );

        logoPanel.setOpaque(false);

        JLabel logo = new JLabel("CampuSport");

        logo.setFont(
            new Font("Splash Grove", Font.BOLD, 30)
        );

        logo.setForeground(YELLOW);

        JLabel subtitle = new JLabel(
            "SPORTS FACILITY RESERVATION SYSTEM"
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 10)
        );

        subtitle.setForeground(Color.WHITE);

        logoPanel.add(logo);
        logoPanel.add(subtitle);

        header.add(logoPanel, BorderLayout.WEST);

        return header;
    }

    // =========================================
    // HERO SECTION
    // =========================================

    private JPanel createHeroSection() {

        JPanel hero = new JPanel(new GridBagLayout());

        hero.setOpaque(false);

        JPanel content = new JPanel();

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setOpaque(false);

        // Small heading
        JLabel smallHeading = new JLabel(
            "UnSynA: Your Time, Your Game."
        );

        smallHeading.setFont(
            new Font("Times New Roman", Font.BOLD, 18)
        );

        smallHeading.setForeground(YELLOW);

        // Main headline
        JLabel headline = new JLabel(
            "<html>Unleash Your<br>"
            + "<font color='#F5C332'>Inner Champion.</font>"
            + "</html>"
        );

        headline.setFont(
            new Font("Arial", Font.BOLD, 48)
        );

        headline.setForeground(Color.WHITE);

        // Description
        JLabel description = new JLabel(
            "<html><div style='width:390px;'>"
            + "Discover your campus sports facilities, "
            + "reserve your favorite playing spaces, "
            + "and make every game count."
            + "</div></html>"
        );

        description.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        description.setForeground(
            new Color(225, 225, 225)
        );

        // LET'S PLAY BUTTON
        JButton playButton = new JButton("Let's Play");

        playButton.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        playButton.setForeground(MAROON);
        playButton.setBackground(YELLOW);

        playButton.setFocusPainted(false);

        playButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        playButton.setBorder(
            BorderFactory.createEmptyBorder(
                14, 38, 14, 38
            )
        );

        playButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Open Main Application
        playButton.addActionListener(e -> {

            if (onPlay != null) {
                onPlay.run();
            }
        });

        // Add content
        smallHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(smallHeading);
        content.add(Box.createVerticalStrut(18));

        content.add(headline);
        content.add(Box.createVerticalStrut(20));

        content.add(description);
        content.add(Box.createVerticalStrut(30));

        content.add(playButton);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;

        gbc.weightx = 1;
        gbc.weighty = 1;

        gbc.anchor = GridBagConstraints.WEST;

        gbc.insets = new Insets(30, 15, 20, 15);

        hero.add(content, gbc);

        return hero;
    }

    // =========================================
    // DECORATIVE SPORTS BALL
    // =========================================

    private void drawSportsBall(
        Graphics2D g2,
        int width,
        int height
    ) {

        int ballSize = Math.min(190, height / 2);

        int x = width - ballSize - 65;
        int y = height / 2 - ballSize / 2;

        // Ball shadow
        g2.setColor(new Color(0, 0, 0, 65));

        g2.fillOval(
            x + 10,
            y + 12,
            ballSize,
            ballSize
        );

        // Ball body
        g2.setColor(YELLOW);

        g2.fill(
            new Ellipse2D.Double(
                x, y, ballSize, ballSize
            )
        );

        // Ball details
        g2.setColor(new Color(128, 0, 32));

        g2.setStroke(
            new BasicStroke(5)
        );

        g2.drawArc(
            x + 25, y + 10,
            ballSize - 50, ballSize - 20,
            60, 240
        );

        g2.drawArc(
            x + 25, y + 10,
            ballSize - 50, ballSize - 20,
            240, 240
        );
    }
}
  
