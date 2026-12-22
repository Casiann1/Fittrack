package com.fittrack.model.tracking;

import com.fittrack.exception.InvalidMeasurementException;

import java.time.LocalDate;

public class BodyMetrics {

    private final LocalDate date;
    private final double weightKg;
    private final Double bodyFatPercentage;

    public BodyMetrics(LocalDate date, double weightKg) {
        this(date, weightKg, null);
    }

    public BodyMetrics(LocalDate date,double weightKg,Double bodyFatPercentage){
        if(date == null){
            throw new InvalidMeasurementException("Data nu poate fi null");
        }
        if(weightKg <= 0){
            throw new InvalidMeasurementException("Kg nu poate fi mai mici sau egale cu 0");
        }
        if (bodyFatPercentage != null && (bodyFatPercentage <= 0 || bodyFatPercentage >= 100)) {
            throw new InvalidMeasurementException("Procentul de grăsime trebuie să fie între 0 și 100.");
        }
        this.date = date;
        this.weightKg = weightKg;
        this.bodyFatPercentage = bodyFatPercentage;
    }

    public Double getFatMassKg(){
        if(bodyFatPercentage == null){
            return null;
        }
        return weightKg * (bodyFatPercentage / 100.0);
    }

    public Double getLeanBodyMassKg(){
        if(bodyFatPercentage == null){
            return null;
        }
        return weightKg - getFatMassKg();
    }

    public LocalDate getDate(){
        return date;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public Double getBodyFatPercentage() {
        return bodyFatPercentage;
    }

    @Override
    public String toString() {
        if (bodyFatPercentage == null) {
            return String.format("%s: %.1f kg", date, weightKg);
        }
        return String.format("%s: %.1f kg | %.1f%% BF | LBM: %.1f kg", date, weightKg, bodyFatPercentage, getLeanBodyMassKg());
    }

}