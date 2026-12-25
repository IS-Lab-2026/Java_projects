/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author Gueest
 */
import java.util.List;
public class CompatibilityService {
    public static List<String> compatibleRedCellSources(String recipientGroup) {
        return switch (recipientGroup) {
            case "O-"  -> List.of("O-");
            case "O+"  -> List.of("O+", "O-");
            case "A-"  -> List.of("A-", "O-");
            case "A+"  -> List.of("A+", "A-", "O+", "O-");
            case "B-"  -> List.of("B-", "O-");
            case "B+"  -> List.of("B+", "B-", "O+", "O-");
            case "AB-" -> List.of("AB-", "A-", "B-", "O-");
            case "AB+" -> List.of("AB+", "AB-", "A+", "A-", "B+", "B-", "O+", "O-");
            default    -> List.of(recipientGroup);
        };
    }
}
