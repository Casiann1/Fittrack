package com.fittrack;

import com.fittrack.repository.DailyLogRepository;
import com.fittrack.repository.InMemoryDailyLogRepository;
import com.fittrack.service.NutritionAnalyticsService;
import com.fittrack.service.ProgressTrackingService;
import com.fittrack.service.WorkoutAnalyticsService;
import com.fittrack.ui.FitTrackFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FitTrackFrame.applyTheme();

            DailyLogRepository dailyLogRepository = new InMemoryDailyLogRepository();
            NutritionAnalyticsService nutritionAnalyticsService = new NutritionAnalyticsService(dailyLogRepository);
            WorkoutAnalyticsService workoutAnalyticsService = new WorkoutAnalyticsService();
            ProgressTrackingService progressTrackingService = new ProgressTrackingService();

            FitTrackFrame frame = new FitTrackFrame(
                    dailyLogRepository,
                    nutritionAnalyticsService,
                    workoutAnalyticsService,
                    progressTrackingService
            );
            frame.setVisible(true);
        });
    }
}
