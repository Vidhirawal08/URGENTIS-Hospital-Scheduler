package utils;

import model.Patient;
import patient.PatientService;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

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

    private String csvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
