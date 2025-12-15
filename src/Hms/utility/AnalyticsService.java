package Hms.utility;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {

    public static double calculateAverageStay(List<Patient> patients) {
        List<Long> stays = patients.stream()
                .filter(p -> p.getDischargeDate() != null)
                .map(Patient::calculateStayDays)
                .collect(Collectors.toList());
        if (stays.isEmpty()) return 0.0;
        double sum = stays.stream().mapToDouble(Long::doubleValue).sum();
        return sum / stays.size();
    }

    public static Map<String, Integer> calculateWardStats(List<Patient> patients) {
        Map<String, Integer> map = new HashMap<>();
        for (Patient p : patients) {
            if (p.getDischargeDate() == null) {
                String ward = p.getWardName().toUpperCase();
                map.put(ward, map.getOrDefault(ward, 0) + 1);
            }
        }
        return map;
    }
}
