package utils;

import model.Patient;
import model.Severity;
import java.util.Comparator;
import java.util.List;

public class PatientStreamService {

    public void showReports(List<Patient> patients) {
        System.out.println("\n--- CRITICAL PATIENTS (filter) ---");
        patients.stream()
                .filter(patient -> patient.getSeverity() == Severity.CRITICAL)
                .forEach(patient -> System.out.println(patient.getName()));

        System.out.println("\n--- PATIENT NAMES (map) ---");
        patients.stream()
                .map(Patient::getName)
                .forEach(System.out::println);

        System.out.println("\n--- PATIENTS SORTED BY AGE (sorted) ---");
        patients.stream()
                .sorted(Comparator.comparingInt(Patient::getAge))
                .forEach(patient -> System.out.println(
                        patient.getName() + " - " + patient.getAge()
                ));

        System.out.println("\n--- UNIQUE PATIENT NAMES (distinct) ---");
        patients.stream()
                .map(Patient::getName)
                .distinct()
                .forEach(System.out::println);

        System.out.println("\n--- FIRST 5 PATIENTS (limit) ---");
        patients.stream()
                .limit(5)
                .forEach(patient -> System.out.println(patient.getName()));

        System.out.println("\n--- PATIENTS AFTER SKIPPING FIRST 2 (skip) ---");
        patients.stream()
                .skip(2)
                .forEach(patient -> System.out.println(patient.getName()));
    }

}
