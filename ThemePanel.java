
package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.JTableHeader;

public class Theme {

    public static boolean darkMode = false;

    public static final Color MAROON = new Color(128, 0, 32);
    public static final Color DARK_MAROON = new Color(86, 0, 22);
    public static final Color YELLOW = new Color(245, 195, 50);
    public static final Color PALE_YELLOW = new Color(255, 250, 230);

    public static Color BACKGROUND;
    public static Color CARD;
    public static Color TEXT;
    public static Color BORDER;
    public static Color FIELD;

    static {
        updateColors();
    }

    public static void updateColors() {
        if (darkMode) {
            BACKGROUND = new Color(35, 35, 40);
            CARD = new Color(50, 50, 57);
            TEXT = new Color(245, 245, 245);
            BORDER = new Color(90, 90, 90);
            FIELD = new Color(65, 65, 72);
        } else {
            BACKGROUND = PALE_YELLOW;
            CARD = new Color(255, 253, 245);
            TEXT = new Color(65, 35, 35);
            BORDER = new Color(226, 211, 164);
            FIELD = Color.WHITE;
        }
    }

    // Apply theme defaults before creating the interface.
    public static void apply() {
        updateColors();

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", TEXT);

        UIManager.put("Button.background", MAROON);
        UIManager.put("Button.foreground", YELLOW);

        UIManager.put("TextField.background", FIELD);
        UIManager.put("TextField.foreground", TEXT);

        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", MAROON);
        UIManager.put("Table.selectionForeground", YELLOW);
    }

    // Apply theme recursively to an existing component.
    public static void apply(Component component) {

        if (component instanceof JTable) {
            JTable table = (JTable) component;

            table.setBackground(CARD);
            table.setForeground(TEXT);
            table.setGridColor(BORDER);
            table.setSelectionBackground(MAROON);
            table.setSelectionForeground(YELLOW);

            JTableHeader tableHeader = table.getTableHeader();
            tableHeader.setBackground(MAROON);
            tableHeader.setForeground(YELLOW);

        } else if (component instanceof JButton) {
            component.setBackground(MAROON);
            component.setForeground(YELLOW);

        } else if (component instanceof JTextField ||
                   component instanceof JTextArea ||
                   component instanceof JComboBox) {
            component.setBackground(FIELD);
            component.setForeground(TEXT);

        } else if (component instanceof JPanel ||
                   component instanceof JTabbedPane ||
                   component instanceof JScrollPane) {
            component.setBackground(BACKGROUND);
            component.setForeground(TEXT);

        } else if (component instanceof JLabel) {
            component.setForeground(TEXT);
        }

        if (component instanceof Container) {
            Container container = (Container) component;

            for (Component child : container.getComponents()) {
                apply(child);
            }
        }
    }

    public static void toggleMode() {
        darkMode = !darkMode;
        updateColors();
        apply();
    }
}
