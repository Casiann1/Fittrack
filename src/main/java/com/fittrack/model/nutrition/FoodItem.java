package com.fittrack.model.nutrition;

import com.fittrack.exception.InvalidMeasurementException;

import java.util.Objects;

public class FoodItem {

    private final String id;
    private final String name;
    private final double caloriesPer100g;
    private final double proteinPer100g;
    private final double carbsPer100g;
    private final double fatsPer100g;
    private final double fiberPer100g;
    private final NutrientProfile nutrientsPer100g;

    public FoodItem(String id,String name,double caloriesPer100g,double proteinPer100g,double carbsPer100g,double fatsPer100g,double fiberPer100g,NutrientProfile nutrientsPer100g){

        if(id == null || id.isBlank()){
            throw new InvalidMeasurementException("ID-ul alimentului nu poate fi gol.");
        }
        if(name == null || name.isBlank()){
            throw new InvalidMeasurementException("Numele alimentului nu poate fi gol.");
        }
        if(caloriesPer100g < 0 || proteinPer100g < 0 || carbsPer100g < 0 || fatsPer100g < 0|| fiberPer100g < 0){
            throw new InvalidMeasurementException("Valorile nutritionale nu pot fi negative");
        }

        this.id = id;
        this.name = name;
        this.caloriesPer100g = caloriesPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbsPer100g = carbsPer100g;
        this.fatsPer100g = fatsPer100g;
        this.fiberPer100g = fiberPer100g;

        if(nutrientsPer100g != null){
            this.nutrientsPer100g = nutrientsPer100g;
        }
        else {
            this.nutrientsPer100g = new NutrientProfile();
        }

    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getCaloriesPer100g() { return caloriesPer100g; }
    public double getProteinPer100g() { return proteinPer100g; }
    public double getCarbsPer100g() { return carbsPer100g; }
    public double getFatsPer100g() { return fatsPer100g; }
    public double getFiberPer100g(){ return fiberPer100g; }
    public NutrientProfile getNutrientsPer100g() { return nutrientsPer100g; }

    @Override
    public boolean equals(Object o){
        if(this == o){
            return true;
        }
        if(o == null || getClass() != o.getClass()){
            return false;
        }

        FoodItem foodItem= (FoodItem) o;

        return Objects.equals(id,foodItem.id);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }

    @Override
    public String toString(){
        return name + " (" + caloriesPer100g + "kcal/100g)";
    }
}