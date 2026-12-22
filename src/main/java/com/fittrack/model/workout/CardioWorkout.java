package com.fittrack.model.workout;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.CardioType;

public class CardioWorkout {

    private final CardioType type;
    private final int durationMinutes;
    private final double caloriesBurned;
    private final Double distanceKm;

    public CardioWorkout(CardioType type,int durationMinutes,double caloriesBurned) {

        this(type, durationMinutes, caloriesBurned, null);
    }

    public CardioWorkout(CardioType type,int durationMinutes,double caloriesBurned,Double distanceKm){
        if(type == null){
            throw new InvalidMeasurementException("Tipul de cardio nu poate fi null");
        }
        if(durationMinutes <= 0){
            throw new InvalidMeasurementException("Durata nu poate fi negativa");
        }
        if(caloriesBurned <= 0){
            throw new InvalidMeasurementException("Caloriile nu pot fi negative");
        }
        if(distanceKm != null && distanceKm < 0){
            throw new InvalidMeasurementException("Distanta nu poate fi negativa");
        }

        this.type = type;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.distanceKm = distanceKm;
    }

    public CardioType getType() {
        return type;
    }
    public double getCaloriesBurned() {
        return caloriesBurned;
    }
    public Double getDistanceKm() {
        return distanceKm;
    }
    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public String toString(){
        if(distanceKm == null){
            return String.format("%s | %d min | %.01f kcal",type,durationMinutes,caloriesBurned);
        }

        return String.format("%s | %d min | %.01f km | %.01f kcal",type,durationMinutes,distanceKm,caloriesBurned);
    }
}