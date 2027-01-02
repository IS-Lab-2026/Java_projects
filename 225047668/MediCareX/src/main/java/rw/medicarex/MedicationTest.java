
package rw.medicarex;

import rw.medicarex.controller.MedicationController;
import rw.medicarex.model.entity.Medication;

public class MedicationTest {

    public static void main(String[] args) {

        MedicationController controller =
                new MedicationController();

        Medication medication = new Medication(
                1,
                "Paracetamol",
                "Take according to prescribed instructions",
                2,
                1,
                30,
                5
        );

        String result =
                controller.registerMedication(medication);

        System.out.println(result);
    }
}