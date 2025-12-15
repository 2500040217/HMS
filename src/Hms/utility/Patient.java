package Hms.utility;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Patient extends Person {
    private String patientId;
    private String disease;
    private String doctorAssigned;
    private LocalDate admissionDate;
    private LocalDate dischargeDate; // null if still admitted
    private String wardName;

    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE;

    public Patient() {}

    public Patient(String patientId, String name, int age, String gender,
                   String disease, String doctorAssigned, LocalDate admissionDate, String wardName) {
        super(name, age, gender);
        this.patientId = patientId;
        this.disease = disease;
        this.doctorAssigned = doctorAssigned;
        this.admissionDate = admissionDate;
        this.wardName = wardName;
    }

    public String getPatientId() { return patientId; }
    public String getDisease() { return disease; }
    public String getDoctorAssigned() { return doctorAssigned; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public LocalDate getDischargeDate() { return dischargeDate; }
    public String getWardName() { return wardName; }

    public void setDischargeDate(LocalDate d) { this.dischargeDate = d; }

    public long calculateStayDays() {
        LocalDate end = (dischargeDate == null) ? LocalDate.now() : dischargeDate;
        return java.time.temporal.ChronoUnit.DAYS.between(admissionDate, end) + 1;
    }

    public String toCsvRow() {
        String disc = dischargeDate == null ? "" : dischargeDate.format(F);
        return String.join(",", patientId, getName(), String.valueOf(getAge()), getGender(),
                disease, doctorAssigned, admissionDate.format(F), disc, wardName);
    }

    public static Patient fromCsvRow(String row) {
        String[] p = row.split(",", -1);
        // id,name,age,gender,disease,doctor,admission,discharge,ward
        Patient patient = new Patient();
        patient.patientId = p[0];
        patient.setName(p[1]);
        patient.setAge(Integer.parseInt(p[2]));
        patient.setGender(p[3]);
        patient.disease = p[4];
        patient.doctorAssigned = p[5];
        patient.admissionDate = LocalDate.parse(p[6]);
        patient.dischargeDate = p[7].trim().isEmpty() ? null : LocalDate.parse(p[7]);
        patient.wardName = p.length > 8 ? p[8] : "";
        return patient;
    }

    @Override
    public String toString() {
        return String.format("Patient[id=%s, name=%s, age=%d, ward=%s, admitted=%s, discharged=%s]",
                patientId, getName(), getAge(), wardName,
                admissionDate, dischargeDate == null ? "N/A" : dischargeDate.toString());
    }
}
