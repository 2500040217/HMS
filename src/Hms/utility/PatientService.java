package Hms.utility;

import Hms.exceptions.BedUnavailableException;
import Hms.exceptions.InvalidPatientStateException;
import Hms.exceptions.PatientNotFoundException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class PatientService {

    private final Map<String, Patient> patientMap = new HashMap<>();
    private final Map<String, Ward> wardMap = new HashMap<>();
    private BedAlertService bedAlertService;

    // ---------------- CONSTRUCTOR ----------------
    public PatientService(List<Ward> wards, List<Patient> initialPatients) {

        // Load wards into map
        for (Ward w : wards) {
            wardMap.put(w.getWardName().toUpperCase(), w);
        }

        // Load existing patients from CSV
        if (initialPatients != null) {
            for (Patient p : initialPatients) {
                patientMap.put(p.getPatientId(), p);

                // If patient still admitted → occupy bed
                if (p.getDischargeDate() == null) {
                    Ward w = wardMap.get(p.getWardName().toUpperCase());
                    if (w != null && w.hasAvailableBeds()) {
                        w.occupyBed();
                    }
                }
            }
        }
    }

    // ------------- SET ALERT SERVICE -------------
    public void setBedAlertService(BedAlertService s) {
        this.bedAlertService = s;
    }

    // ---------------- ADMIT PATIENT ----------------
    public void admitPatient(String id, String name, int age, String gender,
                             String disease, String doctor, String wardName)
            throws BedUnavailableException {

        Ward ward = wardMap.get(wardName.toUpperCase());

        if (ward == null) {
            throw new BedUnavailableException("Ward not found: " + wardName);
        }

        if (!ward.hasAvailableBeds()) {
            throw new BedUnavailableException("No beds available in " + wardName);
        }

        // Occupy bed
        ward.occupyBed();

        // Create patient
        Patient p = new Patient(
                id, name, age, gender,
                disease, doctor,
                LocalDate.now(), wardName
        );

        patientMap.put(id, p);

        maybeAlert(ward);
    }

    // ----------- DISCHARGE (STANDARD BILLING) -----------
    public double dischargePatientStandard(String id, LocalDate discDate, FileIO fileIO)
            throws PatientNotFoundException, InvalidPatientStateException, IOException {

        Patient p = findPatient(id);

        if (p.getDischargeDate() != null)
            throw new InvalidPatientStateException("Patient already discharged.");

        // Set manually entered discharge date
        p.setDischargeDate(discDate);

        // Release bed
        Ward w = wardMap.get(p.getWardName().toUpperCase());
        if (w != null) {
            w.releaseBed();
        }

        // Billing
        StandardBilling billing = new StandardBilling(fileIO.loadRates());
        double amount = billing.calculateBill(p);

        fileIO.writeBilling(p, amount);
     

        maybeAlert(w);

        return amount;
    }


    // ----------- DISCHARGE (INSURANCE BILLING) -----------
    public double dischargePatientWithInsurance(String id, LocalDate discDate, double coveragePercent, FileIO fileIO)
            throws PatientNotFoundException, InvalidPatientStateException, IOException {

        Patient p = findPatient(id);

        if (p.getDischargeDate() != null)
            throw new InvalidPatientStateException("Patient already discharged.");

        p.setDischargeDate(discDate);

        Ward w = wardMap.get(p.getWardName().toUpperCase());
        if (w != null) {
            w.releaseBed();
        }

        InsuranceBilling billing = new InsuranceBilling(fileIO.loadRates(), coveragePercent);
        double amount = billing.calculateBill(p);

        fileIO.writeBilling(p, amount);
        


        maybeAlert(w);

        return amount;
    }

    // ---------------- LIST ALL PATIENTS ----------------
    public List<Patient> listAllPatients() {
        return new ArrayList<>(patientMap.values());
    }

    // ---------------- FIND PATIENT ----------------
    public Patient findPatient(String id) throws PatientNotFoundException {

        Patient p = patientMap.get(id);

        if (p == null) {
            throw new PatientNotFoundException("Patient not found: " + id);
        }

        return p;
    }

    // ---------------- ALERT CHECK ----------------
    private void maybeAlert(Ward ward) {

        if (ward == null || bedAlertService == null) return;

        double occupancy =
                (ward.getOccupiedBeds() * 100.0) / Math.max(1, ward.getTotalBeds());

        if (occupancy >= 90.0) {
            bedAlertService.updateAlert(
                    "High occupancy in " + ward.getWardName() + ": " + occupancy + "%"
            );
        }
    }
}
