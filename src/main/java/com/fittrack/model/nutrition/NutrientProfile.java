package com.fittrack.model.nutrition;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.Nutrient;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class NutrientProfile {
    private final Map<Nutrient, Double> values;

    public NutrientProfile() {
        this.values = Collections.emptyMap();
    }

    public NutrientProfile(Map<Nutrient, Double> values) {
        if (values == null) {
            throw new InvalidMeasurementException("Lista de nutrienți nu poate fi null.");
        }
        HashMap<Nutrient, Double> copy = new HashMap<>();

        for (Map.Entry<Nutrient, Double> entry : values.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() < 0) {
                throw new InvalidMeasurementException("Valoare invalidă pentru nutrient: " + entry.getKey());
            }
            copy.put(entry.getKey(), entry.getValue());
        }
        this.values = Collections.unmodifiableMap(copy);
    }

    public double getAmount(Nutrient nutrient) {
        return values.getOrDefault(nutrient, 0.0);
    }

    public Map<Nutrient, Double> getAll() {
        return values;
    }

    public NutrientProfile scale(double factor) {
        if (factor < 0) {
            throw new InvalidMeasurementException("Factorul de scalare nu poate fi negativ.");
        }
        HashMap<Nutrient, Double> scaled = new HashMap<>();
        for (Map.Entry<Nutrient, Double> entry : values.entrySet()) {
            scaled.put(entry.getKey(), entry.getValue() * factor);
        }
        return new NutrientProfile(scaled);
    }

    public NutrientProfile merge(NutrientProfile other) {
        if (other == null) {
            throw new InvalidMeasurementException("Profilul de adunat nu poate fi null.");
        }
        HashMap<Nutrient, Double> merged = new HashMap<>(this.values);
        for (Map.Entry<Nutrient, Double> entry : other.values.entrySet()) {
            double existing = merged.getOrDefault(entry.getKey(), 0.0);
            merged.put(entry.getKey(), existing + entry.getValue());
        }
        return new NutrientProfile(merged);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NutrientProfile other = (NutrientProfile) o;
        return Objects.equals(values, other.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(values);
    }

    @Override
    public String toString() {
        return "NutrientProfile{" + values + '}';
    }
}
