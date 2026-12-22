package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.FitnessGoal;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.tracking.UserProfile;

public class CutStrategy implements MacroTargetStrategy {

    private final double calorieAdjustment;

    public CutStrategy() {
        this(-350);
    }

    public CutStrategy(double calorieAdjustment) {
        double min = FitnessGoal.CUT.getMinCalorieAdjustment();
        double max = FitnessGoal.CUT.getMaxCalorieAdjustment();
        if (calorieAdjustment < min || calorieAdjustment > max) {
            throw new InvalidMeasurementException(
                    String.format("Ajustarea pentru CUT trebuie sa fie intre %.0f si %.0f kcal.", min, max));
        }
        this.calorieAdjustment = calorieAdjustment;
    }

    @Override
    public NutritionTargets calculateTargets(UserProfile profile, double currentWeightKg) {
        double targetCalories = calculateTDEE(profile, currentWeightKg) + calorieAdjustment;
        double proteinPerKg = (profile.getGender() == Gender.FEMALE) ? 1.9 : 2.0;
        double fatPerKg = (profile.getGender() == Gender.FEMALE) ? 1.0 : 0.8;

        return buildTargets(profile, currentWeightKg, targetCalories, proteinPerKg, fatPerKg);
    }

    public double getCalorieAdjustment() {
        return calorieAdjustment;
    }
}
