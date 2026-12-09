package com.hospital.ui;

import com.hospital.model.Appointment;
import com.hospital.model.BookingResult;
import com.hospital.model.Doctor;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import com.hospital.service.ReportService;
import com.hospital.util.Formats;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import static com.hospital.util.InputUtil.parseInt;
import static com.hospital.util.InputUtil.readLine;

public class HospitalMenu {

    private final Scanner in;
    private final DoctorService doctors;
    private final PatientService patients;
    private final AppointmentService appointments;
    private final ReportService reports;

    public HospitalMenu(Scanner in, DoctorService doctors, PatientService patients,
                        AppointmentService appointments, ReportService reports) {
        this.in = in;
        this.doctors = doctors;
        this.patients = patients;
        this.appointments = appointments;
        this.reports = reports;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            switch (readLine(in)) {
                case "1" -> displayDoctors();
                case "2" -> searchDoctorBySpecialization();
                case "3" -> searchPatientById();
                case "4" -> bookAppointment();
                case "5" -> displayAllAppointments();
                case "6" -> searchAppointmentById();
                case "7" -> cancelAppointment();
                case "8" -> displayTodaysAppointments();
                case "9" -> System.out.println(reports.buildHospitalReport(appointments.findAll()));
                case "10" -> generateAsyncReport();
                case "11" -> {
                    System.out.println("Thank you. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 11.");
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                =====================================
                HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit""");
        System.out.print("Enter Your Choice: ");
    }

    // ---------- Module 1 ----------
    private void displayDoctors() {
        System.out.print("View: 1) All  2) Fee above Rs.600  3) Sorted by fee : ");
        List<Doctor> result = switch (readLine(in)) {
            case "2" -> doctors.findFeeAbove600();
            case "3" -> doctors.sortedByFee();
            default -> doctors.findAll();
        };
        System.out.println("\n========== DOCTORS ==========");
        System.out.printf("%-5s %-12s %-15s %s%n", "ID", "Name", "Specialization", "Fee");
        result.forEach(DoctorService.PRINT_DOCTOR);
    }

    private void searchDoctorBySpecialization() {
        System.out.print("Enter Specialization: ");
        var spec = readLine(in);
        if (spec.isBlank()) {
            System.out.println("Specialization cannot be empty.");
            return;
        }
        var matches = doctors.findBySpecialization(spec);
        if (matches.isEmpty()) {
            System.out.println("No doctors found for specialization: " + spec);
        } else {
            matches.forEach(DoctorService.PRINT_DOCTOR);
        }
    }

    private void searchPatientById() {
        System.out.print("Enter Patient ID: ");
        parseInt(readLine(in))
                .flatMap(patients::findById)
                .ifPresentOrElse(
                        p -> System.out.println("Patient ID: " + p.id() + " | Name: " + p.name()),
                        () -> System.out.println("Patient not found."));
    }

    // ---------- Module 2 ----------
    private void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        System.out.print("Enter Patient ID: ");
        var patientId = parseInt(readLine(in));
        System.out.print("Enter Doctor ID: ");
        var doctorId = parseInt(readLine(in));
        System.out.print("Enter Date (yyyy-MM-dd): ");
        var dateText = readLine(in);
        System.out.print("Enter Time (HH:mm): ");
        var timeText = readLine(in);

        if (patientId.isEmpty() || doctorId.isEmpty() || dateText.isBlank() || timeText.isBlank()) {
            System.out.println("Booking failed: all inputs are required and IDs must be numbers.");
            return;
        }
        try {
            var result = appointments.book(patientId.get(), doctorId.get(),
                    LocalDate.parse(dateText), LocalTime.parse(timeText));

            if (result instanceof BookingResult.Booked booked) {
                System.out.println("\n========== CONFIRMATION ==========");
                printAppointment(booked.appointment());
                System.out.println("Appointment booked successfully!");
            } else if (result instanceof BookingResult.Rejected rejected) {
                System.out.println("Booking failed: " + rejected.reason());
            }
        } catch (DateTimeParseException e) {
            System.out.println("Booking failed: invalid date/time format. Use yyyy-MM-dd and HH:mm.");
        }
    }

    private void displayAllAppointments() {
        var all = appointments.findAll();
        if (all.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        System.out.println("\n========== ALL APPOINTMENTS ==========");
        all.forEach(this::printWithSeparator);
    }

    private void searchAppointmentById() {
        System.out.print("Enter Appointment ID: ");
        parseInt(readLine(in))
                .flatMap(appointments::findById)
                .ifPresentOrElse(this::printAppointment,
                        () -> System.out.println("Appointment not found."));
    }

    private void cancelAppointment() {
        System.out.print("Enter Appointment ID to cancel: ");
        var id = parseInt(readLine(in));
        if (id.isEmpty()) {
            System.out.println("Appointment not found.");
            return;
        }
        String message = switch (appointments.cancel(id.get())) {
            case CANCELLED -> "Appointment " + id.get() + " cancelled successfully.";
            case NOT_FOUND -> "Appointment not found.";
            case ALREADY_CANCELLED -> "Appointment is already cancelled.";
        };
        System.out.println(message);
    }

    private void displayTodaysAppointments() {
        var todays = appointments.findToday();
        if (todays.isEmpty()) {
            System.out.println("No appointments scheduled for today.");
            return;
        }
        System.out.println("\n========== TODAY'S APPOINTMENTS (" + LocalDate.now().format(Formats.DATE_FMT) + ") ==========");
        todays.forEach(this::printWithSeparator);
    }

    // ---------- Module 3 ----------
    private void generateAsyncReport() {
        reports.generateAsyncReport(appointments.findAll())
                .thenAccept(System.out::println)
                .join();
    }

    // ---------- printing ----------
    private void printWithSeparator(Appointment a) {
        printAppointment(a);
        System.out.println("--------------------------------------");
    }

    private void printAppointment(Appointment a) {
        System.out.println("Appointment ID  : " + a.id());
        System.out.println("Patient Name    : " + a.patientName());
        System.out.println("Doctor Name     : " + a.doctorName());
        System.out.println("Appointment     : " + a.date().format(Formats.DATE_FMT));
        System.out.println("Time            : " + a.time().format(Formats.TIME_FMT));
        System.out.println("Consultation Fee: Rs." + a.fee());
        System.out.println("Status          : " + a.status());
    }
}
