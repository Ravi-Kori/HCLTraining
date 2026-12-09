package com.hospital.data;

import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import java.util.List;
import java.util.Map;

/** Predefined hospital records. */
public final class HospitalData {

    public static final List<Doctor> DOCTORS = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700));

    public static final Map<Integer, Patient> PATIENTS = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Sneha"),
            203, new Patient(203, "Anita"),
            204, new Patient(204, "Vikram"),
            205, new Patient(205, "Pooja"));

    private HospitalData() {}
}
