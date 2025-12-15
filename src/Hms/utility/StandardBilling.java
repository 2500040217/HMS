package Hms.utility;

import java.util.Map;
import Hms.utility.BillPdfGenerator;


public class StandardBilling extends BillingService {

    public StandardBilling(Map<String, Double> rates) {
        super(rates);
    }

    @Override
    public double calculateBill(Patient p) {

        long days = p.calculateStayDays();
        double rate = getRateForWard(p.getWardName());
        double total = days * rate;

        try {
            BillPdfGenerator.generateBill(p, days, total);
        } catch (Exception e) {
            System.out.println("PDF generation failed: " + e.getMessage());
        }

        return total;
    }
}