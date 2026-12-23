package com.fittrack.service;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.exception.LogNotFoundException;
import com.fittrack.model.enums.Nutrient;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.DailyLog;
import com.fittrack.repository.DailyLogRepository;
import com.fittrack.strategy.NutrientTargetCalculator;
import com.fittrack.strategy.NutritionTargets;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NutritionAnalyticsService {

    private final DailyLogRepository dailyLogRepository;

    public NutritionAnalyticsService(DailyLogRepository dailyLogRepository) {
        if (dailyLogRepository == null) {
            throw new InvalidMeasurementException("DailyLogRepository nu poate fi null.");
        }
        this.dailyLogRepository = dailyLogRepository;
    }

    public DailyLog getRequiredLog(LocalDate date) {
        if (date == null) {
            throw new InvalidMeasurementException("Data nu poate fi null.");
        }
        return dailyLogRepository.findById(date)
                .orElseThrow(() -> new LogNotFoundException("Nu exista log pentru data: " + date));
    }

    public double getRemainingCalories(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);
        return targets.getCalories() - log.getTotalCalories();
    }

    public double getRemainingProtein(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);
        return targets.getProteinGrams() - log.getTotalProtein();
    }

    public double getRemainingCarbs(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);
        return targets.getCarbGrams() - log.getTotalCarbs();
    }

    public double getRemainingFats(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);
        return targets.getFatGrams() - log.getTotalFats();
    }

    public double getRemainingFiber(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);
        return targets.getFiberGrams() - log.getTotalFiber();
    }

    public Map<Nutrient, Double> calculateNutrientCompletionPercentages(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);

        NutrientProfile consumed = log.getTotalNutrients();
        Map<Nutrient, Double> targetValues = targets.getMicronutrients().getAll();
        Map<Nutrient, Double> percentages = new HashMap<>();

        for (Map.Entry<Nutrient, Double> entry : targetValues.entrySet()) {
            Nutrient nutrient = entry.getKey();
            double targetAmount = entry.getValue();
            double consumedAmount = consumed.getAmount(nutrient);

            if (targetAmount <= 0.0) {
                percentages.put(nutrient, consumedAmount > 0.0 ? Double.POSITIVE_INFINITY : 0.0);
            } else {
                percentages.put(nutrient, (consumedAmount / targetAmount) * 100.0);
            }
        }
        return percentages;
    }

    public Map<Nutrient, Double> getDeficientNutrients(DailyLog log, NutritionTargets targets, double minPercent) {
        if (minPercent < 0) {
            throw new InvalidMeasurementException("Pragul procentual nu poate fi negativ.");
        }
        Map<Nutrient, Double> percentages = calculateNutrientCompletionPercentages(log, targets);
        Map<Nutrient, Double> deficiencies = new HashMap<>();

        for (Map.Entry<Nutrient, Double> entry : percentages.entrySet()) {
            Nutrient nutrient = entry.getKey();
            if (NutrientTargetCalculator.UPPER_LIMIT_NUTRIENTS.contains(nutrient)) {
                continue;
            }
            if (entry.getValue() < minPercent) {
                deficiencies.put(nutrient, entry.getValue());
            }
        }
        return deficiencies;
    }

    public Map<Nutrient, Double> getExceededUpperLimits(DailyLog log, NutritionTargets targets) {
        validateLogAndTargets(log, targets);

        NutrientProfile consumed = log.getTotalNutrients();
        Map<Nutrient, Double> targetValues = targets.getMicronutrients().getAll();
        Map<Nutrient, Double> exceeded = new HashMap<>();

        for (Nutrient nutrient : NutrientTargetCalculator.UPPER_LIMIT_NUTRIENTS) {
            if (!targetValues.containsKey(nutrient)) {
                continue;
            }
            double limit = targetValues.get(nutrient);
            double consumedAmount = consumed.getAmount(nutrient);
            if (consumedAmount > limit) {
                exceeded.put(nutrient, consumedAmount - limit);
            }
        }
        return exceeded;
    }

    public double calculateAverageCalories(LocalDate startDate, LocalDate endDate) {
        List<DailyLog> logs = dailyLogRepository.findBetween(startDate, endDate);
        if (logs.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (DailyLog log : logs) {
            sum += log.getTotalCalories();
        }
        return sum / logs.size();
    }

    public double calculateAverageProtein(LocalDate startDate, LocalDate endDate) {
        List<DailyLog> logs = dailyLogRepository.findBetween(startDate, endDate);
        if (logs.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (DailyLog log : logs) {
            sum += log.getTotalProtein();
        }
        return sum / logs.size();
    }

    public double calculateAverageCarbs(LocalDate startDate, LocalDate endDate) {
        List<DailyLog> logs = dailyLogRepository.findBetween(startDate, endDate);
        if (logs.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (DailyLog log : logs) {
            sum += log.getTotalCarbs();
        }
        return sum / logs.size();
    }

    public double calculateAverageFats(LocalDate startDate, LocalDate endDate) {
        List<DailyLog> logs = dailyLogRepository.findBetween(startDate, endDate);
        if (logs.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (DailyLog log : logs) {
            sum += log.getTotalFats();
        }
        return sum / logs.size();
    }

    private void validateLogAndTargets(DailyLog log, NutritionTargets targets) {
        if (log == null) {
            throw new InvalidMeasurementException("DailyLog nu poate fi null.");
        }
        if (targets == null) {
            throw new InvalidMeasurementException("NutritionTargets nu poate fi null.");
        }
    }
}
