package com.fittrack.model.tracking;


import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.ActivityLevel;
import com.fittrack.model.enums.FitnessGoal;
import com.fittrack.model.enums.Gender;

public class UserProfile {

    private final String name;
    private final int age;
    private final double heightCm;
    private final ActivityLevel activityLevel;
    private final FitnessGoal goal;
    private final Gender gender;

    public UserProfile(String name, int age, double heightCm, ActivityLevel activityLevel, FitnessGoal goal,Gender gender){
        if(name == null || name.isBlank()){
            throw new InvalidMeasurementException("Numele nu poate fi null");
        }
        if(age <= 0 || age > 120){
            throw  new InvalidMeasurementException("Varsta trebuie sa fie intre 1 si 120");
        }
        if(heightCm <= 0 || heightCm > 300){
            throw new InvalidMeasurementException("Inaltimea trebuie sa fie intre 1 si 300");
        }
        if(activityLevel == null){
            throw new InvalidMeasurementException("Nivelul de activitate nu poate fi null");
        }
        if(goal == null){
            throw new InvalidMeasurementException("Obiectivul nu poate fi null");
        }
        if(gender == null){
            throw new InvalidMeasurementException("Genul nu poate fi null");
        }
        this.name = name;
        this.age = age;
        this.heightCm = heightCm;
        this.activityLevel = activityLevel;
        this.goal = goal;
        this.gender = gender;
    }

    public String getName(){
        return this.name;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public FitnessGoal getGoal() {
        return goal;
    }

    public int getAge() {
        return age;
    }

    public Gender getGender() {
        return gender;
    }

    @Override
    public String toString(){
        return String.format("%s (%d ani, %.0f cm) | %s | %s", name, age, heightCm, activityLevel, goal);
    }
}