package com.fittrack.strategy;

import com.fittrack.model.enums.Gender;
import com.fittrack.model.tracking.UserProfile;

public class MaintenanceStrategy implements MacroTargetStrategy {

    @Override
    public NutritionTargets calculateTargets(UserProfile profile, double currentWeightKg) {
        double targetCalories = calculateTDEE(profile, currentWeightKg);
        double proteinPerKg = (profile.getGender() == Gender.FEMALE) ? 1.75 : 1.8;
        double fatPerKg = (profile.getGender() == Gender.FEMALE) ? 1.05 : 0.9;

        return buildTargets(profile, currentWeightKg, targetCalories, proteinPerKg, fatPerKg);
    }
}
