package Hms.utility;


import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple file IO utility to read/write patients, rates and billing.
 * Expects CSV rows as:
 * id,name,age,gender,disease,doctor,admissionDate,dischargeDate,ward
 */
public class FileIO {
    private final Path patientPath;
    private final Path ratesPath;
    private final Path billingPath;

    public FileIO(String patientCsv, String ratesCfg, String billingTxt) {
        this.patientPath = Paths.get(patientCsv);
        this.ratesPath = Paths.get(ratesCfg);
        this.billingPath = Paths.get(billingTxt);
    }

    public List<Patient> loadPatients() {
        try {
            if (!Files.exists(patientPath)) return new ArrayList<>();
            List<String> lines = Files.readAllLines(patientPath);
            return lines.stream().filter(s -> !s.trim().isEmpty()).map(Patient::fromCsvRow).collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Failed to load patients: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void savePatients(List<Patient> patients) throws IOException {
        Files.createDirectories(patientPath.getParent() == null ? Paths.get(".") : patientPath.getParent());
        List<String> rows = patients.stream().map(Patient::toCsvRow).collect(Collectors.toList());
        Files.write(patientPath, rows, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public Map<String, Double> loadRates() {
        Map<String, Double> map = new HashMap<>();
        // default rates
        map.put("GENERAL", 1000.0);
        map.put("ICU", 5000.0);
        map.put("PRIVATE", 3000.0);
        if (!Files.exists(ratesPath)) return map;
        try {
            List<String> lines = Files.readAllLines(ratesPath);
            for (String l : lines) {
                String t = l.trim();
                if (t.isEmpty() || t.startsWith("#")) continue;
                String[] parts = t.split("=", 2);
                if (parts.length == 2) {
                    String k = parts[0].trim().toUpperCase();
                    double v = Double.parseDouble(parts[1].trim());
                    map.put(k, v);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read rates: " + e.getMessage());
        }
        return map;
    }

    public void writeBilling(Patient p, double amount) throws IOException {
        Files.createDirectories(Paths.get("bills"));

        String fileName = "bills/bill_" + p.getPatientId() + ".txt";

        String bill =
                "----------------------------------------\n" +
                "             HOSPITAL BILL\n" +
                "----------------------------------------\n" +
                "Patient ID       : " + p.getPatientId() + "\n" +
                "Name             : " + p.getName() + "\n" +
                "Age              : " + p.getAge() + "\n" +
                "Gender           : " + p.getGender() + "\n" +
                "Ward             : " + p.getWardName() + "\n" +
                "Disease          : " + p.getDisease() + "\n" +
                "Doctor Assigned  : " + p.getDoctorAssigned() + "\n" +
                "----------------------------------------\n" +
                "Admission Date   : " + p.getAdmissionDate() + "\n" +
                "Discharge Date   : " + p.getDischargeDate() + "\n" +
                "Total Stay Days  : " + p.calculateStayDays() + "\n" +
                "----------------------------------------\n" +
                "TOTAL BILL AMOUNT: ₹ " + amount + "\n" +
                "----------------------------------------\n" +
                "      Thank you. Get well soon!\n" +
                "----------------------------------------\n";

        Files.write(Paths.get(fileName), bill.getBytes(),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    


    public List<Ward> loadWardsOrDefault() {
        // for simplicity: create default wards. You can read configuration if needed.
        List<Ward> list = new ArrayList<>();
        list.add(new Ward("GENERAL", 50));
        list.add(new Ward("ICU", 10));
        list.add(new Ward("PRIVATE", 20));
        return list;
    }
}

