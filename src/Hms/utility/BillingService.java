package Hms.utility;

import java.util.Map;

public abstract class BillingService {
    protected final Map<String, Double> rates; // ward -> rate per day

    public BillingService(Map<String, Double> rates) {
        this.rates = rates;
    }

    public abstract double calculateBill(Patient p);

    protected double getRateForWard(String ward) {
        return rates.getOrDefault(ward.toUpperCase(), 0.0);
    }
}
