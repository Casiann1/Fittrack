package com.fittrack.model.workout;

import com.fittrack.exception.InvalidMeasurementException;

public class WorkoutSet {

    private final double weightKg;
    private final int reps;
    private final Integer rir;

    public WorkoutSet(double weightKg,int reps){
        this(weightKg,reps,null);
    }
    public WorkoutSet(double weightKg,int reps,Integer rir){
        if(weightKg < 0){
            throw new InvalidMeasurementException("Greutatea nu poate fi negativa");
        }
        if(reps <= 0){
            throw new InvalidMeasurementException("Repetarile nu pot fi negative");
        }
        if(rir != null && (rir < 0 || rir > 10)){
            throw new InvalidMeasurementException("RIR trebuie să fie între 0 și 10");
        }
        this.weightKg = weightKg;
        this.reps = reps;
        this.rir = rir;
    }

    public double getWeightKg() {
        return weightKg;
    }
    public int getReps() {
        return reps;
    }
    public Integer getRir() {
        return rir;
    }

    public double getVolume(){
        return weightKg * reps;
    }

    @Override
    public String toString(){
        if(rir == null){
            return String.format("%.1f kg x %d reps",weightKg,reps);
        }


        return String.format("%.1f kg x %d reps (RIR: %d)",weightKg,reps,rir);
    }


}