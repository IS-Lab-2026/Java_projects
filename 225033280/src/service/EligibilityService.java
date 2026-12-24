/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author Gueest
 */
import java.time.LocalDate;
public class EligibilityService {
    public static LocalDate nextEligibleDate(LocalDate lastDonation, int minIntervalDays) {
        if (lastDonation == null) return LocalDate.now();
        return lastDonation.plusDays(minIntervalDays);
    }

    public static boolean isEligible(LocalDate lastDonation, int minIntervalDays) {
        return !LocalDate.now().isBefore(nextEligibleDate(lastDonation, minIntervalDays));
    }

    public static String evaluateScreening(double weightKg, double hb, int sys, int dia, boolean qPassed) {
        if (!qPassed) return "DEFERRED:Failed health questionnaire";
        if (weightKg < 50.0) return "DEFERRED:Weight below 50 kg";
        if (hb < 12.5) return "DEFERRED:Hemoglobin below 12.5 g/dL";
        if (sys < 90 || sys > 180 || dia < 60 || dia > 100) return "DEFERRED:Blood pressure out of range";
        return "ACCEPTED:";
    }
}
