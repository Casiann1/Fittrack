package com.fittrack.ui;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.exception.LogNotFoundException;
import com.fittrack.model.enums.ActivityLevel;
import com.fittrack.model.enums.ExerciseCategory;
import com.fittrack.model.enums.FitnessGoal;
import com.fittrack.model.enums.Gender;
import com.fittrack.model.enums.MealType;
import com.fittrack.model.enums.Micronutrient;
import com.fittrack.model.enums.MuscleGroup;
import com.fittrack.model.enums.Nutrient;
import com.fittrack.model.nutrition.FoodEntry;
import com.fittrack.model.nutrition.FoodItem;
import com.fittrack.model.nutrition.Meal;
import com.fittrack.model.nutrition.NutrientProfile;
import com.fittrack.model.tracking.DailyLog;
import com.fittrack.model.tracking.UserProfile;
import com.fittrack.model.workout.Exercise;
import com.fittrack.model.workout.ExerciseLog;
import com.fittrack.model.workout.WorkoutSession;
import com.fittrack.model.workout.WorkoutSet;
import com.fittrack.repository.DailyLogRepository;
import com.fittrack.service.NutritionAnalyticsService;
import com.fittrack.service.ProgressTrackingService;
import com.fittrack.service.WorkoutAnalyticsService;
import com.fittrack.strategy.BulkStrategy;
import com.fittrack.strategy.CustomMacroStrategy;
import com.fittrack.strategy.CutStrategy;
import com.fittrack.strategy.MacroTargetStrategy;
import com.fittrack.strategy.MaintenanceStrategy;
import com.fittrack.strategy.NutritionTargets;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleAppController {

    private final DailyLogRepository dailyLogRepository;
    private final NutritionAnalyticsService nutritionAnalyticsService;
    private final WorkoutAnalyticsService workoutAnalyticsService;
    private final ProgressTrackingService progressTrackingService;

    private final Scanner scanner = new Scanner(System.in);
    private final List<FoodItem> foodCatalog = new ArrayList<>();
    private final List<WorkoutSession> workoutSessions = new ArrayList<>();

    private UserProfile userProfile;
    private double currentWeightKg;
    private MacroTargetStrategy macroStrategy;

    public ConsoleAppController(DailyLogRepository dailyLogRepository,
                                NutritionAnalyticsService nutritionAnalyticsService,
                                WorkoutAnalyticsService workoutAnalyticsService,
                                ProgressTrackingService progressTrackingService) {
        if (dailyLogRepository == null || nutritionAnalyticsService == null
                || workoutAnalyticsService == null || progressTrackingService == null) {
            throw new InvalidMeasurementException("Dependentele controller-ului nu pot fi null.");
        }
        this.dailyLogRepository = dailyLogRepository;
        this.nutritionAnalyticsService = nutritionAnalyticsService;
        this.workoutAnalyticsService = workoutAnalyticsService;
        this.progressTrackingService = progressTrackingService;
    }

    public void start() {
        System.out.println("=== FitTrack ===");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Alege o optiune: ");
            try {
                switch (choice) {
                    case 1 -> handleConfigureProfile();
                    case 2 -> handleAddFoodItem();
                    case 3 -> handleLogMeal();
                    case 4 -> handleDailyNutritionReport();
                    case 5 -> handleNutritionAverages();
                    case 6 -> handleLogWorkoutSession();
                    case 7 -> handleWorkoutReport();
                    case 0 -> {
                        running = false;
                        System.out.println("La revedere!");
                    }
                    default -> System.out.println("Optiune invalida.");
                }
            } catch (InvalidMeasurementException | LogNotFoundException e) {
                System.out.println("Eroare: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Configureaza profil si strategie");
        System.out.println("2. Adauga aliment in catalog");
        System.out.println("3. Inregistreaza o masa");
        System.out.println("4. Raport nutritie pe o zi");
        System.out.println("5. Medii nutritie pe interval");
        System.out.println("6. Inregistreaza sesiune de antrenament");
        System.out.println("7. Raport antrenamente si PR-uri");
        System.out.println("0. Iesire");
    }

    private void handleConfigureProfile() {
        String name = readNonEmptyString("Nume: ");
        int age = readInt("Varsta (ani): ");
        double heightCm = readDouble("Inaltime (cm): ");
        double weightKg = readDouble("Greutate curenta (kg): ");
        ActivityLevel activityLevel = readEnum("Nivel de activitate:", ActivityLevel.values());
        FitnessGoal goal = readEnum("Obiectiv:", FitnessGoal.values());
        Gender gender = readEnum("Gen:", Gender.values());

        UserProfile newProfile = new UserProfile(name, age, heightCm, activityLevel, goal, gender);
        MacroTargetStrategy newStrategy = chooseStrategy();

        NutritionTargets targets = newStrategy.calculateTargets(newProfile, weightKg);
        this.userProfile = newProfile;
        this.currentWeightKg = weightKg;
        this.macroStrategy = newStrategy;

        System.out.println("\nProfil salvat: " + newProfile);
        printTargets(targets);
    }

    private MacroTargetStrategy chooseStrategy() {
        while (true) {
            System.out.println("Alege strategia de macro-uri:");
            System.out.println("  1. Cut (-500..-200 kcal)");
            System.out.println("  2. Maintenance");
            System.out.println("  3. Bulk (+200..+500 kcal)");
            System.out.println("  4. Custom");
            int choice = readInt("Optiune: ");

            switch (choice) {
                case 1 -> {
                    int deficit = readInt("Ajustare calorica (ex: -400): ");
                    return new CutStrategy(deficit);
                }
                case 2 -> {
                    return new MaintenanceStrategy();
                }
                case 3 -> {
                    int surplus = readInt("Ajustare calorica (ex: 300): ");
                    return new BulkStrategy(surplus);
                }
                case 4 -> {
                    double protein = readDouble("Proteine (g): ");
                    double carbs = readDouble("Carbohidrati (g): ");
                    double fats = readDouble("Grasimi (g): ");
                    Double fiber = readOptionalDouble("Fibre (g, Enter pentru calcul automat): ");
                    if (fiber == null) {
                        return new CustomMacroStrategy(protein, carbs, fats);
                    }
                    return new CustomMacroStrategy(protein, carbs, fats, fiber);
                }
                default -> System.out.println("Optiune invalida.");
            }
        }
    }

    private void handleAddFoodItem() {
        String name = readNonEmptyString("Nume aliment: ");
        double calories = readDouble("Calorii / 100g: ");
        double protein = readDouble("Proteine (g) / 100g: ");
        double carbs = readDouble("Carbohidrati (g) / 100g: ");
        double fats = readDouble("Grasimi (g) / 100g: ");
        double fiber = readDouble("Fibre (g) / 100g: ");

        Map<Nutrient, Double> micros = new HashMap<>();
        while (readYesNo("Adaugi un micronutrient pentru acest aliment? (d/n): ")) {
            Micronutrient micronutrient = readEnum("Alege micronutrientul:", Micronutrient.values());
            double amount = readDouble("Cantitate / 100g: ");
            micros.put(micronutrient, amount);
        }

        String id = UUID.randomUUID().toString();
        FoodItem food = new FoodItem(id, name, calories, protein, carbs, fats, fiber, new NutrientProfile(micros));
        foodCatalog.add(food);
        System.out.println("Aliment adaugat: " + food);
    }

    private void handleLogMeal() {
        if (foodCatalog.isEmpty()) {
            System.out.println("Catalogul de alimente este gol. Adauga mai intai un aliment.");
            handleAddFoodItem();
        }

        LocalDate date = readLocalDate("Data (YYYY-MM-DD, Enter pentru azi): ");
        MealType mealType = readEnum("Tipul mesei:", MealType.values());

        System.out.println("Alimente disponibile:");
        for (int i = 0; i < foodCatalog.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, foodCatalog.get(i));
        }

        int index;
        while (true) {
            index = readInt("Alege alimentul: ") - 1;
            if (index >= 0 && index < foodCatalog.size()) {
                break;
            }
            System.out.println("Index invalid.");
        }

        double grams = readDouble("Cantitate (g): ");
        FoodItem selected = foodCatalog.get(index);

        DailyLog log = dailyLogRepository.findById(date).orElseGet(() -> new DailyLog(date));
        Meal meal = new Meal(mealType);
        meal.addEntry(new FoodEntry(selected, grams));
        log.addMeal(meal);
        dailyLogRepository.save(log);

        System.out.printf("Masa salvata pentru %s. Total calorii zi: %.1f kcal%n",
                date, log.getTotalCalories());
    }

    private void handleDailyNutritionReport() {
        if (userProfile == null || macroStrategy == null) {
            System.out.println("Configureaza mai intai profilul si strategia (optiunea 1).");
            return;
        }

        LocalDate date = readLocalDate("Data (YYYY-MM-DD, Enter pentru azi): ");
        DailyLog log = nutritionAnalyticsService.getRequiredLog(date);
        NutritionTargets targets = macroStrategy.calculateTargets(userProfile, currentWeightKg);

        System.out.printf("%n--- Raport nutritie (%s) ---%n", date);
        System.out.printf("Calorii:      %.1f / %.1f kcal (ramas: %.1f)%n",
                log.getTotalCalories(), targets.getCalories(),
                nutritionAnalyticsService.getRemainingCalories(log, targets));
        System.out.printf("Proteine:     %.1f / %.1f g (ramas: %.1f)%n",
                log.getTotalProtein(), targets.getProteinGrams(),
                nutritionAnalyticsService.getRemainingProtein(log, targets));
        System.out.printf("Carbohidrati: %.1f / %.1f g (ramas: %.1f)%n",
                log.getTotalCarbs(), targets.getCarbGrams(),
                nutritionAnalyticsService.getRemainingCarbs(log, targets));
        System.out.printf("Grasimi:      %.1f / %.1f g (ramas: %.1f)%n",
                log.getTotalFats(), targets.getFatGrams(),
                nutritionAnalyticsService.getRemainingFats(log, targets));
        System.out.printf("Fibre:        %.1f / %.1f g (ramas: %.1f)%n",
                log.getTotalFiber(), targets.getFiberGrams(),
                nutritionAnalyticsService.getRemainingFiber(log, targets));

        Map<Nutrient, Double> deficiencies = nutritionAnalyticsService.getDeficientNutrients(log, targets, 100.0);
        if (deficiencies.isEmpty()) {
            System.out.println("Deficite (<100%): niciunul.");
        } else {
            System.out.println("Deficite (<100%):");
            for (Map.Entry<Nutrient, Double> entry : deficiencies.entrySet()) {
                System.out.printf("  - %s: %.1f%%%n", entry.getKey(), entry.getValue());
            }
        }

        Map<Nutrient, Double> exceeded = nutritionAnalyticsService.getExceededUpperLimits(log, targets);
        if (exceeded.isEmpty()) {
            System.out.println("Limite maxime depasite: niciuna.");
        } else {
            System.out.println("Limite maxime depasite:");
            for (Map.Entry<Nutrient, Double> entry : exceeded.entrySet()) {
                System.out.printf("  - %s: +%.1f peste limita%n", entry.getKey(), entry.getValue());
            }
        }
    }

    private void handleNutritionAverages() {
        LocalDate start = readLocalDate("Data de inceput (YYYY-MM-DD, Enter pentru azi): ");
        LocalDate end = readLocalDate("Data de sfarsit (YYYY-MM-DD, Enter pentru azi): ");

        System.out.printf("%n--- Medii (%s -> %s) ---%n", start, end);
        System.out.printf("Calorii medii:      %.1f kcal%n",
                nutritionAnalyticsService.calculateAverageCalories(start, end));
        System.out.printf("Proteine medii:     %.1f g%n",
                nutritionAnalyticsService.calculateAverageProtein(start, end));
        System.out.printf("Carbohidrati medii: %.1f g%n",
                nutritionAnalyticsService.calculateAverageCarbs(start, end));
        System.out.printf("Grasimi medii:      %.1f g%n",
                nutritionAnalyticsService.calculateAverageFats(start, end));
    }

    private void handleLogWorkoutSession() {
        String sessionName = readNonEmptyString("Nume sesiune (ex: Push A): ");
        WorkoutSession session = new WorkoutSession(sessionName);

        do {
            String exerciseName = readNonEmptyString("Nume exercitiu: ");
            ExerciseCategory category = readEnum("Categorie exercitiu:", ExerciseCategory.values());
            MuscleGroup group = readEnum("Grupa musculara:", MuscleGroup.values());

            ExerciseLog exerciseLog = new ExerciseLog(new Exercise(exerciseName, category, group));

            do {
                double weight = readDouble("Greutate (kg): ");
                int reps = readInt("Repetari: ");
                exerciseLog.addSet(new WorkoutSet(weight, reps));
            } while (readYesNo("Adaugi inca un set? (d/n): "));

            session.addExercise(exerciseLog);
        } while (readYesNo("Adaugi inca un exercitiu? (d/n): "));

        workoutSessions.add(session);
        System.out.println("Sesiune salvata: " + session);
    }

    private void handleWorkoutReport() {
        if (workoutSessions.isEmpty()) {
            System.out.println("Nu exista sesiuni inregistrate.");
            return;
        }

        System.out.println("\n--- Sesiuni ---");
        for (WorkoutSession session : workoutSessions) {
            System.out.println(session);
            Map<MuscleGroup, Double> byGroup = workoutAnalyticsService.calculateVolumeByMuscleGroup(session);
            for (Map.Entry<MuscleGroup, Double> entry : byGroup.entrySet()) {
                System.out.printf("  - %s: %.1f kg volum%n", entry.getKey(), entry.getValue());
            }
        }

        System.out.println("\n--- PR-uri (e1RM Epley) ---");
        Map<String, Double> prs = workoutAnalyticsService.getPersonalRecordsByExercise(workoutSessions);
        for (Map.Entry<String, Double> entry : prs.entrySet()) {
            System.out.printf("  - %s: %.1f kg%n", entry.getKey(), entry.getValue());
        }

        if (readYesNo("Cauti e1RM pentru un exercitiu specific? (d/n): ")) {
            String query = readNonEmptyString("Nume exercitiu: ");
            double best = workoutAnalyticsService.getBestEstimatedOneRepMax(workoutSessions, query);
            System.out.printf("Cel mai bun e1RM pentru '%s': %.1f kg%n", query, best);
        }
    }

    private void printTargets(NutritionTargets targets) {
        System.out.printf("Tinte zilnice: %.1f kcal | %.1f g P | %.1f g C | %.1f g F | %.1f g fibre%n",
                targets.getCalories(), targets.getProteinGrams(),
                targets.getCarbGrams(), targets.getFatGrams(), targets.getFiberGrams());
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Valoarea nu poate fi goala.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Introdu un numar intreg valid.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Introdu un numar valid.");
            }
        }
    }

    private Double readOptionalDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            if (line.isEmpty()) {
                return null;
            }
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Introdu un numar valid sau lasa gol.");
            }
        }
    }

    private LocalDate readLocalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Format invalid. Foloseste YYYY-MM-DD.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("d") || line.equals("da") || line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("nu") || line.equals("no")) {
                return false;
            }
            System.out.println("Raspunde cu 'd' sau 'n'.");
        }
    }

    private <T extends Enum<T>> T readEnum(String prompt, T[] values) {
        System.out.println(prompt);
        for (int i = 0; i < values.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, values[i].name());
        }
        while (true) {
            int choice = readInt("Alege numarul: ");
            if (choice >= 1 && choice <= values.length) {
                return values[choice - 1];
            }
            System.out.println("Optiune invalida. Incearca din nou.");
        }
    }
}
