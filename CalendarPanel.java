
package ui;

import model.Reservation;
import model.ReservationStatus;
import service.ReservationManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class CalendarPanel extends JPanel {

    private final ReservationManager manager;

    private YearMonth currentMonth;
    private LocalDate selectedDate;

    private JLabel monthLabel;
    private JPanel calendarGrid;
    private JTextArea scheduleArea;

    private final Color MAROON = new Color(128, 0, 32);
    private final Color YELLOW = new Color(245, 195, 50);

    public CalendarPanel(ReservationManager manager) {

        this.manager = manager;
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        createHeader();
        createCalendar();
        createSchedule();

        refreshCalendar();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JButton previousButton = new JButton("< Previous");
        JButton nextButton = new JButton("Next >");

        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 22));
        monthLabel.setForeground(MAROON);

        previousButton.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            refreshCalendar();
        });

        nextButton.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            refreshCalendar();
        });

        header.add(previousButton, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createCalendar() {

        calendarGrid = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarGrid.setOpaque(false);

        add(calendarGrid, BorderLayout.CENTER);
    }

    private void createSchedule() {

        JPanel schedulePanel = new JPanel(new BorderLayout(5, 5));
        schedulePanel.setPreferredSize(new Dimension(250, 0));

        JLabel title = new JLabel("Daily Reservations");
        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setForeground(MAROON);

        scheduleArea = new JTextArea();
        scheduleArea.setEditable(false);
        scheduleArea.setFont(new Font("Arial", Font.PLAIN, 13));
        scheduleArea.setLineWrap(true);
        scheduleArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(scheduleArea);

        schedulePanel.add(title, BorderLayout.NORTH);
        schedulePanel.add(scrollPane, BorderLayout.CENTER);

        add(schedulePanel, BorderLayout.EAST);
    }

    private void refreshCalendar() {

        calendarGrid.removeAll();

        monthLabel.setText(
            currentMonth.format(
                DateTimeFormatter.ofPattern("MMMM yyyy")
            )
        );

        String[] days = {
            "SUN", "MON", "TUE", "WED",
            "THU", "FRI", "SAT"
        };

        for (String day : days) {

            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 13));
            label.setOpaque(true);
            label.setBackground(MAROON);
            label.setForeground(YELLOW);

            calendarGrid.add(label);
        }

        LocalDate firstDay = currentMonth.atDay(1);

        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();

        for (int i = 0; i < startDay; i++) {
            calendarGrid.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {

            final int selectedDay = day;
            LocalDate date = currentMonth.atDay(day);

            JButton dayButton = new JButton(
                String.valueOf(day) +
                (hasReservation(date) ? " •" : "")
            );

            dayButton.setFocusPainted(false);
            dayButton.setFont(new Font("Arial", Font.BOLD, 14));

            if (date.equals(selectedDate)) {
                dayButton.setBackground(MAROON);
                dayButton.setForeground(YELLOW);
            } else {
                dayButton.setBackground(Theme.CARD);
                dayButton.setForeground(Theme.TEXT);
            }

            dayButton.addActionListener(e -> {
                selectedDate = currentMonth.atDay(selectedDay);
                refreshCalendar();
                showDailySchedule();
            });

            calendarGrid.add(dayButton);
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();

        showDailySchedule();
    }

    private boolean hasReservation(LocalDate date) {

        ArrayList<Reservation> reservations =
            manager.getReservations();

        for (Reservation reservation : reservations) {

            if (reservation.getDate().equals(date) &&
                reservation.getStatus() != ReservationStatus.CANCELLED) {
                return true;
            }
        }

        return false;
    }

    private void showDailySchedule() {

        StringBuilder output = new StringBuilder();

        output.append("Date: ")
              .append(selectedDate)
              .append("\n\n");

        ArrayList<Reservation> reservations =
            manager.getReservations();

        boolean found = false;

        for (Reservation reservation : reservations) {

            if (reservation.getDate().equals(selectedDate)) {

                output.append("Reservation ID: ")
                      .append(reservation.getReservationId())
                      .append("\n");

                output.append("Student: ")
                      .append(reservation.getStudentId())
                      .append("\n");

                output.append("Facility: ")
                      .append(reservation.getFacilityId())
                      .append("\n");

                output.append("Time: ")
                      .append(reservation.getStartTime())
                      .append(" - ")
                      .append(reservation.getEndTime())
                      .append("\n");

                output.append("Status: ")
                      .append(reservation.getStatus())
                      .append("\n");

                output.append("----------------------\n");

                found = true;
            }
        }

        if (!found) {
            output.append("No reservations for this date.");
        }

        scheduleArea.setText(output.toString());
    }

    public void refresh() {
        refreshCalendar();
    }
}

