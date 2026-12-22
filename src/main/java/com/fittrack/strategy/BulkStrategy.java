package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.FitnessGoal;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.tracking.UserProfile;

public class BulkStrategy implements MacroTargetStrategy {

    private final double calorieAdjustment;

    public BulkStrategy() {
        this(300);
    }

    public BulkStrategy(double calorieAdjustment) {
        double min = FitnessGoal.BULK.getMinCalorieAdjustment();
        double max = FitnessGoal.BULK.getMaxCalorieAdjustment();
        if (calorieAdjustment < min || calorieAdjustment > max) {
            throw new InvalidMeasurementException(
                    String.format("Ajustarea pentru BULK trebuie sa fie intre %.0f si %.0f kcal.", min, max));
        }
        this.calorieAdjustment = calorieAdjustment;
    }

    @Override
    public NutritionTargets calculateTargets(UserProfile profile, double currentWeightKg) {
        double targetCalories = calculateTDEE(profile, currentWeightKg) + calorieAdjustment;
        double proteinPerKg = (profile.getGender() == Gender.FEMALE) ? 1.8 : 1.9;
        double fatPerKg = (profile.getGender() == Gender.FEMALE) ? 1.15 : 1.0;

        return buildTargets(profile, currentWeightKg, targetCalories, proteinPerKg, fatPerKg);
    }

    public double getCalorieAdjustment() {
        return calorieAdjustment;
    }
}
