import allocation.AllocationService;
import discharge.DischargeService;
import java.util.Locale;
import java.util.Scanner;
import model.Patient;
import model.Severity;
import patient.PatientService;
import threading.AllocationWorker;
import threading.PatientThread;
import utils.PatientFileHandler;
import utils.PatientStreamService;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        PatientService service = new PatientService();
        AllocationService allocationService = new AllocationService();
        DischargeService dischargeService =
                new DischargeService(allocationService);

        for (Patient waitingPatient : service.getAllPatients()) {

            if ("WAITING".equalsIgnoreCase(waitingPatient.getStatus())) {

                allocationService.addPatient(waitingPatient);

                System.out.println(
                    waitingPatient.getName()
                    + " recovered from database and added to queue."
                );
            }
        }

        Thread worker = new Thread(
                new AllocationWorker(allocationService)
        );

        worker.setDaemon(true);
        worker.start();

        int choice = 0;

        do {

            System.out.println("\n================================");
            System.out.println("       URGENTIS HOSPITAL");
            System.out.println("      PATIENT MANAGEMENT");
            System.out.println("================================");

            System.out.println("1. Register New Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient by ID");
            System.out.println("4. Search Patients by Severity");
            System.out.println("5. Update Patient Status");
            System.out.println("6. Delete Patient");
            System.out.println("7. Discharge Patient");
            System.out.println("8. Exit");
            System.out.println("9. Patient Reports (Streams)");
            System.out.println("10. Export Patients to CSV");
            System.out.println("11. Backup CSV using Byte Streams");

            System.out.print("\nEnter your choice: ");

            try {

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    // REGISTER PATIENT
                    case 1:

                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Age: ");
                        int age = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter Gender: ");
                        String gender = sc.nextLine();

                        System.out.print(
                            "Enter Severity (CRITICAL/HIGH/MODERATE/LOW): "
                        );

                        Severity severity = Severity.valueOf(
                            sc.nextLine().trim().toUpperCase()
                        );

                        Patient p = service.registerPatient(
                            name, age, gender, severity
                        );

                        if (p != null) {

                            System.out.println(
                                "Patient ID: " + p.getPatientId()
                            );

                            // Start Patient Thread
                            Thread patientThread = new Thread(
                                new PatientThread(p, allocationService)
                            );

                            patientThread.start();
                        }

                        break;

                    // VIEW ALL PATIENTS
                    case 2:

                        System.out.println("\n--- ALL PATIENTS ---");

                        for (Patient patient : service.getAllPatients()) {

                            System.out.println(patient);
                            System.out.println("--------------------");
                        }

                        break;

                    // SEARCH PATIENT BY ID
                    case 3:

                        System.out.print("Enter Patient ID: ");

                        int searchId = Integer.parseInt(sc.nextLine());

                        Patient searched = service.getPatientById(searchId);

                        if (searched != null) {
                            System.out.println(searched);
                        } else {
                            System.out.println("Patient Not Found!");
                        }

                        break;

                    // SEARCH PATIENTS BY SEVERITY
                    case 4:

                        System.out.print(
                            "Enter Severity (CRITICAL/HIGH/MODERATE/LOW): "
                        );
                        Severity searchSeverity = Severity.valueOf(
                            sc.nextLine().trim().toUpperCase(Locale.ROOT)
                        );
                        boolean found = false;

                        for (Patient patient : service.getAllPatients()) {
                            if (patient.getSeverity() == searchSeverity) {
                                System.out.println(
                                    "Patient ID: " + patient.getPatientId()
                                    + "\nName: " + patient.getName()
                                    + "\nAge: " + patient.getAge()
                                    + "\nGender: " + patient.getGender()
                                    + "\nSeverity: " + patient.getSeverity()
                                    + "\nCurrent Status: " + patient.getStatus()
                                );
                                System.out.println("--------------------");
                                found = true;
                            }
                        }

                        if (!found) {
                            System.out.println(
                                "No patients found with this severity."
                            );
                        }

                        break;

                    // UPDATE PATIENT STATUS
                    case 5:

                        System.out.print("Enter Patient ID: ");

                        int updateId = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter New Status: ");

                        String status = sc.nextLine();

                        boolean updated = service.updatePatientStatus(
                            updateId, status
                        );

                        System.out.println(
                            updated ? "Status Updated!" : "Update Failed!"
                        );

                        break;

                    // DELETE PATIENT
                    case 6:

                        System.out.print("Enter Patient ID: ");

                        int deleteId = Integer.parseInt(sc.nextLine());

                        boolean deleted = service.deletePatient(deleteId);

                        System.out.println(
                            deleted ? "Patient Deleted!" : "Patient Not Found!"
                        );

                        break;

                    // DISCHARGE PATIENT
                    case 7:

                        System.out.print("Enter Patient ID: ");

                        int dischargeId = Integer.parseInt(sc.nextLine());

                        boolean discharged =
                            dischargeService.dischargePatient(dischargeId);

                        if (discharged) {
                            System.out.println(
                                "Discharge Process Completed Successfully!"
                            );
                        } else {
                            System.out.println(
                                "Patient Discharge Failed!"
                            );
                        }

                        break;

                    // EXIT
                    case 8:

                        System.out.println(
                            "Thank you for using URGENTIS!"
                        );

                        break;

                    // PATIENT REPORTS
                    case 9:

                        new PatientStreamService().showReports(
                            service.getAllPatients()
                        );
                        break;

                    // EXPORT PATIENTS TO CSV
                    case 10:

                        new PatientFileHandler(service).exportPatients();
                        break;

                    // BACK UP PATIENT CSV USING BYTE STREAMS
                    case 11:

                        new PatientFileHandler(service)
                            .backupCsvUsingByteStreams();
                        break;

                    default:

                        System.out.println("Invalid Choice! Try Again.");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid Input: " + e.getMessage());

            } catch (Exception e) {

                System.out.println(
                    "Something went wrong: " + e.getMessage()
                );
            }

        } while (choice != 8);

        sc.close();
    }
}