package com.fittrack.model.workout;

import com.fittrack.exception.InvalidMeasurementException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExerciseLog {

    private final Exercise exercise;
    private final List<WorkoutSet> sets;

    public ExerciseLog(Exercise exercise){
        if(exercise == null){
            throw new InvalidMeasurementException("Exercitiul nu poate fi null");
        }
        this.exercise = exercise;
        this.sets = new ArrayList<>();
    }

    public void addSet(WorkoutSet set){
        if(set == null){
            throw new InvalidMeasurementException("Setul nu poate fi null");
        }
        this.sets.add(set);
    }

    public void removeSet(WorkoutSet set){
        if(set == null){
            throw new InvalidMeasurementException("Setul nu poate fi null");
        }
        this.sets.remove(set);
    }

    public double getTotalVolume(){
        double totalVolume = 0;
        for(WorkoutSet set:sets){
            totalVolume += set.getVolume();
        }
        return totalVolume;
    }
    public int getTotalSets(){
        return sets.size();
    }
    public Exercise getExercise(){
        return exercise;
    }
    public List<WorkoutSet> getSets() {
        return Collections.unmodifiableList(this.sets);
    }

    @Override
    public String toString(){
        return String.format("%s (%d sets, %.1f kg volume)",exercise.getName(),getTotalSets(),getTotalVolume());
    }
}