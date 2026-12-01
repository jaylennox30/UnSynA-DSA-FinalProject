package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
    private final String reservationId;
    private final String studentId;
    private final String facilityId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private ReservationStatus status;

    public Reservation(String reservationId, String studentId, String facilityId,
                       LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (isBlank(reservationId) || isBlank(studentId) || isBlank(facilityId)) {
            throw new IllegalArgumentException("Reservation, student, and facility IDs are required.");
        }
        validateSchedule(date, startTime, endTime);
        this.reservationId = reservationId.trim();
        this.studentId = studentId.trim();
        this.facilityId = facilityId.trim();
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = ReservationStatus.PENDING;
    }

    private static boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }

    private static void validateSchedule(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Invalid reservation schedule.");
        }
    }

    public String getReservationId() { return reservationId; }
    public String getStudentId() { return studentId; }
    public String getFacilityId() { return facilityId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) {
        if (status == null) throw new IllegalArgumentException("Status cannot be null.");
        this.status = status;
    }
    public void setSchedule(LocalDate date, LocalTime startTime, LocalTime endTime) {
        validateSchedule(date, startTime, endTime);
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    public void displayReservation() {
        System.out.println(reservationId + " | " + studentId + " | " + facilityId + " | "
                + date + " " + startTime + "-" + endTime + " | " + status);
    }
}
