package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.BookingResult;
import com.hospital.model.Status;
import com.hospital.util.Formats;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class AppointmentService {

    public enum CancelResult { CANCELLED, NOT_FOUND, ALREADY_CANCELLED }

    private final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(5000);
    private final Supplier<Integer> nextId = idCounter::incrementAndGet;

    private final DoctorService doctorService;
    private final PatientService patientService;

    public AppointmentService(DoctorService doctorService, PatientService patientService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public BookingResult book(int patientId, int doctorId, LocalDate date, LocalTime time) {
        var patient = patientService.findById(patientId);
        if (patient.isEmpty()) {
            return new BookingResult.Rejected("Invalid Patient ID: " + patientId);
        }
        var doctor = doctorService.findById(doctorId);
        if (doctor.isEmpty()) {
            return new BookingResult.Rejected("Invalid Doctor ID: " + doctorId);
        }
        if (date.isBefore(LocalDate.now())) {
            return new BookingResult.Rejected("Appointment date cannot be in the past.");
        }

        boolean slotTaken = appointments.values().stream().anyMatch(a ->
                a.status() == Status.BOOKED
                        && a.doctorId() == doctorId
                        && a.date().equals(date)
                        && a.time().equals(time));
        if (slotTaken) {
            return new BookingResult.Rejected(doctor.get().name() + " is already booked on "
                    + date.format(Formats.DATE_FMT) + " at " + time.format(Formats.TIME_FMT) + ".");
        }

        var d = doctor.get();
        var appointment = new Appointment(nextId.get(), patientId, doctorId,
                patient.get().name(), d.name(), date, time, d.fee(), Status.BOOKED);
        appointments.put(appointment.id(), appointment);
        return new BookingResult.Booked(appointment);
    }

    public Optional<Appointment> findById(int id) {
        return Optional.ofNullable(appointments.get(id));
    }

    public CancelResult cancel(int id) {
        var found = appointments.get(id);
        if (found == null) {
            return CancelResult.NOT_FOUND;
        }
        if (found.status() == Status.CANCELLED) {
            return CancelResult.ALREADY_CANCELLED;
        }
        appointments.put(id, found.withStatus(Status.CANCELLED));
        return CancelResult.CANCELLED;
    }

    /** Immutable snapshot, safe to hand to other threads. */
    public List<Appointment> findAll() {
        return List.copyOf(appointments.values());
    }

    public List<Appointment> findToday() {
        var today = LocalDate.now();
        return appointments.values().stream()
                .filter(a -> a.date().equals(today) && a.status() == Status.BOOKED)
                .sorted(Comparator.comparing(Appointment::time))
                .toList();
    }
}
