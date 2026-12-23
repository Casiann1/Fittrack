package com.fittrack.service;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.tracking.BodyMetrics;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ProgressTrackingService {

    public List<BodyMetrics> sortByDate(List<BodyMetrics> entries) {
        if (entries == null) {
            throw new InvalidMeasurementException("Lista de masuratori nu poate fi null.");
        }
        List<BodyMetrics> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparing(BodyMetrics::getDate));
        return sorted;
    }

    public Optional<BodyMetrics> getLatestMeasurement(List<BodyMetrics> entries) {
        if (entries == null || entries.isEmpty()) {
            return Optional.empty();
        }
        List<BodyMetrics> sorted = sortByDate(entries);
        return Optional.of(sorted.get(sorted.size() - 1));
    }

    public double calculateAverageWeight(List<BodyMetrics> entries, LocalDate startDate, LocalDate endDate) {
        if (entries == null || startDate == null || endDate == null) {
            throw new InvalidMeasurementException("Parametrii nu pot fi null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new InvalidMeasurementException("Data de inceput nu poate fi dupa data de sfarsit.");
        }

        double sum = 0.0;
        int count = 0;
        for (BodyMetrics m : entries) {
            LocalDate date = m.getDate();
            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                sum += m.getWeightKg();
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    public double calculateWeightChangeKg(List<BodyMetrics> entries) {
        if (entries == null || entries.size() < 2) {
            return 0.0;
        }
        List<BodyMetrics> sorted = sortByDate(entries);
        BodyMetrics first = sorted.get(0);
        BodyMetrics last = sorted.get(sorted.size() - 1);
        return last.getWeightKg() - first.getWeightKg();
    }

    public double calculateWeeklyWeightChangeRate(List<BodyMetrics> entries) {
        if (entries == null || entries.size() < 2) {
            return 0.0;
        }
        List<BodyMetrics> sorted = sortByDate(entries);
        BodyMetrics first = sorted.get(0);
        BodyMetrics last = sorted.get(sorted.size() - 1);

        long daysBetween = ChronoUnit.DAYS.between(first.getDate(), last.getDate());
        if (daysBetween <= 0) {
            return 0.0;
        }
        double weeks = daysBetween / 7.0;
        return (last.getWeightKg() - first.getWeightKg()) / weeks;
    }

    public Double calculateLeanMassChangeKg(List<BodyMetrics> entries) {
        if (entries == null || entries.size() < 2) {
            return null;
        }
        List<BodyMetrics> sorted = sortByDate(entries);
        BodyMetrics firstWithBf = null;
        BodyMetrics lastWithBf = null;

        for (BodyMetrics m : sorted) {
            if (m.getLeanBodyMassKg() != null) {
                if (firstWithBf == null) {
                    firstWithBf = m;
                }
                lastWithBf = m;
            }
        }
        if (firstWithBf == null || lastWithBf == null || firstWithBf == lastWithBf) {
            return null;
        }
        return lastWithBf.getLeanBodyMassKg() - firstWithBf.getLeanBodyMassKg();
    }
}
