package com.fittrack.model.nutrition;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.MealType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Meal{

    private final MealType type;
    private final List<FoodEntry> entries;

    public Meal(MealType type){

        if(type == null){
            throw new InvalidMeasurementException("Type nu poate fi null");
        }
        this.type = type;
        this.entries = new ArrayList<>();

    }

    public boolean addEntry(FoodEntry entry){
        if(entry == null){
            throw new InvalidMeasurementException("Entry nu poate fi null");
        }

        entries.add(entry);

        return true;
    }

    public boolean removeEntry(FoodEntry entry){
        return entries.remove(entry);
    }

    public MealType getType(){
        return this.type;
    }

    public List<FoodEntry> getEntries(){
        return Collections.unmodifiableList(this.entries);
    }

    public double getTotalCalories(){

        double totalCalories = 0;
        for(FoodEntry entry : entries){
            totalCalories += entry.getCalories();
        }
        return totalCalories;

    }
    public double getTotalProtein(){

        double totalProtein = 0;
        for(FoodEntry entry : entries){
            totalProtein += entry.getProtein();
        }
        return totalProtein;

    }
    public double getTotalCarbs(){

        double totalCarbs = 0;
        for(FoodEntry entry : entries){
            totalCarbs += entry.getCarbs();
        }
        return totalCarbs;

    }
    public double getTotalFats(){

        double totalFats = 0;
        for(FoodEntry entry : entries){
            totalFats += entry.getFats();
        }
        return totalFats;

    }
    public double getTotalFiber(){

        double totalFiber = 0;
        for(FoodEntry entry : entries){
            totalFiber += entry.getFiber();
        }
        return totalFiber;

    }

    public NutrientProfile getTotalNutrients(){

        NutrientProfile totalNutrients = new NutrientProfile();
        for(FoodEntry entry : entries){
            totalNutrients = totalNutrients.merge(entry.getNutrients());
        }
        return totalNutrients;
    }
    @Override
    public String toString(){
        return String.format("%s (%d items, %.0f kcal)", type, entries.size(), getTotalCalories());
    }



}