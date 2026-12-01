
package service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

import datastructures.ReservationQueue;
import model.Student;
import model.Facility;
import model.Reservation;
import model.ReservationStatus;

public class ReservationManagerTest {

    private final ArrayList<Student> students;
    private final ArrayList<Facility> facilities;
    private final ArrayList<Reservation> reservations;

    private final ReservationQueue pendingQueue;

    // CONSTRUCTOR
    public ReservationManagerTest(int queueCapacity) {
        students = new ArrayList<>();
        facilities = new ArrayList<>();
        reservations = new ArrayList<>();
        pendingQueue = new ReservationQueue(queueCapacity);
    }

    // =====================================
    // STUDENT MANAGEMENT
    // =====================================

    public void addStudent(Student student) {
        if (student != null &&
                findStudent(student.getUserId()) == null) {
            students.add(student);
        }
    }

    public Student findStudent(String studentId) {

        if (studentId == null) return null;

        for (Student student : students) {
            if (student.getUserId().equalsIgnoreCase(studentId.trim())) {
                return student;
            }
        }

        return null;
    }

    public boolean removeStudent(String studentId) {

        Student student = findStudent(studentId);

        if (student == null) {
            return false;
        }

        for (Reservation reservation : reservations) {

            if (reservation.getStudentId()
                    .equalsIgnoreCase(studentId)) {
                return false;
            }
        }

        return students.remove(student);
    }

    // =====================================
    // FACILITY MANAGEMENT
    // =====================================

    public boolean addFacility(Facility facility) {

        if (facility == null ||
                findFacility(facility.getFacilityId()) != null) {
            return false;
        }

        facilities.add(facility);
        return true;
    }

    public Facility findFacility(String facilityId) {

        if (facilityId == null) return null;

        for (Facility facility : facilities) {

            if (facility.getFacilityId()
                    .equalsIgnoreCase(facilityId.trim())) {
                return facility;
            }
        }

        return null;
    }

    public boolean isFacilityActive(String facilityId) {

        Facility facility = findFacility(facilityId);

        return facility != null && facility.isActive();
    }

    public boolean updateFacilityStatus(
            String facilityId, boolean active) {

        Facility facility = findFacility(facilityId);

        if (facility == null) {
            return false;
        }

        facility.setActive(active);
        return true;
    }

    public boolean removeFacility(String facilityId) {

        Facility facility = findFacility(facilityId);

        if (facility == null) {
            return false;
        }

        for (Reservation reservation : reservations) {

            if (reservation.getFacilityId()
                    .equalsIgnoreCase(facilityId)) {
                return false;
            }
        }

        return facilities.remove(facility);
    }

    // =====================================
    // RESERVATION MANAGEMENT
    // =====================================

    public boolean addReservation(Reservation reservation) {

        if (reservation == null
                || reservation.getStatus() != ReservationStatus.PENDING
                || findReservation(reservation.getReservationId()) != null
                || findStudent(reservation.getStudentId()) == null
                || findFacility(reservation.getFacilityId()) == null
                || !isFacilityActive(reservation.getFacilityId())
                || pendingQueue.isFull()
                || checkScheduleConflict(reservation)) {

            return false;
        }

        if (!pendingQueue.enqueue(reservation)) {
            return false;
        }

        reservations.add(reservation);

        return true;
    }

    public Reservation findReservation(String reservationId) {

        if (reservationId == null) return null;

        for (Reservation reservation : reservations) {

            if (reservation.getReservationId()
                    .equalsIgnoreCase(reservationId.trim())) {
                return reservation;
            }
        }

        return null;
    }

    public ArrayList<Reservation> searchByStudent(String studentId) {

        ArrayList<Reservation> results = new ArrayList<>();

        if (studentId == null) return results;

        for (Reservation reservation : reservations) {

            if (reservation.getStudentId()
                    .equalsIgnoreCase(studentId.trim())) {
                results.add(reservation);
            }
        }

        return results;
    }

    // =====================================
    // SCHEDULE CONFLICT CHECKING
    // =====================================

    public boolean checkScheduleConflict(Reservation request) {

        if (request == null) {
            return false;
        }

        return hasScheduleConflict(
                request.getFacilityId(),
                request.getDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getReservationId()
        );
    }

    private boolean hasScheduleConflict(
            String facilityId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            String excludedReservationId) {

        for (Reservation existing : reservations) {

            boolean excluded =
                    excludedReservationId != null
                    && existing.getReservationId()
                            .equalsIgnoreCase(excludedReservationId);

            if (!excluded
                    && existing.getStatus() == ReservationStatus.APPROVED
                    && existing.getFacilityId()
                            .equalsIgnoreCase(facilityId)
                    && existing.getDate().equals(date)
                    && start.isBefore(existing.getEndTime())
                    && end.isAfter(existing.getStartTime())) {

                return true;
            }
        }

        return false;
    }

