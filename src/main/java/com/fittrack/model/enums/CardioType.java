package com.fittrack.model.enums;

public enum CardioType {

    WALKING(3.5),
    INCLINE_WALK(6.0),
    RUNNING(9.8),
    CYCLING(7.5),
    STAIRMASTER(8.8),
    ELLIPTICAL(5.0);

    private final double met;

    CardioType(double met){
        this.met = met;
    }

    public double getMet(){
        return met;
    }

}