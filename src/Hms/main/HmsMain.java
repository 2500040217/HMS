package Hms.main;

import Hms.utility.PatientService;
import Hms.utility.FileIO;
import Hms.utility.BedAlertService;
import Hms.utility.Ward;
import Hms.utility.Patient;
import Hms.utility.StandardBilling;
import Hms.utility.InsuranceBilling;
import Hms.utility.AnalyticsService;
import Hms.exceptions.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class HmsMain {

    private final PatientService patientService;
    private final FileIO fileIO;
    private final BedAlertService alertService;
    private final Scanner scanner = new Scanner(System.in);

    public HmsMain() {
        this.fileIO = new FileIO("PATIENT.csv", "rates.cfg", "billing.txt");

        List<Ward> wards = fileIO.loadWardsOrDefault();
        this.patientService = new PatientService(wards, fileIO.loadPatients());
        System.out.println("Patients loaded: " + patientService.listAllPatients().size());

        this.alertService = new BedAlertService("bed_alerts.log");

        this.patientService.setBedAlertService(alertService);
    }

    public static void main(String[] args) {
    	System.out.println("HMS STARTED");

        HmsMain app = new HmsMain();
        app.run();
    }

    public void run() {
        boolean running = true;

        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1": admit(); break;
                    case "2": discharge(); break;
                    case "3": listPatients(); break;
                    case "4": analytics(); break;
                    case "5": saveAndExit(); running = false; break;
                    default:
                        System.out.println("Invalid choice, try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void displayMenu() {
        System.out.println("\n=== HMS MENU ===");
        System.out.println("1. Admit Patient");
        System.out.println("2. Discharge Patient");
        System.out.println("3. List Patients");
        System.out.println("4. Analytics");
        System.out.println("5. Save and Exit");
        System.out.print("Enter choice: ");
    }

    private void admit() throws BedUnavailableException, IOException {
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Gender: ");
        String gender = scanner.nextLine().trim();

        System.out.print("Disease: ");
        String Disease = scanner.nextLine().trim();

        System.out.print("Doctor Assigned: ");
        String doctor = scanner.nextLine().trim();

        System.out.print("Ward (GENERAL/ICU/PRIVATE): ");
        String wardName = scanner.nextLine().trim().toUpperCase();

        patientService.admitPatient(id, name, age, gender, Disease, doctor, wardName);
        fileIO.savePatients(patientService.listAllPatients());
        
        System.out.println("Patient admitted successfully!");
    }

    private void discharge() throws PatientNotFoundException, InvalidPatientStateException, IOException {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Discharge Date (YYYY-MM-DD): ");
        LocalDate discDate = LocalDate.parse(scanner.nextLine().trim());

        System.out.print("Billing Type (1 = Standard, 2 = Insurance): ");
        String type = scanner.nextLine().trim();

        double bill;

        if (type.equals("2")) {
            System.out.print("Insurance Coverage Percent: ");
            double cov = Double.parseDouble(scanner.nextLine().trim());
            bill = patientService.dischargePatientWithInsurance(id, discDate, cov, fileIO);
        } else {
            bill = patientService.dischargePatientStandard(id, discDate, fileIO);
        }

        System.out.println("Patient discharged!");
        System.out.println("Final bill: " + bill);
    }


    private void listPatients() {
        List<Patient> list = patientService.listAllPatients();

        if (list.isEmpty()) {
            System.out.println("No patients found.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private void analytics() {

        System.out.println("\n===== HOSPITAL ANALYTICS =====");

        // ARRAY-BASED WARD ALLOCATION (PROOF)
        System.out.println("Ward Allocation (Array Based):");
        for (int i = 0; i < Ward.WARD_NAMES.length; i++) {
            System.out.println(
                Ward.WARD_NAMES[i] + " : Total Beds = " + Ward.WARD_CAPACITY[i]
            );
        }

        System.out.println("--------------------------------");

        // STREAM-BASED ANALYTICS
        System.out.println("Average Stay (days): " +
            AnalyticsService.calculateAverageStay(
                patientService.listAllPatients()));

        System.out.println("Ward Stats (Admitted Patients): " +
            AnalyticsService.calculateWardStats(
                patientService.listAllPatients()));

        System.out.println("================================\n");
    }


    private void saveAndExit() {
        try {
            fileIO.savePatients(patientService.listAllPatients());
            System.out.println("Files saved. Exiting...");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }
}

