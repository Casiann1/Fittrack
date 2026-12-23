package com.fittrack.service;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.MuscleGroup;
import com.fittrack.model.workout.ExerciseLog;
import com.fittrack.model.workout.WorkoutSession;
import com.fittrack.model.workout.WorkoutSet;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkoutAnalyticsService {

    public double calculateTotalVolume(WorkoutSession session) {
        if (session == null) {
            throw new InvalidMeasurementException("WorkoutSession nu poate fi null.");
        }
        return session.getTotalVolume();
    }

    public double calculateExerciseVolume(ExerciseLog log) {
        if (log == null) {
            throw new InvalidMeasurementException("ExerciseLog nu poate fi null.");
        }
        return log.getTotalVolume();
    }

    public Map<MuscleGroup, Double> calculateVolumeByMuscleGroup(WorkoutSession session) {
        if (session == null) {
            throw new InvalidMeasurementException("WorkoutSession nu poate fi null.");
        }
        Map<MuscleGroup, Double> volumeByGroup = new EnumMap<>(MuscleGroup.class);

        for (ExerciseLog log : session.getExerciseLog()) {
            MuscleGroup group = log.getExercise().getMuscleGroup();
            volumeByGroup.merge(group, log.getTotalVolume(), Double::sum);
        }
        return volumeByGroup;
    }

    public double calculateEstimatedOneRepMax(WorkoutSet set) {
        if (set == null) {
            throw new InvalidMeasurementException("WorkoutSet nu poate fi null.");
        }
        if (set.getReps() == 1) {
            return set.getWeightKg();
        }
        // Formula Epley: w * (1 + reps / 30)
        return set.getWeightKg() * (1.0 + set.getReps() / 30.0);
    }

    public double getBestEstimatedOneRepMax(List<WorkoutSession> sessions, String exerciseName) {
        if (sessions == null || exerciseName == null || exerciseName.isBlank()) {
            throw new InvalidMeasurementException("Sesiunile si numele exercitiului nu pot fi goale.");
        }
        double best = 0.0;
        for (WorkoutSession session : sessions) {
            for (ExerciseLog log : session.getExerciseLog()) {
                if (!log.getExercise().getName().equalsIgnoreCase(exerciseName)) {
                    continue;
                }
                for (WorkoutSet set : log.getSets()) {
                    best = Math.max(best, calculateEstimatedOneRepMax(set));
                }
            }
        }
        return best;
    }

    public Map<String, Double> getPersonalRecordsByExercise(List<WorkoutSession> sessions) {
        if (sessions == null) {
            throw new InvalidMeasurementException("Lista de sesiuni nu poate fi null.");
        }
        Map<String, Double> prs = new HashMap<>();
        for (WorkoutSession session : sessions) {
            for (ExerciseLog log : session.getExerciseLog()) {
                String name = log.getExercise().getName();
                for (WorkoutSet set : log.getSets()) {
                    double e1rm = calculateEstimatedOneRepMax(set);
                    prs.merge(name, e1rm, Math::max);
                }
            }
        }
        return prs;
    }

    public double calculateTotalCardioCalories(WorkoutSession session) {
        if (session == null) {
            throw new InvalidMeasurementException("WorkoutSession nu poate fi null.");
        }
        return session.getTotalCardioCalories();
    }
}
