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

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FitTrackFrame extends JFrame {

    private static final Color BG_DARK = new Color(30, 31, 34);
    private static final Color CARD_BG = new Color(43, 45, 48);
    private static final Color INPUT_BG = new Color(56, 58, 64);
    private static final Color BORDER_COLOR = new Color(75, 78, 86);
    private static final Color TEXT_PRIMARY = new Color(230, 232, 235);
    private static final Color TEXT_SECONDARY = new Color(165, 170, 178);
    private static final Color ACCENT = new Color(76, 141, 246);
    private static final Color SUCCESS = new Color(102, 187, 106);
    private static final Color DANGER = new Color(224, 108, 117);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_CARD_VALUE = new Font("SansSerif", Font.BOLD, 20);
    private static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 13);

    private final DailyLogRepository dailyLogRepository;
    private final NutritionAnalyticsService nutritionAnalyticsService;
    private final WorkoutAnalyticsService workoutAnalyticsService;
    private final ProgressTrackingService progressTrackingService;

    private final List<FoodItem> foodCatalog = new ArrayList<>();
    private final List<WorkoutSession> workoutSessions = new ArrayList<>();

    private final Map<Nutrient, Double> pendingMicros = new HashMap<>();
    private final List<WorkoutSet> pendingSets = new ArrayList<>();
    private final List<ExerciseLog> pendingExercises = new ArrayList<>();

    private UserProfile userProfile;
    private double currentWeightKg;
    private MacroTargetStrategy macroStrategy;

    // Tab 1: Profil & Tinte
    private JTextField nameField;
    private JTextField ageField;
    private JTextField heightField;
    private JTextField weightField;
    private JComboBox<ActivityLevel> activityCombo;
    private JComboBox<FitnessGoal> goalCombo;
    private JComboBox<Gender> genderCombo;
    private JComboBox<String> strategyCombo;
    private JTextField adjustmentField;
    private JTextField customProteinField;
    private JTextField customCarbsField;
    private JTextField customFatsField;
    private JTextField customFiberField;
    private JLabel caloriesTargetValue;
    private JLabel proteinTargetValue;
    private JLabel carbsTargetValue;
    private JLabel fatsTargetValue;
    private JLabel fiberTargetValue;
    private JLabel profileStatusLabel;

    // Tab 2: Nutritie & Alimente
    private JTextField foodNameField;
    private JTextField foodCalField;
    private JTextField foodProteinField;
    private JTextField foodCarbsField;
    private JTextField foodFatsField;
    private JTextField foodFiberField;
    private JComboBox<Micronutrient> microCombo;
    private JTextField microAmountField;
    private DefaultTableModel pendingMicrosModel;
    private JTextField mealDateField;
    private JComboBox<MealType> mealTypeCombo;
    private JComboBox<FoodItem> foodSelectCombo;
    private JTextField mealGramsField;
    private JTextArea nutritionLogPreview;

    // Tab 3: Raport Nutritie
    private JTextField reportDateField;
    private JProgressBar calBar;
    private JProgressBar protBar;
    private JProgressBar carbBar;
    private JProgressBar fatBar;
    private JProgressBar fiberBar;
    private DefaultTableModel deficiencyModel;
    private DefaultTableModel exceededModel;
    private JTextField avgStartField;
    private JTextField avgEndField;
    private JLabel avgResultLabel;

    // Tab 4: Antrenamente & PR-uri
    private JTextField sessionNameField;
    private JTextField exerciseNameField;
    private JComboBox<ExerciseCategory> exerciseCategoryCombo;
    private JComboBox<MuscleGroup> muscleGroupCombo;
    private JTextField setWeightField;
    private JTextField setRepsField;
    private DefaultTableModel pendingSetsModel;
    private DefaultTableModel pendingExercisesModel;
    private JTextArea workoutReportArea;
    private JTextField prSearchField;
    private JLabel prSearchResultLabel;

    public FitTrackFrame(DailyLogRepository dailyLogRepository,
                         NutritionAnalyticsService nutritionAnalyticsService,
                         WorkoutAnalyticsService workoutAnalyticsService,
                         ProgressTrackingService progressTrackingService) {
        if (dailyLogRepository == null || nutritionAnalyticsService == null
                || workoutAnalyticsService == null || progressTrackingService == null) {
            throw new InvalidMeasurementException("Dependentele interfetei nu pot fi null.");
        }
        this.dailyLogRepository = dailyLogRepository;
        this.nutritionAnalyticsService = nutritionAnalyticsService;
        this.workoutAnalyticsService = workoutAnalyticsService;
        this.progressTrackingService = progressTrackingService;

        setTitle("FitTrack");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760);
        setMinimumSize(new Dimension(960, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_PRIMARY);

        tabs.addTab("Profil & Tinte", buildProfileTab());
        tabs.addTab("Nutritie & Alimente", buildFoodAndMealTab());
        tabs.addTab("Raport Nutritie", buildNutritionReportTab());
        tabs.addTab("Antrenamente & PR-uri", buildWorkoutTab());

        add(tabs, BorderLayout.CENTER);
    }

    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.background", CARD_BG);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", BG_DARK);
        UIManager.put("TabbedPane.contentAreaColor", BG_DARK);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", INPUT_BG);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
    }

    // ==================== TAB 1: PROFIL & TINTE ====================

    private JPanel buildProfileTab() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel formCard = createCardPanel("Configurare profil si strategie");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        nameField = createTextField("Casian");
        ageField = createTextField("20");
        heightField = createTextField("176");
        weightField = createTextField("90");
        activityCombo = createComboBox(ActivityLevel.values());
        goalCombo = createComboBox(FitnessGoal.values());
        genderCombo = createComboBox(Gender.values());

        strategyCombo = createComboBox(new String[]{"Cut", "Maintenance", "Bulk", "Custom"});
        adjustmentField = createTextField("-400");
        customProteinField = createTextField("180");
        customCarbsField = createTextField("250");
        customFatsField = createTextField("75");
        customFiberField = createTextField("");

        int r = 0;
        addFormRow(form, r++, "Nume:", nameField, "Varsta (ani):", ageField);
        addFormRow(form, r++, "Inaltime (cm):", heightField, "Greutate curenta (kg):", weightField);
        addFormRow(form, r++, "Activitate:", activityCombo, "Obiectiv:", goalCombo);
        addFormRow(form, r++, "Gen:", genderCombo, "Strategie:", strategyCombo);
        addFormRow(form, r++, "Ajustare kcal (Cut/Bulk):", adjustmentField, "Fibre custom (optional):", customFiberField);
        addFormRow(form, r++, "Proteine custom (g):", customProteinField, "Carbo custom (g):", customCarbsField);
        addFormRow(form, r, "Grasimi custom (g):", customFatsField, "", new JLabel());

        strategyCombo.addActionListener(e -> updateStrategyFields());
        updateStrategyFields();

        JButton saveBtn = createPrimaryButton("Calculeaza & Salveaza profilul");
        saveBtn.addActionListener(e -> handleSaveProfile());

        profileStatusLabel = new JLabel("Profilul nu este inca salvat.");
        profileStatusLabel.setForeground(TEXT_SECONDARY);
        profileStatusLabel.setFont(FONT_REGULAR);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        btnRow.setOpaque(false);
        btnRow.add(saveBtn);
        btnRow.add(profileStatusLabel);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        JPanel targetsCard = createCardPanel("Tinte zilnice calculate");
        JPanel cardsGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        cardsGrid.setOpaque(false);

        caloriesTargetValue = createStatValueLabel("-");
        proteinTargetValue = createStatValueLabel("-");
        carbsTargetValue = createStatValueLabel("-");
        fatsTargetValue = createStatValueLabel("-");
        fiberTargetValue = createStatValueLabel("-");

        cardsGrid.add(createStatBox("Calorii", caloriesTargetValue, ACCENT));
        cardsGrid.add(createStatBox("Proteine", proteinTargetValue, SUCCESS));
        cardsGrid.add(createStatBox("Carbohidrati", carbsTargetValue, new Color(229, 192, 123)));
        cardsGrid.add(createStatBox("Grasimi", fatsTargetValue, new Color(198, 120, 221)));
        cardsGrid.add(createStatBox("Fibre", fiberTargetValue, new Color(86, 182, 194)));

        targetsCard.add(cardsGrid, BorderLayout.CENTER);

        root.add(formCard, BorderLayout.CENTER);
        root.add(targetsCard, BorderLayout.SOUTH);
        return root;
    }

    private void updateStrategyFields() {
        String selected = (String) strategyCombo.getSelectedItem();
        boolean isCutOrBulk = "Cut".equals(selected) || "Bulk".equals(selected);
        boolean isCustom = "Custom".equals(selected);

        adjustmentField.setEnabled(isCutOrBulk);
        if ("Cut".equals(selected)) {
            adjustmentField.setText("-400");
        } else if ("Bulk".equals(selected)) {
            adjustmentField.setText("300");
        }

        customProteinField.setEnabled(isCustom);
        customCarbsField.setEnabled(isCustom);
        customFatsField.setEnabled(isCustom);
        customFiberField.setEnabled(isCustom);
    }

    private void handleSaveProfile() {
        try {
            String name = requireNonEmpty(nameField, "Numele");
            int age = parseInt(ageField, "Varsta");
            double height = parseDouble(heightField, "Inaltimea");
            double weight = parseDouble(weightField, "Greutatea");

            UserProfile newProfile = new UserProfile(
                    name,
                    age,
                    height,
                    (ActivityLevel) activityCombo.getSelectedItem(),
                    (FitnessGoal) goalCombo.getSelectedItem(),
                    (Gender) genderCombo.getSelectedItem()
            );

            MacroTargetStrategy newStrategy = buildSelectedStrategy();
            NutritionTargets targets = newStrategy.calculateTargets(newProfile, weight);

            this.userProfile = newProfile;
            this.currentWeightKg = weight;
            this.macroStrategy = newStrategy;

            caloriesTargetValue.setText(String.format("%.0f kcal", targets.getCalories()));
            proteinTargetValue.setText(String.format("%.1f g", targets.getProteinGrams()));
            carbsTargetValue.setText(String.format("%.1f g", targets.getCarbGrams()));
            fatsTargetValue.setText(String.format("%.1f g", targets.getFatGrams()));
            fiberTargetValue.setText(String.format("%.1f g", targets.getFiberGrams()));

            profileStatusLabel.setText("Salvat: " + name + " | strategie: " + strategyCombo.getSelectedItem());
            profileStatusLabel.setForeground(SUCCESS);
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private MacroTargetStrategy buildSelectedStrategy() {
        String selected = (String) strategyCombo.getSelectedItem();
        if ("Cut".equals(selected)) {
            return new CutStrategy(parseInt(adjustmentField, "Ajustarea calorica"));
        }
        if ("Bulk".equals(selected)) {
            return new BulkStrategy(parseInt(adjustmentField, "Ajustarea calorica"));
        }
        if ("Maintenance".equals(selected)) {
            return new MaintenanceStrategy();
        }
        double protein = parseDouble(customProteinField, "Proteine custom");
        double carbs = parseDouble(customCarbsField, "Carbohidrati custom");
        double fats = parseDouble(customFatsField, "Grasimi custom");
        String fiberRaw = customFiberField.getText().trim();
        if (fiberRaw.isEmpty()) {
            return new CustomMacroStrategy(protein, carbs, fats);
        }
        double fiber = parseDouble(customFiberField, "Fibre custom");
        return new CustomMacroStrategy(protein, carbs, fats, fiber);
    }

    // ==================== TAB 2: NUTRITIE & ALIMENTE ====================

    private JPanel buildFoodAndMealTab() {
        JPanel root = new JPanel(new GridLayout(1, 2, 16, 16));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Left: Adauga aliment
        JPanel foodCard = createCardPanel("Adauga aliment in catalog (valori / 100g)");
        JPanel foodForm = new JPanel(new GridBagLayout());
        foodForm.setOpaque(false);

        foodNameField = createTextField("");
        foodCalField = createTextField("");
        foodProteinField = createTextField("");
        foodCarbsField = createTextField("");
        foodFatsField = createTextField("");
        foodFiberField = createTextField("0");

        int r = 0;
        addSingleRow(foodForm, r++, "Nume aliment:", foodNameField);
        addSingleRow(foodForm, r++, "Calorii (kcal):", foodCalField);
        addSingleRow(foodForm, r++, "Proteine (g):", foodProteinField);
        addSingleRow(foodForm, r++, "Carbohidrati (g):", foodCarbsField);
        addSingleRow(foodForm, r++, "Grasimi (g):", foodFatsField);
        addSingleRow(foodForm, r, "Fibre (g):", foodFiberField);

        JPanel microPanel = new JPanel(new BorderLayout(8, 8));
        microPanel.setOpaque(false);
        microPanel.setBorder(new EmptyBorder(12, 0, 8, 0));

        JPanel microInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        microInput.setOpaque(false);
        microCombo = createComboBox(Micronutrient.values());
        microAmountField = createTextField("");
        microAmountField.setPreferredSize(new Dimension(80, 30));
        JButton addMicroBtn = createSecondaryButton("+ Micro");
        addMicroBtn.addActionListener(e -> handleAddMicro());
        JButton clearMicroBtn = createSecondaryButton("Goleste");
        clearMicroBtn.addActionListener(e -> {
            pendingMicros.clear();
            pendingMicrosModel.setRowCount(0);
        });

        microInput.add(microCombo);
        microInput.add(microAmountField);
        microInput.add(addMicroBtn);
        microInput.add(clearMicroBtn);

        pendingMicrosModel = createReadOnlyModel("Micronutrient", "Cantitate / 100g");
        JTable microsTable = createStyledTable(pendingMicrosModel);
        JScrollPane microsScroll = createDarkScroll(microsTable);
        microsScroll.setPreferredSize(new Dimension(100, 130));

        microPanel.add(microInput, BorderLayout.NORTH);
        microPanel.add(microsScroll, BorderLayout.CENTER);

        JButton saveFoodBtn = createPrimaryButton("Salveaza alimentul in catalog");
        saveFoodBtn.addActionListener(e -> handleSaveFood());

        JPanel leftCenter = new JPanel(new BorderLayout());
        leftCenter.setOpaque(false);
        leftCenter.add(foodForm, BorderLayout.NORTH);
        leftCenter.add(microPanel, BorderLayout.CENTER);

        foodCard.add(leftCenter, BorderLayout.CENTER);
        foodCard.add(saveFoodBtn, BorderLayout.SOUTH);

        // Right: Inregistreaza masa
        JPanel mealCard = createCardPanel("Inregistreaza o masa");
        JPanel mealForm = new JPanel(new GridBagLayout());
        mealForm.setOpaque(false);

        mealDateField = createTextField(LocalDate.now().toString());
        mealTypeCombo = createComboBox(MealType.values());
        foodSelectCombo = createComboBox(new FoodItem[0]);
        mealGramsField = createTextField("200");

        int mr = 0;
        addSingleRow(mealForm, mr++, "Data (YYYY-MM-DD):", mealDateField);
        addSingleRow(mealForm, mr++, "Tipul mesei:", mealTypeCombo);
        addSingleRow(mealForm, mr++, "Aliment:", foodSelectCombo);
        addSingleRow(mealForm, mr, "Cantitate (g):", mealGramsField);

        JButton logMealBtn = createPrimaryButton("Adauga masa in jurnal");
        logMealBtn.addActionListener(e -> handleLogMeal());

        JPanel mealTop = new JPanel(new BorderLayout(8, 12));
        mealTop.setOpaque(false);
        mealTop.add(mealForm, BorderLayout.CENTER);
        mealTop.add(logMealBtn, BorderLayout.SOUTH);

        nutritionLogPreview = new JTextArea();
        nutritionLogPreview.setEditable(false);
        nutritionLogPreview.setBackground(INPUT_BG);
        nutritionLogPreview.setForeground(TEXT_PRIMARY);
        nutritionLogPreview.setFont(FONT_MONO);
        nutritionLogPreview.setBorder(new EmptyBorder(10, 10, 10, 10));
        nutritionLogPreview.setText("Adauga un aliment si inregistreaza prima masa...");

        JPanel previewWrap = new JPanel(new BorderLayout(6, 6));
        previewWrap.setOpaque(false);
        previewWrap.setBorder(new EmptyBorder(14, 0, 0, 0));
        JLabel previewTitle = new JLabel("Activitate jurnal");
        previewTitle.setFont(FONT_BOLD);
        previewTitle.setForeground(TEXT_SECONDARY);
        previewWrap.add(previewTitle, BorderLayout.NORTH);
        previewWrap.add(createDarkScroll(nutritionLogPreview), BorderLayout.CENTER);

        mealCard.add(mealTop, BorderLayout.NORTH);
        mealCard.add(previewWrap, BorderLayout.CENTER);

        root.add(foodCard);
        root.add(mealCard);
        return root;
    }

    private void handleAddMicro() {
        try {
            Micronutrient micro = (Micronutrient) microCombo.getSelectedItem();
            double amount = parseDouble(microAmountField, "Cantitatea micronutrientului");
            if (amount < 0) {
                throw new InvalidMeasurementException("Cantitatea nu poate fi negativa.");
            }
            pendingMicros.put(micro, amount);
            pendingMicrosModel.setRowCount(0);
            for (Map.Entry<Nutrient, Double> entry : pendingMicros.entrySet()) {
                pendingMicrosModel.addRow(new Object[]{entry.getKey().toString(), String.format("%.2f", entry.getValue())});
            }
            microAmountField.setText("");
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveFood() {
        try {
            String name = requireNonEmpty(foodNameField, "Numele alimentului");
            double cal = parseDouble(foodCalField, "Caloriile");
            double p = parseDouble(foodProteinField, "Proteinele");
            double c = parseDouble(foodCarbsField, "Carbohidratii");
            double f = parseDouble(foodFatsField, "Grasimile");
            double fiber = parseDouble(foodFiberField, "Fibrele");

            FoodItem food = new FoodItem(
                    UUID.randomUUID().toString(),
                    name, cal, p, c, f, fiber,
                    new NutrientProfile(new HashMap<>(pendingMicros))
            );
            foodCatalog.add(food);
            foodSelectCombo.addItem(food);
            foodSelectCombo.setSelectedItem(food);

            nutritionLogPreview.append("\n[+] Aliment adaugat: " + food);

            foodNameField.setText("");
            foodCalField.setText("");
            foodProteinField.setText("");
            foodCarbsField.setText("");
            foodFatsField.setText("");
            foodFiberField.setText("0");
            pendingMicros.clear();
            pendingMicrosModel.setRowCount(0);
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleLogMeal() {
        try {
            FoodItem selected = (FoodItem) foodSelectCombo.getSelectedItem();
            if (selected == null) {
                throw new InvalidMeasurementException("Adauga mai intai un aliment in catalog (partea stanga).");
            }
            LocalDate date = parseDate(mealDateField);
            MealType mealType = (MealType) mealTypeCombo.getSelectedItem();
            double grams = parseDouble(mealGramsField, "Cantitatea in grame");

            DailyLog log = dailyLogRepository.findById(date).orElseGet(() -> new DailyLog(date));
            Meal meal = new Meal(mealType);
            meal.addEntry(new FoodEntry(selected, grams));
            log.addMeal(meal);
            dailyLogRepository.save(log);

            nutritionLogPreview.append(String.format(
                    "%n[%s] %s - %.1fg | Total zi: %.1f kcal (P: %.1fg, C: %.1fg, F: %.1fg)",
                    date, mealType, grams,
                    log.getTotalCalories(), log.getTotalProtein(),
                    log.getTotalCarbs(), log.getTotalFats()
            ));
            reportDateField.setText(date.toString());
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== TAB 3: RAPORT NUTRITIE ====================

    private JPanel buildNutritionReportTab() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        topBar.setOpaque(false);
        reportDateField = createTextField(LocalDate.now().toString());
        reportDateField.setPreferredSize(new Dimension(130, 32));
        JButton loadBtn = createPrimaryButton("Incarca raportul zilei");
        loadBtn.addActionListener(e -> handleLoadNutritionReport());
        topBar.add(new JLabel("Data (YYYY-MM-DD):"));
        topBar.add(reportDateField);
        topBar.add(loadBtn);

        JPanel barsCard = createCardPanel("Progres zilnic fata de tinte");
        JPanel barsPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        barsPanel.setOpaque(false);

        calBar = createMacroBar(ACCENT);
        protBar = createMacroBar(SUCCESS);
        carbBar = createMacroBar(new Color(229, 192, 123));
        fatBar = createMacroBar(new Color(198, 120, 221));
        fiberBar = createMacroBar(new Color(86, 182, 194));

        barsPanel.add(wrapLabeledBar("Calorii", calBar));
        barsPanel.add(wrapLabeledBar("Proteine", protBar));
        barsPanel.add(wrapLabeledBar("Carbohidrati", carbBar));
        barsPanel.add(wrapLabeledBar("Grasimi", fatBar));
        barsPanel.add(wrapLabeledBar("Fibre", fiberBar));
        barsCard.add(barsPanel, BorderLayout.CENTER);

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 16, 16));
        tablesRow.setOpaque(false);

        deficiencyModel = createReadOnlyModel("Nutrient", "Atingere (%)");
        JPanel defCard = createCardPanel("Deficite (< 100%)");
        defCard.add(createDarkScroll(createStyledTable(deficiencyModel)), BorderLayout.CENTER);

        exceededModel = createReadOnlyModel("Nutrient", "Depasire peste limita");
        JPanel excCard = createCardPanel("Limite maxime depasite");
        excCard.add(createDarkScroll(createStyledTable(exceededModel)), BorderLayout.CENTER);

        tablesRow.add(defCard);
        tablesRow.add(excCard);

        JPanel avgCard = createCardPanel("Medii nutritie pe interval");
        JPanel avgRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        avgRow.setOpaque(false);
        avgStartField = createTextField(LocalDate.now().minusDays(6).toString());
        avgStartField.setPreferredSize(new Dimension(120, 30));
        avgEndField = createTextField(LocalDate.now().toString());
        avgEndField.setPreferredSize(new Dimension(120, 30));
        JButton avgBtn = createSecondaryButton("Calculeaza medii");
        avgBtn.addActionListener(e -> handleCalculateAverages());
        avgResultLabel = new JLabel("Selecteaza intervalul si apasa Calculeaza.");
        avgResultLabel.setForeground(TEXT_SECONDARY);
        avgResultLabel.setFont(FONT_BOLD);

        avgRow.add(new JLabel("De la:"));
        avgRow.add(avgStartField);
        avgRow.add(new JLabel("Pana la:"));
        avgRow.add(avgEndField);
        avgRow.add(avgBtn);
        avgRow.add(avgResultLabel);
        avgCard.add(avgRow, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.add(barsCard, BorderLayout.NORTH);
        center.add(tablesRow, BorderLayout.CENTER);

        root.add(topBar, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(avgCard, BorderLayout.SOUTH);
        return root;
    }

    private void handleLoadNutritionReport() {
        try {
            if (userProfile == null || macroStrategy == null) {
                throw new InvalidMeasurementException("Configureaza si salveaza mai intai profilul in tab-ul 'Profil & Tinte'.");
            }
            LocalDate date = parseDate(reportDateField);
            DailyLog log = nutritionAnalyticsService.getRequiredLog(date);
            NutritionTargets targets = macroStrategy.calculateTargets(userProfile, currentWeightKg);

            updateProgressBar(calBar, log.getTotalCalories(), targets.getCalories(),
                    nutritionAnalyticsService.getRemainingCalories(log, targets), "kcal", ACCENT);
            updateProgressBar(protBar, log.getTotalProtein(), targets.getProteinGrams(),
                    nutritionAnalyticsService.getRemainingProtein(log, targets), "g", SUCCESS);
            updateProgressBar(carbBar, log.getTotalCarbs(), targets.getCarbGrams(),
                    nutritionAnalyticsService.getRemainingCarbs(log, targets), "g", new Color(229, 192, 123));
            updateProgressBar(fatBar, log.getTotalFats(), targets.getFatGrams(),
                    nutritionAnalyticsService.getRemainingFats(log, targets), "g", new Color(198, 120, 221));
            updateProgressBar(fiberBar, log.getTotalFiber(), targets.getFiberGrams(),
                    nutritionAnalyticsService.getRemainingFiber(log, targets), "g", new Color(86, 182, 194));

            deficiencyModel.setRowCount(0);
            Map<Nutrient, Double> deficiencies = nutritionAnalyticsService.getDeficientNutrients(log, targets, 100.0);
            for (Map.Entry<Nutrient, Double> entry : deficiencies.entrySet()) {
                deficiencyModel.addRow(new Object[]{entry.getKey().toString(), String.format("%.1f%%", entry.getValue())});
            }

            exceededModel.setRowCount(0);
            Map<Nutrient, Double> exceeded = nutritionAnalyticsService.getExceededUpperLimits(log, targets);
            for (Map.Entry<Nutrient, Double> entry : exceeded.entrySet()) {
                exceededModel.addRow(new Object[]{entry.getKey().toString(), String.format("+%.1f", entry.getValue())});
            }
        } catch (InvalidMeasurementException | LogNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCalculateAverages() {
        try {
            LocalDate start = parseDate(avgStartField);
            LocalDate end = parseDate(avgEndField);
            double kcal = nutritionAnalyticsService.calculateAverageCalories(start, end);
            double p = nutritionAnalyticsService.calculateAverageProtein(start, end);
            double c = nutritionAnalyticsService.calculateAverageCarbs(start, end);
            double f = nutritionAnalyticsService.calculateAverageFats(start, end);

            avgResultLabel.setText(String.format("%.1f kcal | %.1fg P | %.1fg C | %.1fg F", kcal, p, c, f));
            avgResultLabel.setForeground(TEXT_PRIMARY);
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== TAB 4: ANTRENAMENTE & PR-URI ====================

    private JPanel buildWorkoutTab() {
        JPanel root = new JPanel(new GridLayout(1, 2, 16, 16));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Left: Constructor sesiune
        JPanel builderCard = createCardPanel("Inregistreaza sesiune de antrenament");
        JPanel topForm = new JPanel(new GridBagLayout());
        topForm.setOpaque(false);

        sessionNameField = createTextField("Push A");
        exerciseNameField = createTextField("Bench Press");
        exerciseCategoryCombo = createComboBox(ExerciseCategory.values());
        muscleGroupCombo = createComboBox(MuscleGroup.values());

        int r = 0;
        addSingleRow(topForm, r++, "Nume sesiune:", sessionNameField);
        addSingleRow(topForm, r++, "Nume exercitiu:", exerciseNameField);
        addSingleRow(topForm, r++, "Categorie:", exerciseCategoryCombo);
        addSingleRow(topForm, r, "Grupa musculara:", muscleGroupCombo);

        JPanel setBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        setBar.setOpaque(false);
        setWeightField = createTextField("100");
        setWeightField.setPreferredSize(new Dimension(70, 30));
        setRepsField = createTextField("8");
        setRepsField.setPreferredSize(new Dimension(55, 30));
        JButton addSetBtn = createSecondaryButton("+ Set");
        addSetBtn.addActionListener(e -> handleAddSet());
        JButton addExerciseBtn = createSecondaryButton("Adauga exercitiu");
        addExerciseBtn.addActionListener(e -> handleAddExerciseToSession());

        setBar.add(new JLabel("Kg:"));
        setBar.add(setWeightField);
        setBar.add(new JLabel("Reps:"));
        setBar.add(setRepsField);
        setBar.add(addSetBtn);
        setBar.add(addExerciseBtn);

        pendingSetsModel = createReadOnlyModel("Greutate (kg)", "Repetari", "Volum (kg)");
        pendingExercisesModel = createReadOnlyModel("Exercitiu", "Seturi", "Volum (kg)");

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        tablesPanel.setOpaque(false);
        tablesPanel.add(createDarkScroll(createStyledTable(pendingSetsModel)));
        tablesPanel.add(createDarkScroll(createStyledTable(pendingExercisesModel)));

        JButton saveSessionBtn = createPrimaryButton("Salveaza sesiunea");
        saveSessionBtn.addActionListener(e -> handleSaveSession());

        JPanel centerBuilder = new JPanel(new BorderLayout(8, 8));
        centerBuilder.setOpaque(false);
        centerBuilder.add(setBar, BorderLayout.NORTH);
        centerBuilder.add(tablesPanel, BorderLayout.CENTER);

        builderCard.add(topForm, BorderLayout.NORTH);
        builderCard.add(centerBuilder, BorderLayout.CENTER);
        builderCard.add(saveSessionBtn, BorderLayout.SOUTH);

        // Right: Raport sesiuni & PR-uri
        JPanel reportCard = createCardPanel("Raport antrenamente, Volum & PR-uri (e1RM Epley)");
        workoutReportArea = new JTextArea();
        workoutReportArea.setEditable(false);
        workoutReportArea.setBackground(INPUT_BG);
        workoutReportArea.setForeground(TEXT_PRIMARY);
        workoutReportArea.setFont(FONT_MONO);
        workoutReportArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        workoutReportArea.setText("Nu exista inca sesiuni salvate.");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchPanel.setOpaque(false);
        prSearchField = createTextField("");
        prSearchField.setPreferredSize(new Dimension(150, 30));
        JButton searchBtn = createSecondaryButton("Cauta e1RM");
        searchBtn.addActionListener(e -> handleSearchBestPr());
        prSearchResultLabel = new JLabel("");
        prSearchResultLabel.setForeground(SUCCESS);
        prSearchResultLabel.setFont(FONT_BOLD);

        searchPanel.add(new JLabel("Exercitiu:"));
        searchPanel.add(prSearchField);
        searchPanel.add(searchBtn);
        searchPanel.add(prSearchResultLabel);

        reportCard.add(createDarkScroll(workoutReportArea), BorderLayout.CENTER);
        reportCard.add(searchPanel, BorderLayout.SOUTH);

        root.add(builderCard);
        root.add(reportCard);
        return root;
    }

    private void handleAddSet() {
        try {
            double weight = parseDouble(setWeightField, "Greutatea");
            int reps = parseInt(setRepsField, "Numarul de repetari");
            WorkoutSet set = new WorkoutSet(weight, reps);
            pendingSets.add(set);
            pendingSetsModel.addRow(new Object[]{
                    String.format("%.1f", set.getWeightKg()),
                    set.getReps(),
                    String.format("%.1f", set.getVolume())
            });
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddExerciseToSession() {
        try {
            String exName = requireNonEmpty(exerciseNameField, "Numele exercitiului");
            if (pendingSets.isEmpty()) {
                throw new InvalidMeasurementException("Adauga cel putin un set inainte de a adauga exercitiul.");
            }
            Exercise exercise = new Exercise(
                    exName,
                    (ExerciseCategory) exerciseCategoryCombo.getSelectedItem(),
                    (MuscleGroup) muscleGroupCombo.getSelectedItem()
            );
            ExerciseLog log = new ExerciseLog(exercise);
            for (WorkoutSet set : pendingSets) {
                log.addSet(set);
            }
            pendingExercises.add(log);
            pendingExercisesModel.addRow(new Object[]{
                    exercise.getName(),
                    log.getTotalSets(),
                    String.format("%.1f", log.getTotalVolume())
            });
            pendingSets.clear();
            pendingSetsModel.setRowCount(0);
            exerciseNameField.setText("");
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveSession() {
        try {
            String sName = requireNonEmpty(sessionNameField, "Numele sesiunii");
            if (pendingExercises.isEmpty()) {
                throw new InvalidMeasurementException("Adauga cel putin un exercitiu in sesiune.");
            }
            WorkoutSession session = new WorkoutSession(sName);
            for (ExerciseLog log : pendingExercises) {
                session.addExercise(log);
            }
            workoutSessions.add(session);
            pendingExercises.clear();
            pendingExercisesModel.setRowCount(0);
            refreshWorkoutReport();
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshWorkoutReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Sesiuni ===\n");
        for (WorkoutSession session : workoutSessions) {
            sb.append(session).append('\n');
            Map<MuscleGroup, Double> byGroup = workoutAnalyticsService.calculateVolumeByMuscleGroup(session);
            for (Map.Entry<MuscleGroup, Double> entry : byGroup.entrySet()) {
                sb.append(String.format("  - %s: %.1f kg volum%n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("\n=== PR-uri (e1RM Epley) ===\n");
        Map<String, Double> prs = workoutAnalyticsService.getPersonalRecordsByExercise(workoutSessions);
        for (Map.Entry<String, Double> entry : prs.entrySet()) {
            sb.append(String.format("  - %s: %.1f kg%n", entry.getKey(), entry.getValue()));
        }
        workoutReportArea.setText(sb.toString());
    }

    private void handleSearchBestPr() {
        try {
            String query = requireNonEmpty(prSearchField, "Numele exercitiului");
            double best = workoutAnalyticsService.getBestEstimatedOneRepMax(workoutSessions, query);
            prSearchResultLabel.setText(String.format("e1RM: %.1f kg", best));
        } catch (InvalidMeasurementException ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== HELPERE UI & VALIDARE ====================

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_PRIMARY);
        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createStatBox(String label, JLabel valueLabel, Color accentColor) {
        JPanel box = new JPanel(new BorderLayout(4, 6));
        box.setBackground(INPUT_BG);
        box.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                new EmptyBorder(10, 12, 10, 12)
        ));
        JLabel name = new JLabel(label, SwingConstants.CENTER);
        name.setFont(FONT_BOLD);
        name.setForeground(TEXT_SECONDARY);
        box.add(name, BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        return box;
    }

    private JLabel createStatValueLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(FONT_CARD_VALUE);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JTextField createTextField(String initial) {
        JTextField field = new JTextField(initial);
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(FONT_REGULAR);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_REGULAR);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBackground(isSelected ? ACCENT : INPUT_BG);
                lbl.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                return lbl;
            }
        });
        return combo;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(INPUT_BG);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(INPUT_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(24);
        table.setFont(FONT_REGULAR);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        JTableHeader header = table.getTableHeader();
        header.setBackground(CARD_BG);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(FONT_BOLD);
        return table;
    }

    private JScrollPane createDarkScroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.getViewport().setBackground(INPUT_BG);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        return scroll;
    }

    private JProgressBar createMacroBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setStringPainted(true);
        bar.setString("0 / 0");
        bar.setForeground(color);
        bar.setBackground(INPUT_BG);
        bar.setBorder(new LineBorder(BORDER_COLOR, 1));
        bar.setFont(FONT_BOLD);
        bar.setPreferredSize(new Dimension(200, 26));
        return bar;
    }

    private JPanel wrapLabeledBar(String label, JProgressBar bar) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(110, 26));
        l.setFont(FONT_BOLD);
        p.add(l, BorderLayout.WEST);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    private void updateProgressBar(JProgressBar bar, double consumed, double target,
                                   double remaining, String unit, Color normalColor) {
        int max = Math.max(1, (int) Math.round(target));
        bar.setMaximum(max);
        bar.setValue(Math.min(max, (int) Math.round(Math.max(0, consumed))));
        bar.setForeground(consumed > target ? DANGER : normalColor);
        bar.setString(String.format("%.1f / %.1f %s (ramas: %.1f)", consumed, target, unit, remaining));
    }

    private void addFormRow(JPanel panel, int row, String label1, JComponent comp1,
                            String label2, JComponent comp2) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label1), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        panel.add(comp1, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label2), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        panel.add(comp2, gbc);
    }

    private void addSingleRow(JPanel panel, int row, String label, JComponent comp) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private String requireNonEmpty(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new InvalidMeasurementException(label + " nu poate fi gol.");
        }
        return text;
    }

    private int parseInt(JTextField field, String label) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidMeasurementException(label + " trebuie sa fie un numar intreg valid.");
        }
    }

    private double parseDouble(JTextField field, String label) {
        try {
            return Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InvalidMeasurementException(label + " trebuie sa fie un numar valid.");
        }
    }

    private LocalDate parseDate(JTextField field) {
        String raw = field.getText().trim();
        if (raw.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new InvalidMeasurementException("Data invalida. Foloseste formatul YYYY-MM-DD.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Eroare", JOptionPane.ERROR_MESSAGE);
    }
}
