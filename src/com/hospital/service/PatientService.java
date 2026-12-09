package com.hospital.service;

import com.hospital.data.HospitalData;
import com.hospital.model.Patient;

import java.util.Optional;

public class PatientService {

    public Optional<Patient> findById(int id) {
        return Optional.ofNullable(HospitalData.PATIENTS.get(id));
    }
}
