package org.example.service;

import org.example.model.Patient;
import org.example.model.TriageGroup;
import org.example.repository.PostgresPatientsRepository;

import java.util.*;

public class PatientService {
    public Map<TriageGroup, List<Patient>> getPatientsByTriageGroup() {
        Map<TriageGroup, List<Patient>> grouped = new EnumMap<>(TriageGroup.class);
        for (Patient p : PostgresPatientsRepository.findAll()) {
            grouped.computeIfAbsent(p.getTriageGroup(), k -> new ArrayList<>()).add(p);
        }
        return grouped;
    }

    public long getNextId() {
        List<Patient> all = PostgresPatientsRepository.findAll();
        if (all.isEmpty()) return 1;

        long maxId = 0;
        for (Patient p : all) {
            if (p.getId() > maxId) maxId = p.getId();
        }
        return maxId + 1;
    }

    public void add(Patient patient) {
        PostgresPatientsRepository.savePatient(patient); // Сохраняем в БД
    }

    public Patient findById(long id) {
        return PostgresPatientsRepository.findAll().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Patient> getAllSortedByName() {
        List<Patient> sorted = PostgresPatientsRepository.findAll();
        Collections.sort(sorted);
        return sorted;
    }
    public void updatePatient(Patient p) {
        PostgresPatientsRepository.savePatient(p);
    }
}