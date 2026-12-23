package com.fittrack;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.exception.LogNotFoundException;
import com.fittrack.model.enums.FatType;
import com.fittrack.model.enums.MealType;
import com.fittrack.model.enums.Micronutrient;
import com.fittrack.model.enums.Nutrient;
import com.fittrack.model.nutrition.FoodEntry;
import com.fittrack.model.nutrition.FoodItem;
import com.fittrack.model.nutrition.Meal;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.DailyLog;
import com.fittrack.repository.InMemoryDailyLogRepository;
import com.fittrack.service.NutritionAnalyticsService;
import com.fittrack.strategy.NutritionTargets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NutritionAnalyticsServiceTest {

    private InMemoryDailyLogRepository repository;
    private NutritionAnalyticsService service;
    private NutritionTargets targets;
    private FoodItem sampleFood;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDailyLogRepository();
        service = new NutritionAnalyticsService(repository);

        Map<Nutrient, Double> targetMicros = new HashMap<>();
        targetMicros.put(Micronutrient.IRON, 8.0);
        targetMicros.put(Micronutrient.VITAMIN_C, 90.0);
        targetMicros.put(Micronutrient.SODIUM, 2300.0);
        targetMicros.put(FatType.TRANS, 0.0);

        targets = new NutritionTargets(2500.0, 180.0, 270.0, 75.0, 35.0, new NutrientProfile(targetMicros));

        Map<Nutrient, Double> foodMicros = new HashMap<>();
        foodMicros.put(Micronutrient.IRON, 4.0);
        foodMicros.put(Micronutrient.VITAMIN_C, 22.5);
        foodMicros.put(Micronutrient.SODIUM, 1500.0);

        sampleFood = new FoodItem("f1", "MealBase", 500.0, 40.0, 50.0, 15.0, 5.0, new NutrientProfile(foodMicros));
    }

    private DailyLog createLog(LocalDate date, double grams) {
        Meal meal = new Meal(MealType.LUNCH);
        meal.addEntry(new FoodEntry(sampleFood, grams));
        DailyLog log = new DailyLog(date);
        log.addMeal(meal);
        return log;
    }

    @Test
    void remainingMacros_andCalories_areCalculatedCorrectly() {
        DailyLog log = createLog(LocalDate.of(2026, 12, 20), 200.0); // 1000 kcal, 80P, 100C, 30F, 10 fiber

        assertEquals(1500.0, service.getRemainingCalories(log, targets), 0.01);
        assertEquals(100.0, service.getRemainingProtein(log, targets), 0.01);
        assertEquals(170.0, service.getRemainingCarbs(log, targets), 0.01);
        assertEquals(45.0, service.getRemainingFats(log, targets), 0.01);
        assertEquals(25.0, service.getRemainingFiber(log, targets), 0.01);
    }

    @Test
    void nutrientPercentages_deficiencies_andUpperLimits_workCorrectly() {
        // 200g -> IRON: 8mg (100%), VITAMIN_C: 45mg (50%), SODIUM: 3000mg (>2300 limit), TRANS: 0g
        DailyLog log = createLog(LocalDate.of(2026, 12, 20), 200.0);

        Map<Nutrient, Double> percentages = service.calculateNutrientCompletionPercentages(log, targets);
        assertEquals(100.0, percentages.get(Micronutrient.IRON), 0.01);
        assertEquals(50.0, percentages.get(Micronutrient.VITAMIN_C), 0.01);
        assertEquals((3000.0 / 2300.0) * 100.0, percentages.get(Micronutrient.SODIUM), 0.01);
        assertEquals(0.0, percentages.get(FatType.TRANS), 0.01);

        Map<Nutrient, Double> deficiencies = service.getDeficientNutrients(log, targets, 80.0);
        assertEquals(1, deficiencies.size());
        assertEquals(50.0, deficiencies.get(Micronutrient.VITAMIN_C), 0.01);
        assertFalse(deficiencies.containsKey(Micronutrient.IRON));
        assertFalse(deficiencies.containsKey(FatType.TRANS));
        assertFalse(deficiencies.containsKey(Micronutrient.SODIUM));

        Map<Nutrient, Double> exceeded = service.getExceededUpperLimits(log, targets);
        assertEquals(1, exceeded.size());
        assertEquals(700.0, exceeded.get(Micronutrient.SODIUM), 0.01);
        assertFalse(exceeded.containsKey(FatType.TRANS));
    }

    @Test
    void averages_returnMeanForRange_andZeroWhenEmpty() {
        LocalDate day1 = LocalDate.of(2026, 12, 20);
        LocalDate day2 = LocalDate.of(2026, 12, 21);

        repository.save(createLog(day1, 200.0)); // 1000 kcal, 80P, 100C, 30F
        repository.save(createLog(day2, 400.0)); // 2000 kcal, 160P, 200C, 60F

        assertEquals(1500.0, service.calculateAverageCalories(day1, day2), 0.01);
        assertEquals(120.0, service.calculateAverageProtein(day1, day2), 0.01);
        assertEquals(150.0, service.calculateAverageCarbs(day1, day2), 0.01);
        assertEquals(45.0, service.calculateAverageFats(day1, day2), 0.01);

        assertEquals(0.0, service.calculateAverageCalories(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5)), 0.01);
    }

    @Test
    void getRequiredLog_returnsExistingLog_orThrowsWhenMissing() {
        LocalDate existing = LocalDate.of(2026, 12, 20);
        DailyLog log = createLog(existing, 200.0);
        repository.save(log);

        assertEquals(log, service.getRequiredLog(existing));
        assertThrows(LogNotFoundException.class, () -> service.getRequiredLog(LocalDate.of(2026, 12, 25)));
    }

    @Test
    void invalidInputs_throwInvalidMeasurementException() {
        DailyLog log = createLog(LocalDate.of(2026, 12, 20), 200.0);

        assertThrows(InvalidMeasurementException.class, () -> new NutritionAnalyticsService(null));
        assertThrows(InvalidMeasurementException.class, () -> service.getRequiredLog(null));
        assertThrows(InvalidMeasurementException.class, () -> service.getRemainingCalories(null, targets));
        assertThrows(InvalidMeasurementException.class, () -> service.getRemainingCalories(log, null));
        assertThrows(InvalidMeasurementException.class, () -> service.getDeficientNutrients(log, targets, -10.0));
    }
}
