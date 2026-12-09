package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(int id, int patientId, int doctorId, String patientName,
                          String doctorName, LocalDate date, LocalTime time,
                          int fee, Status status) {

    /** Records are immutable, so a status change returns a modified copy. */
    public Appointment withStatus(Status newStatus) {
        return new Appointment(id, patientId, doctorId, patientName, doctorName,
                date, time, fee, newStatus);
    }
}
