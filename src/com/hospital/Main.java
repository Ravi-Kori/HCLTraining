package com.hospital;

import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import com.hospital.service.ReportService;
import com.hospital.ui.HospitalMenu;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        var doctorService = new DoctorService();
        var patientService = new PatientService();
        var appointmentService = new AppointmentService(doctorService, patientService);
        var reportService = new ReportService(doctorService);

        try (var scanner = new Scanner(System.in)) {
            new HospitalMenu(scanner, doctorService, patientService, appointmentService, reportService).run();
        }
    }
}
