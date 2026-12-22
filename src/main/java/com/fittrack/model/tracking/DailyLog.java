package  com.fittrack.model.tracking;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.model.nutrition.Meal;
import com.fittrack.model.nutrition.NutrientProfile;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DailyLog {

    private final LocalDate date;
    private final List<Meal> meals;

    public DailyLog(LocalDate date) {
        if (date == null) {
            throw new InvalidMeasurementException("Data nu poate fi null.");
        }
        this.date = date;
        this.meals = new ArrayList<>();
    }

    public boolean addMeal(Meal meal){
        if(meal == null){
            throw new InvalidMeasurementException("Masa nu poate fi null");
        }
        meals.add(meal);
        return true;
    }

    public boolean removeMeal(Meal meal){
        return meals.remove(meal);
    }

    public double getTotalCalories(){
        double totalCalories = 0;
        for(Meal meal: meals){
            totalCalories += meal.getTotalCalories();
        }
        return totalCalories;
    }

    public double getTotalProtein(){
        double totalProtein = 0;
        for(Meal meal:meals){
            totalProtein += meal.getTotalProtein();
        }
        return totalProtein;
    }

    public double getTotalCarbs(){
        double totalCarbs = 0;
        for(Meal meal:meals){
            totalCarbs += meal.getTotalCarbs();
        }
        return totalCarbs;
    }
    public double getTotalFats(){
        double totalFats = 0;
        for(Meal meal:meals){
            totalFats += meal.getTotalFats();
        }
        return totalFats;
    }
    public double getTotalFiber(){
        double totalFiber = 0;
        for(Meal meal:meals){
            totalFiber += meal.getTotalFiber();
        }
        return totalFiber;
    }

    public NutrientProfile getTotalNutrients(){
        NutrientProfile totalNutrients = new NutrientProfile();
        for(Meal meal:meals){
            totalNutrients = totalNutrients.merge(meal.getTotalNutrients());
        }
        return totalNutrients;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<Meal> getMeals() {
        return Collections.unmodifiableList(this.meals);
    }

    @Override
    public String toString(){
        return String.format("%s (%d meals, %.0f kcal)", date, meals.size(), getTotalCalories());
    }
}