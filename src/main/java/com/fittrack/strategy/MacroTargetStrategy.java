package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.UserProfile;

public interface MacroTargetStrategy {

    NutritionTargets calculateTargets(UserProfile profile, double currentWeightKg);

    default double calculateTDEE(UserProfile profile, double currentWeightKg) {
        if (profile == null || profile.getGender() == null || profile.getActivityLevel() == null) {
            throw new InvalidMeasurementException("Profilul, genul si nivelul de activitate nu pot fi null.");
        }
        if (currentWeightKg <= 0) {
            throw new InvalidMeasurementException("Greutatea trebuie sa fie pozitiva.");
        }

        double bmr = (10.0 * currentWeightKg) + (6.25 * profile.getHeightCm()) - (5.0 * profile.getAge());
        bmr += (profile.getGender() == Gender.MALE) ? 5.0 : -161.0;

        return bmr * profile.getActivityLevel().getMultiplier();
    }

    default NutritionTargets buildTargets(
            UserProfile profile,
            double currentWeightKg,
            double targetCalories,
            double proteinPerKg,
            double fatPerKg) {
        if (targetCalories <= 0) {
            throw new InvalidMeasurementException("Caloriile tinta trebuie sa fie pozitive.");
        }

        double protein = currentWeightKg * proteinPerKg;
        double fats = currentWeightKg * fatPerKg;
        double remainingCalories = targetCalories - (protein * 4.0) - (fats * 9.0);
        double carbs = Math.max(0.0, remainingCalories / 4.0);
        double fiber = (targetCalories / 1000.0) * 14.0;
        NutrientProfile micronutrients = NutrientTargetCalculator.calculateTargets(
                profile, currentWeightKg, targetCalories);

        return new NutritionTargets(targetCalories, protein, carbs, fats, fiber, micronutrients);
    }
}
