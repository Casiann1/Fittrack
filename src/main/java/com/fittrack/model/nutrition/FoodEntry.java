package com.fittrack.model.nutrition;

import com.fittrack.exception.InvalidMeasurementException;

import java.util.Objects;

public class FoodEntry {
    private final FoodItem foodItem;
    private final double grams;

    public FoodEntry(FoodItem foodItem, double grams) {

        if (foodItem == null) {
            throw new InvalidMeasurementException("FoodItem nu poate fi null");
        }
        if (grams <= 0) {
            throw new InvalidMeasurementException("Gramajul trebuie sa fie mai mare ca 0");
        }
        this.foodItem = foodItem;
        this.grams = grams;
    }

    public FoodItem getFoodItem() {
        return this.foodItem;
    }

    public double getGrams() {
        return this.grams;
    }

    private double getFactor() {
        return grams / 100.0;
    }

    public double getCalories() {
        return foodItem.getCaloriesPer100g() * getFactor();
    }

    public double getProtein() {
        return foodItem.getProteinPer100g() * getFactor();
    }

    public double getCarbs() {
        return foodItem.getCarbsPer100g() * getFactor();
    }

    public double getFats() {
        return foodItem.getFatsPer100g() * getFactor();
    }

    public double getFiber() {
        return foodItem.getFiberPer100g() * getFactor();
    }

    public NutrientProfile getNutrients() {
        return foodItem.getNutrientsPer100g().scale(getFactor());
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        FoodEntry that = (FoodEntry) o;

        return Double.compare(that.grams, grams) == 0 && Objects.equals(foodItem, that.foodItem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foodItem, grams);
    }

    @Override
    public String toString() {
        return String.format("%.1fg %s (%.0f kcal)", grams, foodItem.getName(), getCalories());
    }

}