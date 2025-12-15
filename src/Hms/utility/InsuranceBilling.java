package Hms.utility;

import java.util.Map;

public class InsuranceBilling extends BillingService {

    private final double coveragePercent; // e.g., 20.0 means insurer covers 20%

    public InsuranceBilling(Map<String, Double> rates, double coveragePercent) {
        super(rates);
        this.coveragePercent = coveragePercent;
    }

    @Override
    public double calculateBill(Patient p) {
        long days = p.calculateStayDays();
        double rate = getRateForWard(p.getWardName());
        double gross = days * rate;
        double covered = gross * (coveragePercent / 100.0);
        return gross - covered;
    }
}

