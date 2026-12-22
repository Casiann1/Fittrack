package com.fittrack.model.workout;

import com.fittrack.exception.InvalidMeasurementException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WorkoutSession {

    private final String name;
    private final List<ExerciseLog> exerciseLog;
    private final List<CardioWorkout> cardioWorkout;

    public WorkoutSession(String name){
        if(name == null || name.isBlank()){
            throw new InvalidMeasurementException("Numele nu poate fi null sau gol");
        }
        this.name = name;
        this.exerciseLog = new ArrayList<>();
        this.cardioWorkout = new ArrayList<>();
    }

    public void addExercise(ExerciseLog exerciseLog){
        if(exerciseLog == null){
            throw new InvalidMeasurementException("exerciseLog nu poate fi null");
        }
        this.exerciseLog.add(exerciseLog);
    }
    public void addCardio(CardioWorkout cardioWorkout){
        if(cardioWorkout == null){
            throw new InvalidMeasurementException("cardioWorkout nu poate fi null");
        }
        this.cardioWorkout.add(cardioWorkout);
    }
    public void deleteExercise(ExerciseLog exerciseLog){
        if(exerciseLog == null){
            throw new InvalidMeasurementException("exerciseLog nu poate fi null");
        }
        this.exerciseLog.remove(exerciseLog);
    }
    public void deleteCardio(CardioWorkout cardioWorkout){
        if(cardioWorkout == null){
            throw new InvalidMeasurementException("cardioWorkout nu poate fi null");
        }
        this.cardioWorkout.remove(cardioWorkout);
    }
    public double getTotalVolume() {
        double total = 0;
        for (ExerciseLog log : exerciseLog) {
            total += log.getTotalVolume();
        }
        return total;
    }
    public int getTotalSets() {
        int total = 0;
        for (ExerciseLog log : exerciseLog) {
            total += log.getTotalSets();
        }
        return total;
    }
    public double getTotalCardioCalories() {
        double total = 0;
        for (CardioWorkout cardio : cardioWorkout) {
            total += cardio.getCaloriesBurned();
        }
        return total;
    }
    public String getName() {
        return name;
    }
    public List<ExerciseLog> getExerciseLog() {
        return Collections.unmodifiableList(this.exerciseLog);
    }
    public List<CardioWorkout> getCardioWorkout() {
        return Collections.unmodifiableList(this.cardioWorkout);
    }

    @Override
    public String toString() {
        return String.format("%s | %d exercises (%d sets, %.1f kg volume) | %d cardio (%.1f kcal)", name, exerciseLog.size(), getTotalSets(), getTotalVolume(), cardioWorkout.size(), getTotalCardioCalories());
    }



}