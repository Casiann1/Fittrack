package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.AminoAcid;
import com.fittrack.model.enums.CarbType;
import com.fittrack.model.enums.FatType;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.enums.Micronutrient;
import com.fittrack.model.enums.Nutrient;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.UserProfile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class NutrientTargetCalculator {

    public static final Set<Nutrient> UPPER_LIMIT_NUTRIENTS = Set.of(
            FatType.SATURATED,
            FatType.TRANS,
            FatType.CHOLESTEROL,
            CarbType.ADDED_SUGARS,
            Micronutrient.SODIUM
    );

    private NutrientTargetCalculator() {
    }

    public static NutrientProfile calculateTargets(
            UserProfile profile,
            double weightKg,
            double targetCalories) {
        if (profile == null || profile.getGender() == null) {
            throw new InvalidMeasurementException("Profilul si genul nu pot fi null.");
        }
        if (weightKg <= 0) {
            throw new InvalidMeasurementException("Greutatea trebuie sa fie pozitiva.");
        }
        if (targetCalories < 0) {
            throw new InvalidMeasurementException("Caloriile tinta nu pot fi negative.");
        }

        Map<Nutrient, Double> targets = new HashMap<>();
        boolean isFemale = profile.getGender() == Gender.FEMALE;
        int age = profile.getAge();

        // Carbohidrati & Fibre
        double fiberTotal = (targetCalories / 1000.0) * 14.0;
        targets.put(CarbType.FIBER_TOTAL, fiberTotal);
        targets.put(CarbType.FIBER_SOLUBLE, fiberTotal * 0.30);
        targets.put(CarbType.FIBER_INSOLUBLE, fiberTotal * 0.70);
        targets.put(CarbType.ADDED_SUGARS, (targetCalories * 0.10) / 4.0);

        // Grasimi & Acizi grasi
        targets.put(FatType.SATURATED, (targetCalories * 0.10) / 9.0);
        targets.put(FatType.TRANS, 0.0);
        targets.put(FatType.MONOUNSATURATED, (targetCalories * 0.12) / 9.0);
        targets.put(FatType.POLYUNSATURATED, (targetCalories * 0.08) / 9.0);

        double ala = isFemale ? 1.1 : 1.6;
        double epa = 0.25;
        double dha = 0.25;
        targets.put(FatType.ALA, ala);
        targets.put(FatType.EPA, epa);
        targets.put(FatType.DHA, dha);
        targets.put(FatType.OMEGA_3_TOTAL, ala + epa + dha);

        double linoleic = isFemale ? (age <= 50 ? 12.0 : 11.0) : (age <= 50 ? 17.0 : 14.0);
        targets.put(FatType.LINOLEIC_ACID, linoleic);
        targets.put(FatType.OMEGA_6_TOTAL, linoleic);
        targets.put(FatType.CHOLESTEROL, 300.0);

        // Vitamine
        targets.put(Micronutrient.VITAMIN_A, isFemale ? 700.0 : 900.0);
        targets.put(Micronutrient.VITAMIN_B1, isFemale ? 1.1 : 1.2);
        targets.put(Micronutrient.VITAMIN_B2, isFemale ? 1.1 : 1.3);
        targets.put(Micronutrient.VITAMIN_B3, isFemale ? 14.0 : 16.0);
        targets.put(Micronutrient.VITAMIN_B5, 5.0);
        targets.put(Micronutrient.VITAMIN_B6, age <= 50 ? 1.3 : (isFemale ? 1.5 : 1.7));
        targets.put(Micronutrient.VITAMIN_B7, 30.0);
        targets.put(Micronutrient.VITAMIN_B9, 400.0);
        targets.put(Micronutrient.VITAMIN_B12, 2.4);
        targets.put(Micronutrient.CHOLINE, isFemale ? 425.0 : 550.0);
        targets.put(Micronutrient.VITAMIN_C, isFemale ? 75.0 : 90.0);
        targets.put(Micronutrient.VITAMIN_D, 15.0);
        targets.put(Micronutrient.VITAMIN_E, 15.0);
        targets.put(Micronutrient.VITAMIN_K, isFemale ? 90.0 : 120.0);

        // Minerale
        targets.put(Micronutrient.CALCIUM, 1000.0);
        targets.put(Micronutrient.CHLORIDE, 2300.0);
        targets.put(Micronutrient.CHROMIUM, isFemale ? 25.0 : 35.0);
        targets.put(Micronutrient.COPPER, 0.9);
        targets.put(Micronutrient.FLUORINE, isFemale ? 3.0 : 4.0);
        targets.put(Micronutrient.IODINE, 150.0);
        targets.put(Micronutrient.IRON, isFemale ? (age <= 50 ? 18.0 : 8.0) : 8.0);
        targets.put(Micronutrient.MAGNESIUM, age <= 30 ? (isFemale ? 310.0 : 400.0) : (isFemale ? 320.0 : 420.0));
        targets.put(Micronutrient.MANGANESE, isFemale ? 1.8 : 2.3);
        targets.put(Micronutrient.MOLYBDENUM, 45.0);
        targets.put(Micronutrient.PHOSPHORUS, 700.0);
        targets.put(Micronutrient.POTASSIUM, isFemale ? 2600.0 : 3400.0);
        targets.put(Micronutrient.SELENIUM, 55.0);
        targets.put(Micronutrient.SODIUM, 2300.0);
        targets.put(Micronutrient.ZINC, isFemale ? 8.0 : 11.0);

        // Aminoacizi esentiali (minim WHO adulti, in g)
        targets.put(AminoAcid.HISTIDINE, 0.010 * weightKg);
        targets.put(AminoAcid.ISOLEUCINE, 0.020 * weightKg);
        targets.put(AminoAcid.LEUCINE, 0.039 * weightKg);
        targets.put(AminoAcid.LYSINE, 0.030 * weightKg);
        targets.put(AminoAcid.METHIONINE, 0.0104 * weightKg);
        targets.put(AminoAcid.PHENYLALANINE, 0.025 * weightKg);
        targets.put(AminoAcid.THREONINE, 0.015 * weightKg);
        targets.put(AminoAcid.TRYPTOPHAN, 0.004 * weightKg);
        targets.put(AminoAcid.VALINE, 0.026 * weightKg);

        return new NutrientProfile(targets);
    }
}
