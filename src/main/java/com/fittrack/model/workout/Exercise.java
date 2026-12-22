package com.fittrack.model.workout;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.ExerciseCategory;
import com.fittrack.model.enums.MuscleGroup;

public class Exercise {

    private final String name;
    private final ExerciseCategory category;
    private final MuscleGroup muscleGroup;

    public Exercise(String name,ExerciseCategory category,MuscleGroup muscleGroup){
        if(name == null || name.isBlank()){
            throw  new InvalidMeasurementException("Numele nu poate fi null");
        }
        if(category == null){
            throw new InvalidMeasurementException("Categoria nu poate fi nula");
        }
        if(muscleGroup == null){
            throw new InvalidMeasurementException("Grupa musculara nu poate fi nula");
        }
        this.name = name;
        this.category = category;
        this.muscleGroup = muscleGroup;
    }

    public String getName() {
        return name;
    }

    public ExerciseCategory getCategory() {
        return category;
    }

    public MuscleGroup getMuscleGroup() {
        return muscleGroup;
    }

    @Override
    public String toString(){
        return String.format("%s (%s | %s)",name,category,muscleGroup);
    }
}