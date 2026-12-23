package com.fittrack;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.ActivityLevel;
import com.fittrack.model.enums.CarbType;
import com.fittrack.model.enums.FitnessGoal;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.enums.Micronutrient;
import com.fittrack.model.tracking.UserProfile;
import com.fittrack.strategy.BulkStrategy;
import com.fittrack.strategy.CustomMacroStrategy;
import com.fittrack.strategy.CutStrategy;
import com.fittrack.strategy.MacroTargetStrategy;
import com.fittrack.strategy.MaintenanceStrategy;
import com.fittrack.strategy.NutritionTargets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MacroStrategyTest {

    private UserProfile maleProfile;
    private UserProfile femaleProfile;

    @BeforeEach
    void setUp() {
        maleProfile = new UserProfile("Claudiu", 20, 176, ActivityLevel.ACTIVE, FitnessGoal.CUT, Gender.MALE);
        femaleProfile = new UserProfile("Ana", 22, 165, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN, Gender.FEMALE);
    }

    @Test
    void maintenanceStrategy_male_calculatesExpectedTdeeAndMacros() {
        MacroTargetStrategy strategy = new MaintenanceStrategy();
        double weightKg = 90.0;

        // BMR = (10*90) + (6.25*176) - (5*20) + 5 = 900 + 1100 - 100 + 5 = 1905
        // TDEE = 1905 * 1.725 = 3286.125
        NutritionTargets targets = strategy.calculateTargets(maleProfile, weightKg);

        assertEquals(3286.125, targets.getCalories(), 0.01);
        assertEquals(90.0 * 1.8, targets.getProteinGrams(), 0.01);
        assertEquals(90.0 * 0.9, targets.getFatGrams(), 0.01);
        assertEquals((3286.125 / 1000.0) * 14.0, targets.getFiberGrams(), 0.01);
        assertEquals(8.0, targets.getMicronutrients().getAmount(Micronutrient.IRON), 0.01);
    }

    @Test
    void cutStrategy_female_usesHigherFatRatioAndHigherIron() {
        MacroTargetStrategy strategy = new CutStrategy(-400);
        double weightKg = 60.0;

        NutritionTargets targets = strategy.calculateTargets(femaleProfile, weightKg);

        assertEquals(60.0 * 1.9, targets.getProteinGrams(), 0.01);
        assertEquals(60.0, targets.getFatGrams(), 0.01);
        assertEquals(18.0, targets.getMicronutrients().getAmount(Micronutrient.IRON), 0.01);
        assertEquals(targets.getFiberGrams(),
                targets.getMicronutrients().getAmount(CarbType.FIBER_TOTAL), 0.01);
    }

    @Test
    void cutStrategy_rejectsAdjustmentOutsideFitnessGoalRange() {
        assertThrows(InvalidMeasurementException.class, () -> new CutStrategy(-600));
        assertThrows(InvalidMeasurementException.class, () -> new CutStrategy(-100));
        assertThrows(InvalidMeasurementException.class, () -> new CutStrategy(300));
    }

    @Test
    void bulkStrategy_validatesSurplusAndAddsCaloriesToTdee() {
        double weightKg = 90.0;
        double tdee = new MaintenanceStrategy().calculateTargets(maleProfile, weightKg).getCalories();

        NutritionTargets bulk = new BulkStrategy(350).calculateTargets(maleProfile, weightKg);
        assertEquals(tdee + 350, bulk.getCalories(), 0.01);

        assertThrows(InvalidMeasurementException.class, () -> new BulkStrategy(100));
        assertThrows(InvalidMeasurementException.class, () -> new BulkStrategy(600));
    }

    @Test
    void customMacroStrategy_computesCaloriesFromGramsAndHandlesFiber() {
        MacroTargetStrategy autoFiber = new CustomMacroStrategy(180, 250, 70);
        NutritionTargets t1 = autoFiber.calculateTargets(maleProfile, 90.0);

        double expectedCalories = (180 * 4.0) + (250 * 4.0) + (70 * 9.0); // 2350
        assertEquals(expectedCalories, t1.getCalories(), 0.01);
        assertEquals((expectedCalories / 1000.0) * 14.0, t1.getFiberGrams(), 0.01);

        MacroTargetStrategy manualFiber = new CustomMacroStrategy(180, 250, 70, 40.0);
        NutritionTargets t2 = manualFiber.calculateTargets(maleProfile, 90.0);
        assertEquals(40.0, t2.getFiberGrams(), 0.01);
    }

    @Test
    void customMacroStrategy_rejectsNegativeValues() {
        assertThrows(InvalidMeasurementException.class, () -> new CustomMacroStrategy(-10, 200, 60));
        assertThrows(InvalidMeasurementException.class, () -> new CustomMacroStrategy(150, 200, 60, -5.0));
    }
}
