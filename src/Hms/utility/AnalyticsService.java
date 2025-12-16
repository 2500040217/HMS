package Hms.utility;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {

    /**
     * Calculates average stay length (in days)
     * Uses Java Streams
     */
    public static double calculateAverageStay(List<Patient> patients) {

        return patients.stream()
                .filter(p -> p.getDischargeDate() != null) // discharged patients
                .mapToLong(Patient::calculateStayDays)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates ward-wise occupancy count
     * Uses Java Streams
     */
    public static Map<String, Long> calculateWardStats(List<Patient> patients) {

        return patients.stream()
                .filter(p -> p.getDischargeDate() == null) // currently admitted
                .collect(Collectors.groupingBy(
                        p -> p.getWardName().toUpperCase(),
                        Collectors.counting()
                ));
    }

    /**
     * Calculates overall occupancy percentage
     * Uses Java Streams
     */
    public static double calculateOccupancyPercentage(
            List<Patient> patients, int totalBeds) {

        long admittedCount = patients.stream()
                .filter(p -> p.getDischargeDate() == null)
                .count();

        if (totalBeds == 0) return 0.0;

        return (admittedCount * 100.0) / totalBeds;
    }
}
