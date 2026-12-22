package com.fittrack.strategy;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.nutrition.NutrientProfile;

import java.util.Objects;

public class NutritionTargets {

    private final double calories;
    private final double proteinGrams;
    private final double carbGrams;
    private final double fatGrams;
    private final double fiberGrams;
    private final NutrientProfile micronutrients;

    public NutritionTargets(
            double calories,
            double proteinGrams,
            double carbGrams,
            double fatGrams,
            double fiberGrams,
            NutrientProfile micronutrients) {
        if (calories < 0 || proteinGrams < 0 || carbGrams < 0 || fatGrams < 0 || fiberGrams < 0) {
            throw new InvalidMeasurementException("Tintele nutritionale nu pot fi negative.");
        }
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.carbGrams = carbGrams;
        this.fatGrams = fatGrams;
        this.fiberGrams = fiberGrams;
        this.micronutrients = (micronutrients != null) ? micronutrients : new NutrientProfile();
    }

    public double getCalories() {
        return calories;
    }

    public double getProteinGrams() {
        return proteinGrams;
    }

    public double getCarbGrams() {
        return carbGrams;
    }

    public double getFatGrams() {
        return fatGrams;
    }

    public double getFiberGrams() {
        return fiberGrams;
    }

    public NutrientProfile getMicronutrients() {
        return micronutrients;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NutritionTargets that = (NutritionTargets) o;
        return Double.compare(that.calories, calories) == 0 && Double.compare(that.proteinGrams, proteinGrams) == 0 && Double.compare(that.carbGrams, carbGrams) == 0 && Double.compare(that.fatGrams, fatGrams) == 0 && Double.compare(that.fiberGrams, fiberGrams) == 0 && Objects.equals(micronutrients, that.micronutrients);
    }

    @Override
    public int hashCode() {
        return Objects.hash(calories, proteinGrams, carbGrams, fatGrams, fiberGrams, micronutrients);
    }

    @Override
    public String toString() {
        return String.format("%.0f kcal | P: %.1fg | C: %.1fg | F: %.1fg | Fiber: %.1fg",
                calories, proteinGrams, carbGrams, fatGrams, fiberGrams);
    }
}
