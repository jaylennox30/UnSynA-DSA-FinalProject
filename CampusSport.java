
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.LocalTime;

import model.Facility;
import model.FacilityType;
import model.Reservation;
import model.Student;

import service.ReservationManager;
import ui.MainFrame;
import ui.Theme;

public class CampuSport {

    public static void main(String[] args) {

        // APPLY MAROON AND YELLOW THEME
        Theme.apply();

        ReservationManager manager =
                new ReservationManager(100);

        // SAMPLE STUDENTS
        manager.addStudent(
                new Student("S001", "Jay Lennox Ricaplaza"));

        manager.addStudent(
                new Student("S002", "Jan Casper Bombales"));

        manager.addStudent(
                new Student("S003", "Jeromn Elli Batumbakal"));

        manager.addStudent(
                new Student("S004", "Jan Reyven AbdulJabar"));

         manager.addStudent(
                new Student("S005", "Ej Salamalaycum"));
                

        // SAMPLE FACILITIES
        manager.addFacility(
                new Facility("F001", "Basketball Court",
                        FacilityType.BASKETBALL));

        manager.addFacility(
                new Facility("F002", "Volleyball Court",
                        FacilityType.VOLLEYBALL));

        manager.addFacility(
                new Facility("F003", "Badminton Court",
                        FacilityType.BADMINTON));
        manager.addFacility(
                new Facility("F004", "Baseball Court",
                        FacilityType.BASEBALL));
        manager.addFacility(
                new Facility("F005", "Pickleball Court",
                        FacilityType.PICKLEBALL));

        // SAMPLE RESERVATION
        Reservation sample = new Reservation(
                "R001",
                "S001",
                "F001",
                LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0)
        );

        manager.addReservation(sample);

        // OPEN APPLICATION
        SwingUtilities.invokeLater(() -> {

            MainFrame frame = new MainFrame(manager);

            frame.setVisible(true);
        });
    }
}
