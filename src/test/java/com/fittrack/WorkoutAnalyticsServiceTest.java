package com.fittrack;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.enums.MuscleGroup;
import com.fittrack.model.workout.Exercise;
import com.fittrack.model.workout.ExerciseLog;
import com.fittrack.model.enums.ExerciseCategory;
import com.fittrack.model.workout.WorkoutSession;
import com.fittrack.model.workout.WorkoutSet;
import com.fittrack.service.WorkoutAnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WorkoutAnalyticsServiceTest {

    private WorkoutAnalyticsService service;
    private WorkoutSession session1;
    private WorkoutSession session2;

    @BeforeEach
    void setUp() {
        service = new WorkoutAnalyticsService();

        Exercise benchPress = new Exercise("Bench Press", ExerciseCategory.COMPOUND, MuscleGroup.CHEST);
        Exercise inclineDb = new Exercise("Incline Dumbbell Press", ExerciseCategory.COMPOUND, MuscleGroup.CHEST);
        Exercise ohp = new Exercise("Overhead Press", ExerciseCategory.COMPOUND, MuscleGroup.SHOULDERS);


        ExerciseLog benchLog1 = new ExerciseLog(benchPress);
        benchLog1.addSet(new WorkoutSet(100.0, 5));  // volume = 500, e1RM = 116.67
        benchLog1.addSet(new WorkoutSet(120.0, 1));  // volume = 120, e1RM = 120.0

        ExerciseLog inclineLog1 = new ExerciseLog(inclineDb);
        inclineLog1.addSet(new WorkoutSet(40.0, 10)); // volume = 400, e1RM = 53.33

        ExerciseLog ohpLog1 = new ExerciseLog(ohp);
        ohpLog1.addSet(new WorkoutSet(60.0, 8));      // volume = 480, e1RM = 76.0

        session1 = new WorkoutSession("Push A");
        session1.addExercise(benchLog1);
        session1.addExercise(inclineLog1);
        session1.addExercise(ohpLog1);

        ExerciseLog benchLog2 = new ExerciseLog(benchPress);
        benchLog2.addSet(new WorkoutSet(100.0, 9));   // e1RM = 130.0

        session2 = new WorkoutSession("Push B");
        session2.addExercise(benchLog2);
    }

    @Test
    void volumeCalculations_aggregateTotalAndByMuscleGroup() {
        assertEquals(1500.0, service.calculateTotalVolume(session1), 0.01);

        Map<MuscleGroup, Double> byGroup = service.calculateVolumeByMuscleGroup(session1);
        assertEquals(2, byGroup.size());
        assertEquals(1020.0, byGroup.get(MuscleGroup.CHEST), 0.01);
        assertEquals(480.0, byGroup.get(MuscleGroup.SHOULDERS), 0.01);
    }

    @Test
    void estimatedOneRepMax_usesExactWeightForSingle_andEpleyOtherwise() {
        assertEquals(120.0, service.calculateEstimatedOneRepMax(new WorkoutSet(120.0, 1)), 0.01);
        assertEquals(100.0 * (1.0 + 5.0 / 30.0),
                service.calculateEstimatedOneRepMax(new WorkoutSet(100.0, 5)), 0.01);
    }

    @Test
    void bestEstimatedOneRepMax_andPersonalRecords_workAcrossSessions() {
        List<WorkoutSession> sessions = List.of(session1, session2);

        assertEquals(130.0, service.getBestEstimatedOneRepMax(sessions, "bench press"), 0.01);
        assertEquals(0.0, service.getBestEstimatedOneRepMax(sessions, "Squat"), 0.01);

        Map<String, Double> prs = service.getPersonalRecordsByExercise(sessions);
        assertEquals(3, prs.size());
        assertEquals(130.0, prs.get("Bench Press"), 0.01);
        assertEquals(40.0 * (1.0 + 10.0 / 30.0), prs.get("Incline Dumbbell Press"), 0.01);
        assertEquals(76.0, prs.get("Overhead Press"), 0.01);
    }

    @Test
    void invalidInputs_throwInvalidMeasurementException() {
        assertThrows(InvalidMeasurementException.class, () -> service.calculateTotalVolume(null));
        assertThrows(InvalidMeasurementException.class, () -> service.calculateExerciseVolume(null));
        assertThrows(InvalidMeasurementException.class, () -> service.calculateVolumeByMuscleGroup(null));
        assertThrows(InvalidMeasurementException.class, () -> service.calculateEstimatedOneRepMax(null));
        assertThrows(InvalidMeasurementException.class,
                () -> service.getBestEstimatedOneRepMax(List.of(session1), "   "));
        assertThrows(InvalidMeasurementException.class, () -> service.getPersonalRecordsByExercise(null));
        assertThrows(InvalidMeasurementException.class, () -> service.calculateTotalCardioCalories(null));
    }
}
