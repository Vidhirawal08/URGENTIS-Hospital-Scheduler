package utils;

import java.io.FileReader;
import java.io.IOException;
import java.io.StreamTokenizer;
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

    public void readPatientTokens() {
        System.out.println("\n--- PATIENT CSV TOKENS ---");

        try (FileReader reader = new FileReader("patients.csv")) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);
            tokenizer.wordChars('_', '_');

            int tokenType;
            while ((tokenType = tokenizer.nextToken())
                    != StreamTokenizer.TT_EOF) {
                if (tokenType == StreamTokenizer.TT_WORD) {
                    System.out.println("WORD: " + tokenizer.sval);
                } else if (tokenType == StreamTokenizer.TT_NUMBER) {
                    System.out.println("NUMBER: " + tokenizer.nval);
                } else if (tokenType == '"' || tokenType == '\'') {
                    System.out.println("TEXT: " + tokenizer.sval);
                } else {
                    System.out.println("SYMBOL: " + (char) tokenType);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read patient CSV tokens: "
                    + e.getMessage());
        }
    }
}
