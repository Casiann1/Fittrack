package com.fittrack.model.enums;

public enum FitnessGoal {

    BULK(200,500),
    MAINTAIN(0,0),
    CUT(-500,-200);

    private final double minCalorieAdjustment;
    private final double maxCalorieAdjustment;

    FitnessGoal(double minCalorieAdjustment,double maxCalorieAdjustment){

        this.minCalorieAdjustment = minCalorieAdjustment;
        this.maxCalorieAdjustment = maxCalorieAdjustment;
    }

    public double getMinCalorieAdjustment() {
        return minCalorieAdjustment;
    }

    public double getMaxCalorieAdjustment() {
        return maxCalorieAdjustment;
    }
}