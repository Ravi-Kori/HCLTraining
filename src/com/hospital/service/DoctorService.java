package com.hospital.service;

import com.hospital.data.HospitalData;
import com.hospital.model.Doctor;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class DoctorService {

    public static final Predicate<Doctor> FEE_ABOVE_600 = d -> d.fee() > 600;

    public static final Function<Doctor, String> DOCTOR_LINE = d ->
            String.format("%-5d %-12s %-15s Rs.%d", d.id(), d.name(), d.specialization(), d.fee());

    public static final Consumer<Doctor> PRINT_DOCTOR = d -> System.out.println(DOCTOR_LINE.apply(d));

    public List<Doctor> findAll() {
        return HospitalData.DOCTORS;
    }

    public Optional<Doctor> findById(int id) {
        return findAll().stream().filter(d -> d.id() == id).findFirst();
    }

    public List<Doctor> findBySpecialization(String specialization) {
        return findAll().stream()
                .filter(d -> d.specialization().equalsIgnoreCase(specialization.strip()))
                .toList();
    }

    public List<Doctor> findFeeAbove600() {
        return findAll().stream().filter(FEE_ABOVE_600).toList();
    }

    public List<Doctor> sortedByFee() {
        return findAll().stream().sorted(Comparator.comparingInt(Doctor::fee)).toList();
    }
}
