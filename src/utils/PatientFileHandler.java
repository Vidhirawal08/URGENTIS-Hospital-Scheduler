package utils;

import model.Patient;
import model.Severity;
import patient.PatientService;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class PatientFileHandler {

    private static final String FILE_NAME = "patients.csv";
    private static final String BACKUP_FILE_NAME = "patients_backup.csv";
    private static final String HEADER =
            "patient_id,name,age,gender,severity,status";

    private final PatientService patientService;

    public PatientFileHandler(PatientService patientService) {
        this.patientService = patientService;
    }

    public boolean exportPatients() {
        ArrayList<Patient> patients = patientService.getAllPatients();

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_NAME))) {
            writer.write(HEADER);
            writer.newLine();

            for (Patient patient : patients) {
                writer.write(patient.getPatientId() + ","
                        + csvField(patient.getName()) + ","
                        + patient.getAge() + ","
                        + csvField(patient.getGender()) + ","
                        + csvField(patient.getSeverity().name()) + ","
                        + csvField(patient.getStatus()));
                writer.newLine();
            }

            System.out.println("Patient records exported to " + FILE_NAME);
            return true;
        } catch (IOException e) {
            System.out.println("Could not export patient records: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean backupCsvUsingByteStreams() {
        byte[] buffer = new byte[4096];

        try (FileInputStream input = new FileInputStream(FILE_NAME);
             FileOutputStream output = new FileOutputStream(BACKUP_FILE_NAME)) {
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            System.out.println("CSV backup created at " + BACKUP_FILE_NAME);
            return true;
        } catch (IOException e) {
            System.out.println("Could not back up patient records: "
                    + e.getMessage());
            return false;
        }
    }

    public ArrayList<Patient> importPatients() {
        ArrayList<Patient> importedPatients = new ArrayList<>();
        Set<Integer> patientIds = new HashSet<>();

        for (Patient patient : patientService.getAllPatients()) {
            patientIds.add(patient.getPatientId());
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(FILE_NAME))) {
            String header = reader.readLine();
            if (header == null || !HEADER.equalsIgnoreCase(header.trim())) {
                System.out.println("Invalid or missing CSV header in "
                        + FILE_NAME);
                return importedPatients;
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    ArrayList<String> fields = parseCsvLine(line);
                    if (fields.size() != 6) {
                        throw new IllegalArgumentException(
                                "Expected 6 columns");
                    }

                    int patientId = Integer.parseInt(fields.get(0).trim());
                    String name = fields.get(1).trim();
                    int age = Integer.parseInt(fields.get(2).trim());
                    String gender = fields.get(3).trim();
                    Severity severity = Severity.valueOf(
                            fields.get(4).trim().toUpperCase());
                    String status = fields.get(5).trim().toUpperCase();

                    if (patientId <= 0) {
                        throw new IllegalArgumentException(
                                "Patient ID must be positive");
                    }
                    if (name.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Patient name cannot be empty");
                    }
                    if (age <= 0 || age > 120) {
                        throw new IllegalArgumentException(
                                "Patient age must be between 1 and 120");
                    }
                    if (gender.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Gender cannot be empty");
                    }
                    if (!status.equals("WAITING")
                            && !status.equals("ALLOCATED")
                            && !status.equals("DISCHARGED")) {
                        throw new IllegalArgumentException(
                                "Invalid patient status");
                    }
                    if (!patientIds.add(patientId)) {
                        throw new IllegalArgumentException(
                                "Duplicate patient ID: " + patientId);
                    }

                    Patient patient = new Patient(
                            patientId, name, age, gender, severity);
                    patient.setStatus(status);
                    importedPatients.add(patient);
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping invalid CSV row "
                            + lineNumber + ": " + e.getMessage());
                }
            }

            System.out.println("Imported " + importedPatients.size()
                    + " valid patient record(s) into memory only.");
        } catch (IOException e) {
            System.out.println("Could not import patient records: "
                    + e.getMessage());
        }

        return importedPatients;
    }

    private String csvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);

            if (insideQuotes) {
                if (character == '"') {
                    if (i + 1 < line.length()
                            && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(character);
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (character == '"' && field.length() == 0
                    && !quoteClosed) {
                insideQuotes = true;
            } else if (quoteClosed && character != ' ') {
                throw new IllegalArgumentException(
                        "Unexpected text after a quoted value");
            } else if (!quoteClosed) {
                field.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Unclosed quoted value");
        }

        fields.add(field.toString());
        return fields;
    }
}
