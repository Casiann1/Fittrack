package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.UserProfile;

public class CustomMacroStrategy implements MacroTargetStrategy {

    private final double proteinGrams;
    private final double carbGrams;
    private final double fatGrams;
    private final Double fiberGrams;

    public CustomMacroStrategy(double proteinGrams, double carbGrams, double fatGrams) {
        this(proteinGrams, carbGrams, fatGrams, null);
    }

    public CustomMacroStrategy(double proteinGrams, double carbGrams, double fatGrams, Double fiberGrams) {
        if (proteinGrams < 0 || carbGrams < 0 || fatGrams < 0) {
            throw new InvalidMeasurementException("Macro-urile nu pot fi negative.");
        }
        if (fiberGrams != null && fiberGrams < 0) {
            throw new InvalidMeasurementException("Fibrele nu pot fi negative.");
        }
        this.proteinGrams = proteinGrams;
        this.carbGrams = carbGrams;
        this.fatGrams = fatGrams;
        this.fiberGrams = fiberGrams;
    }

    @Override
    public NutritionTargets calculateTargets(UserProfile profile, double currentWeightKg) {
        if (profile == null) {
            throw new InvalidMeasurementException("Profilul nu poate fi null.");
        }
        if (currentWeightKg <= 0) {
            throw new InvalidMeasurementException("Greutatea trebuie sa fie pozitiva.");
        }

        double calories = (proteinGrams * 4.0) + (carbGrams * 4.0) + (fatGrams * 9.0);
        double fiber = (fiberGrams != null) ? fiberGrams : (calories / 1000.0) * 14.0;
        NutrientProfile micronutrients = NutrientTargetCalculator.calculateTargets(
                profile, currentWeightKg, calories);

        return new NutritionTargets(calories, proteinGrams, carbGrams, fatGrams, fiber, micronutrients);
    }
}