    // =====================================
    // APPROVE NEXT RESERVATION (FIFO)
    // =====================================

    public Reservation approveNextReservation() {

        Reservation next;

        while ((next = pendingQueue.dequeue()) != null) {

            if (next.getStatus() != ReservationStatus.PENDING) {
                continue;
            }

            if (!isFacilityActive(next.getFacilityId())
                    || checkScheduleConflict(next)) {

                next.setStatus(ReservationStatus.CANCELLED);
                continue;
            }

            next.setStatus(ReservationStatus.APPROVED);

            return next;
        }

        return null;
    }

    // =====================================
    // CANCEL RESERVATION
    // =====================================

    public boolean cancelReservation(String reservationId) {

        Reservation reservation = findReservation(reservationId);

        if (reservation == null
                || reservation.getStatus() == ReservationStatus.CANCELLED) {
            return false;
        }

        if (reservation.getStatus() == ReservationStatus.PENDING) {
            pendingQueue.removeReservation(reservationId);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);

        return true;
    }

    // =====================================
    // UPDATE RESERVATION SCHEDULE
    // =====================================

    public boolean updateReservation(
            String reservationId,
            LocalDate date,
            LocalTime start,
            LocalTime end) {

        Reservation reservation = findReservation(reservationId);

        if (reservation == null
                || reservation.getStatus() == ReservationStatus.CANCELLED
                || date == null
                || start == null
                || end == null
                || !end.isAfter(start)) {

            return false;
        }

        LocalDate oldDate = reservation.getDate();
        LocalTime oldStart = reservation.getStartTime();
        LocalTime oldEnd = reservation.getEndTime();

        try {

            reservation.setSchedule(date, start, end);

            if (reservation.getStatus() == ReservationStatus.APPROVED
                    && checkScheduleConflict(reservation)) {

                reservation.setSchedule(
                        oldDate,
                        oldStart,
                        oldEnd
                );

                return false;
            }

            return true;

        } catch (IllegalArgumentException ex) {

            return false;
        }
    }

    // =====================================
    // TIME EXTENSION FEATURE
    // ADDITIONAL 1 HOUR AND 30 MINUTES
    // =====================================

    public boolean extendReservation(String reservationId) {

        Reservation reservation = findReservation(reservationId);

        // Check if reservation exists and is approved
        if (reservation == null
                || reservation.getStatus() != ReservationStatus.APPROVED
                || !isFacilityActive(reservation.getFacilityId())) {

            return false;
        }

        // Get original end time
        LocalTime oldEnd = reservation.getEndTime();

        // Add 90 minutes
        LocalTime newEnd = oldEnd.plusMinutes(90);

        // Prevent extension beyond midnight
        if (!newEnd.isAfter(oldEnd)) {
            return false;
        }

        // Check schedule conflict
        if (hasScheduleConflict(
                reservation.getFacilityId(),
                reservation.getDate(),
                reservation.getStartTime(),
                newEnd,
                reservation.getReservationId())) {

            return false;
        }

        // Update reservation end time
        reservation.setSchedule(
                reservation.getDate(),
                reservation.getStartTime(),
                newEnd
        );

        return true;
    }

    // =====================================
    // SORT RESERVATIONS (INSERTION SORT)
    // =====================================

    public void sortByDate() {

        for (int i = 1; i < reservations.size(); i++) {

            Reservation key = reservations.get(i);

            int j = i - 1;

            while (j >= 0 &&
                    compareReservations(reservations.get(j), key) > 0) {

                reservations.set(j + 1, reservations.get(j));

                j--;
            }

            reservations.set(j + 1, key);
        }
    }

    private int compareReservations(
            Reservation a, Reservation b) {

        int dateResult = a.getDate().compareTo(b.getDate());

        if (dateResult != 0) {
            return dateResult;
        }

        return a.getStartTime().compareTo(b.getStartTime());
    }

    // =====================================
    // DISPLAY METHODS
    // =====================================

    public void displayStudents() {

        for (Student student : students) {
            student.displayStudent();
        }
    }

    public void displayFacilities() {

        for (Facility facility : facilities) {
            facility.displayFacility();
        }
    }

    public void displayReservations() {

        for (Reservation reservation : reservations) {
            reservation.displayReservation();
        }
    }

    public void displayPendingReservations() {

        pendingQueue.displayQueue();
    }

    // =====================================
    // GETTERS
    // =====================================

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public ArrayList<Facility> getFacilities() {
        return new ArrayList<>(facilities);
    }

    public ArrayList<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }
}
