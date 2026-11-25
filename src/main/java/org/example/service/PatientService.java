package org.example.service;

import org.example.model.Patient;
import org.example.model.TriageGroup;
import org.example.repository.PostgresPatientsRepository;

import java.util.*;

public class PatientService {
    // Убрали List и Map, теперь данные только в БД

    public Map<TriageGroup, List<Patient>> getPatientsByTriageGroup() {
        Map<TriageGroup, List<Patient>> grouped = new EnumMap<>(TriageGroup.class);
        for (Patient p : PostgresPatientsRepository.findAll()) { // Читаем из БД
            grouped.computeIfAbsent(p.getTriageGroup(), k -> new ArrayList<>()).add(p);
        }
        return grouped;
    }

    public long getNextId() {
        // Находим максимальный ID в базе и прибавляем 1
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
        // Ищем в списке, полученном из БД
        return PostgresPatientsRepository.findAll().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Patient> getAllSortedByName() {
        List<Patient> sorted = PostgresPatientsRepository.findAll();
        Collections.sort(sorted); // Использует compareTo из Patient
        return sorted;
    }

    public List<Patient> getAll() {
        return PostgresPatientsRepository.findAll();
    }

    public void updatePatient(Patient p) {
        PostgresPatientsRepository.savePatient(p);
    }
}